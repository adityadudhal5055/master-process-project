package com.example.job_service.service;

import com.example.job_service.dto.ExecutionStatus;
import com.example.job_service.dto.JobOperationRequest;
import com.example.job_service.dto.JobOperationResponse;
import com.example.job_service.dto.OperationFlowResponse;
import com.example.job_service.dto.PartProcessFlowResponse;
import com.example.job_service.dto.ProcessFlowResponse;
import com.example.job_service.entity.JobOperationExecution;
import com.example.job_service.exception.ResourceNotFoundException;
import com.example.job_service.part.PartServiceClient;
import com.example.job_service.part.PartServiceOperationResponse;
import com.example.job_service.part.PartServicePartResponse;
import com.example.job_service.part.PartServiceProcessResponse;
import com.example.job_service.repository.JobOperationExecutionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import com.example.job_service.dto.WorkflowEvent;
import com.example.job_service.producer.WorkflowEventProducer;

@Service
public class JobServiceImpl implements JobService {

	private static final String ALL = "ALL";
	private static final String ANY = "ANY";
	private static final String SEQUENTIAL = "SEQUENTIAL";

	private final JobOperationExecutionRepository executionRepository;
	private final PartServiceClient partServiceClient;
	private final WorkflowEventProducer workflowEventProducer;

	public JobServiceImpl(
			JobOperationExecutionRepository executionRepository,
			PartServiceClient partServiceClient,
			WorkflowEventProducer workflowEventProducer) {

		this.executionRepository = executionRepository;
		this.partServiceClient = partServiceClient;
		this.workflowEventProducer = workflowEventProducer;
	}

	@Override
	@Transactional
	public JobOperationResponse startOperation(JobOperationRequest request) {
		JobOperationExecution execution = executionRepository
				.findByPartIdAndProcessIdAndOperationId(request.partId(), request.processId(), request.operationId())
				.orElseGet(() -> createExecution(request));

		if (execution.getStartTime() != null) {
			return JobOperationResponse.message("Operation is already started");
		}
		execution.setStartTime(LocalDateTime.now());
		executionRepository.save(execution);

		/* Kafka Event */
		WorkflowEvent event = new WorkflowEvent();
		event.setActor("SYSTEM");

		event.setEventType("OPERATION_STARTED");

		event.setJobId(null);

		event.setPartId(request.partId());

		event.setProcessId(request.processId());

		event.setOperationId(request.operationId());

		event.setMessage(
				"Operation "
						+ request.operationId()
						+ " started in process "
						+ request.processId()
		);

		event.setTime(LocalDateTime.now());

		workflowEventProducer.publishEvent(event);

		return JobOperationResponse.started(execution.getStartTime());	}

	@Override
	@Transactional
	public JobOperationResponse endOperation(JobOperationRequest request) {
		Optional<JobOperationExecution> executionOptional = executionRepository
				.findByPartIdAndProcessIdAndOperationId(request.partId(), request.processId(), request.operationId());

		if (executionOptional.isEmpty() || executionOptional.get().getStartTime() == null) {
			return JobOperationResponse.message("Operation is not started");
		}

		JobOperationExecution execution = executionOptional.get();
		if (execution.getEndTime() != null) {
			return JobOperationResponse.message("Operation is already ended");
		}

		PartServicePartResponse part = fetchPart(request.partId());
		PartServiceProcessResponse process = findProcess(part, request.processId());
		SequenceContext sequenceContext = findSequenceContext(process.getProcessFlow(), request.operationId(), null);
		if (sequenceContext == null) {
			throw new ResourceNotFoundException("Operation not found");
		}
		if (sequenceContext != null && isSequential(sequenceContext.parent())) {
			Map<String, JobOperationExecution> executionMap = loadExecutionMap(request.partId());
			for (PartServiceOperationResponse previousSibling : sequenceContext.previousSiblings()) {
				if (!isSourceOperationCompleted(previousSibling, request.processId(), executionMap)) {
					return JobOperationResponse.message("Previous sequence operation is not completed");
				}
			}
		}

		execution.setEndTime(LocalDateTime.now());
		executionRepository.save(execution);

		/* Kafka Event */
		WorkflowEvent event = new WorkflowEvent();
		event.setActor("SYSTEM");

		event.setEventType("OPERATION_COMPLETED");

		event.setJobId(null);

		event.setPartId(request.partId());

		event.setProcessId(request.processId());

		event.setOperationId(request.operationId());

		event.setMessage(
				"Operation "
						+ request.operationId()
						+ " completed in process "
						+ request.processId()
		);

		event.setTime(LocalDateTime.now());

		workflowEventProducer.publishEvent(event);

		return JobOperationResponse.completed(execution.getEndTime());	}

	@Override
	@Transactional(readOnly = true)
	public PartProcessFlowResponse getProcessFlow(Long partId) {
		PartServicePartResponse part = fetchPart(partId);
		Map<String, JobOperationExecution> executionMap = loadExecutionMap(partId);

		PartProcessFlowResponse response = new PartProcessFlowResponse();
		response.setPartId(part.getPartId());
		response.setPartNo(part.getPartNo());
		response.setPartName(part.getPartName());
		response.setPartType(part.getPartType());
		response.setPartDescription(part.getPartDescription());

		List<ProcessFlowResponse> processes = new ArrayList<>();
		for (PartServiceProcessResponse sourceProcess : nullSafe(part.getProcesses())) {
			ProcessFlowResponse processResponse = mapProcess(sourceProcess, executionMap);
			processes.add(processResponse);
		}
		response.setProcesses(processes);
		response.setStatus(allCompleted(processes.stream().map(ProcessFlowResponse::getStatus).toList()));

		return response;
	}

	private JobOperationExecution createExecution(JobOperationRequest request) {
		JobOperationExecution execution = new JobOperationExecution();
		execution.setPartId(request.partId());
		execution.setProcessId(request.processId());
		execution.setOperationId(request.operationId());
		return execution;
	}

	private PartServicePartResponse fetchPart(Long partId) {
		PartServicePartResponse part = partServiceClient.getProcessFlow(partId);
		if (part == null) {
			throw new ResourceNotFoundException("Part process flow not found");
		}
		return part;
	}

	private PartServiceProcessResponse findProcess(PartServicePartResponse part, String processId) {
		return nullSafe(part.getProcesses()).stream()
				.filter(process -> Objects.equals(processId, process.getProcessId()))
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException("Process not found"));
	}

	private ProcessFlowResponse mapProcess(PartServiceProcessResponse sourceProcess, Map<String, JobOperationExecution> executionMap) {
		ProcessFlowResponse processResponse = new ProcessFlowResponse();
		processResponse.setProcessId(sourceProcess.getProcessId());
		processResponse.setProcessName(sourceProcess.getProcessName());
		processResponse.setProcessDescription(sourceProcess.getProcessDescription());

		List<OperationFlowResponse> operations = new ArrayList<>();
		for (PartServiceOperationResponse sourceOperation : nullSafe(sourceProcess.getProcessFlow())) {
			operations.add(mapOperation(sourceProcess.getProcessId(), sourceOperation, executionMap));
		}
		processResponse.setProcessFlow(operations);
		processResponse.setStatus(allCompleted(operations.stream().map(OperationFlowResponse::getStatus).toList()));
		return processResponse;
	}

	private OperationFlowResponse mapOperation(
			String processId,
			PartServiceOperationResponse sourceOperation,
			Map<String, JobOperationExecution> executionMap
	) {
		OperationFlowResponse operationResponse = new OperationFlowResponse();
		operationResponse.setOperationId(sourceOperation.getOperationId());
		operationResponse.setOperationName(sourceOperation.getOperationName());
		operationResponse.setOperationDescription(sourceOperation.getOperationDescription());
		operationResponse.setExecutionType(sourceOperation.getExecutionType());

		JobOperationExecution execution = executionMap.get(executionKey(processId, sourceOperation.getOperationId()));
		if (execution != null) {
			operationResponse.setStartTime(execution.getStartTime());
			operationResponse.setEndTime(execution.getEndTime());
		}

		List<OperationFlowResponse> children = new ArrayList<>();
		for (PartServiceOperationResponse child : nullSafe(sourceOperation.getChildren())) {
			children.add(mapOperation(processId, child, executionMap));
		}
		operationResponse.setChildren(children);
		operationResponse.setStatus(calculateOperationStatus(sourceOperation, operationResponse, children));

		return operationResponse;
	}

	private boolean isSourceOperationCompleted(
			PartServiceOperationResponse operation,
			String processId,
			Map<String, JobOperationExecution> executionMap
	) {
		List<PartServiceOperationResponse> children = nullSafe(operation.getChildren());
		if (children.isEmpty()) {
			JobOperationExecution execution = executionMap.get(executionKey(processId, operation.getOperationId()));
			return execution != null && execution.getEndTime() != null;
		}

		List<ExecutionStatus> childStatuses = children.stream()
				.map(child -> isSourceOperationCompleted(child, processId, executionMap)
						? ExecutionStatus.COMPLETED
						: ExecutionStatus.NOT_COMPLETED)
				.toList();
		if (ANY.equals(normalize(operation.getExecutionType()))) {
			return childStatuses.stream().anyMatch(ExecutionStatus.COMPLETED::equals);
		}
		return allCompleted(childStatuses) == ExecutionStatus.COMPLETED;
	}

	private ExecutionStatus calculateOperationStatus(
			PartServiceOperationResponse sourceOperation,
			OperationFlowResponse operationResponse,
			List<OperationFlowResponse> children
	) {
		if (children.isEmpty()) {
			return operationResponse.getEndTime() != null ? ExecutionStatus.COMPLETED : ExecutionStatus.NOT_COMPLETED;
		}

		List<ExecutionStatus> childStatuses = children.stream().map(OperationFlowResponse::getStatus).toList();
		String executionType = normalize(sourceOperation.getExecutionType());
		if (ANY.equals(executionType)) {
			return childStatuses.stream().anyMatch(ExecutionStatus.COMPLETED::equals)
					? ExecutionStatus.COMPLETED
					: ExecutionStatus.NOT_COMPLETED;
		}
		return allCompleted(childStatuses);
	}

	private ExecutionStatus allCompleted(List<ExecutionStatus> statuses) {
		return !statuses.isEmpty() && statuses.stream().allMatch(ExecutionStatus.COMPLETED::equals)
				? ExecutionStatus.COMPLETED
				: ExecutionStatus.NOT_COMPLETED;
	}

	private Map<String, JobOperationExecution> loadExecutionMap(Long partId) {
		Map<String, JobOperationExecution> executionMap = new HashMap<>();
		for (JobOperationExecution execution : executionRepository.findByPartId(partId)) {
			executionMap.put(executionKey(execution.getProcessId(), execution.getOperationId()), execution);
		}
		return executionMap;
	}

	private String executionKey(String processId, String operationId) {
		return processId + "::" + operationId;
	}

	private boolean isSequential(PartServiceOperationResponse operation) {
		return operation != null && SEQUENTIAL.equals(normalize(operation.getExecutionType()));
	}

	private String normalize(String value) {
		return value == null ? ALL : value.trim().toUpperCase(Locale.ROOT);
	}

	private SequenceContext findSequenceContext(
			List<PartServiceOperationResponse> siblings,
			String operationId,
			PartServiceOperationResponse parent
	) {
		List<PartServiceOperationResponse> safeSiblings = nullSafe(siblings);
		List<PartServiceOperationResponse> previousSiblings = new ArrayList<>();
		for (PartServiceOperationResponse sibling : safeSiblings) {
			if (Objects.equals(operationId, sibling.getOperationId())) {
				return new SequenceContext(parent, previousSiblings);
			}
			SequenceContext childResult = findSequenceContext(sibling.getChildren(), operationId, sibling);
			if (childResult != null) {
				return childResult;
			}
			previousSiblings.add(sibling);
		}
		return null;
	}

	private <T> List<T> nullSafe(List<T> values) {
		return values == null ? List.of() : values;
	}

	private record SequenceContext(PartServiceOperationResponse parent, List<PartServiceOperationResponse> previousSiblings) {
	}
}
