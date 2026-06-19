package com.example.job_service.service;

import com.example.job_service.dto.ExecutionStatus;
import com.example.job_service.dto.JobOperationRequest;
import com.example.job_service.dto.JobOperationResponse;
import com.example.job_service.dto.PartProcessFlowResponse;
import com.example.job_service.entity.JobOperationExecution;
import com.example.job_service.part.PartServiceClient;
import com.example.job_service.part.PartServiceOperationResponse;
import com.example.job_service.part.PartServicePartResponse;
import com.example.job_service.part.PartServiceProcessResponse;
import com.example.job_service.producer.WorkflowEventProducer;
import com.example.job_service.repository.JobOperationExecutionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JobServiceImplTest {


	@Mock
	private WorkflowEventProducer workflowEventProducer;

	private final JobOperationExecutionRepository repository = mock(JobOperationExecutionRepository.class);
	private final PartServiceClient partServiceClient = mock(PartServiceClient.class);
	private final JobServiceImpl service =
			new JobServiceImpl(
					repository,
					partServiceClient,
					workflowEventProducer
			);
	@Test
	void calculatesLeafParentProcessAndPartStatuses() {
		PartServicePartResponse part = part(
				process("process-003",
						operation("op-002", "ALL",
								operation("op-002-001", null),
								operation("op-002-002", null),
								operation("op-002-003", null)
						)
				)
		);
		when(partServiceClient.getProcessFlow(8L)).thenReturn(part);
		when(repository.findByPartId(8L)).thenReturn(List.of(
				completedExecution("process-003", "op-002-001"),
				completedExecution("process-003", "op-002-002"),
				startedExecution("process-003", "op-002-003")
		));

		PartProcessFlowResponse response = service.getProcessFlow(8L);

		assertThat(response.getStatus()).isEqualTo(ExecutionStatus.NOT_COMPLETED);
		assertThat(response.getProcesses()).singleElement()
				.extracting("status")
				.isEqualTo(ExecutionStatus.NOT_COMPLETED);
		assertThat(response.getProcesses().get(0).getProcessFlow().get(0).getStatus())
				.isEqualTo(ExecutionStatus.NOT_COMPLETED);
		assertThat(response.getProcesses().get(0).getProcessFlow().get(0).getChildren())
				.extracting("status")
				.containsExactly(ExecutionStatus.COMPLETED, ExecutionStatus.COMPLETED, ExecutionStatus.NOT_COMPLETED);
	}

	@Test
	void anyParentCompletesWhenOneChildCompletes() {
		PartServicePartResponse part = part(process("process-003",
				operation("op-parent", "ANY",
						operation("op-child-1", null),
						operation("op-child-2", null)
				)
		));
		when(partServiceClient.getProcessFlow(8L)).thenReturn(part);
		when(repository.findByPartId(8L)).thenReturn(List.of(completedExecution("process-003", "op-child-1")));

		PartProcessFlowResponse response = service.getProcessFlow(8L);

		assertThat(response.getStatus()).isEqualTo(ExecutionStatus.COMPLETED);
		assertThat(response.getProcesses().get(0).getStatus()).isEqualTo(ExecutionStatus.COMPLETED);
		assertThat(response.getProcesses().get(0).getProcessFlow().get(0).getStatus()).isEqualTo(ExecutionStatus.COMPLETED);
	}

	@Test
	void endOperationRequiresPreviousSequentialSiblingToBeCompleted() {
		PartServicePartResponse part = part(process("process-003",
				operation("op-parent", "SEQUENTIAL",
						operation("seq-1", null),
						operation("seq-2", null)
				)
		));
		JobOperationExecution seq2 = startedExecution("process-003", "seq-2");
		when(repository.findByPartIdAndProcessIdAndOperationId(8L, "process-003", "seq-2"))
				.thenReturn(Optional.of(seq2));
		when(partServiceClient.getProcessFlow(8L)).thenReturn(part);
		when(repository.findByPartId(8L)).thenReturn(List.of(seq2));

		JobOperationResponse response = service.endOperation(new JobOperationRequest(8L, "process-003", "seq-2"));

		assertThat(response.message()).isEqualTo("Previous sequence operation is not completed");
		assertThat(response.endTime()).isNull();
		verify(repository, never()).save(any());
	}

	@Test
	void endOperationCompletesLeafAfterStart() {
		PartServicePartResponse part = part(process("process-003", operation("op-001", null)));
		JobOperationExecution execution = startedExecution("process-003", "op-001");
		when(repository.findByPartIdAndProcessIdAndOperationId(8L, "process-003", "op-001"))
				.thenReturn(Optional.of(execution));
		when(partServiceClient.getProcessFlow(8L)).thenReturn(part);

		JobOperationResponse response = service.endOperation(new JobOperationRequest(8L, "process-003", "op-001"));

		assertThat(response.message()).isEqualTo("Operation completed successfully");
		assertThat(response.endTime()).isNotNull();
		verify(repository).save(execution);
	}

	@Test
	void startOperationReturnsAlreadyStartedWhenStartTimeExists() {
		JobOperationExecution execution = startedExecution("process-003", "op-001");
		when(repository.findByPartIdAndProcessIdAndOperationId(8L, "process-003", "op-001"))
				.thenReturn(Optional.of(execution));

		JobOperationResponse response = service.startOperation(new JobOperationRequest(8L, "process-003", "op-001"));

		assertThat(response.message()).isEqualTo("Operation is already started");
		assertThat(response.startTime()).isNull();
		verify(repository, never()).save(any());
	}

	@Test
	void endOperationReturnsAlreadyEndedWhenEndTimeExists() {
		JobOperationExecution execution = completedExecution("process-003", "op-001");
		LocalDateTime originalEndTime = execution.getEndTime();
		when(repository.findByPartIdAndProcessIdAndOperationId(8L, "process-003", "op-001"))
				.thenReturn(Optional.of(execution));

		JobOperationResponse response = service.endOperation(new JobOperationRequest(8L, "process-003", "op-001"));

		assertThat(response.message()).isEqualTo("Operation is already ended");
		assertThat(response.endTime()).isNull();
		assertThat(execution.getEndTime()).isEqualTo(originalEndTime);
		verify(repository, never()).save(any());
	}

	private PartServicePartResponse part(PartServiceProcessResponse... processes) {
		PartServicePartResponse part = new PartServicePartResponse();
		part.setPartId(8L);
		part.setPartNo("PART-FLOW-SCRATCH-001");
		part.setPartName("Scratch Flow Test Part");
		part.setPartType("Manufacturing");
		part.setPartDescription("Testing process assignment first and quantity update later");
		part.setProcesses(List.of(processes));
		return part;
	}

	private PartServiceProcessResponse process(String processId, PartServiceOperationResponse... operations) {
		PartServiceProcessResponse process = new PartServiceProcessResponse();
		process.setProcessId(processId);
		process.setProcessFlow(List.of(operations));
		return process;
	}

	private PartServiceOperationResponse operation(
			String operationId,
			String executionType,
			PartServiceOperationResponse... children
	) {
		PartServiceOperationResponse operation = new PartServiceOperationResponse();
		operation.setOperationId(operationId);
		operation.setExecutionType(executionType);
		operation.setChildren(List.of(children));
		return operation;
	}

	private JobOperationExecution completedExecution(String processId, String operationId) {
		JobOperationExecution execution = startedExecution(processId, operationId);
		execution.setEndTime(LocalDateTime.now());
		return execution;
	}

	private JobOperationExecution startedExecution(String processId, String operationId) {
		JobOperationExecution execution = new JobOperationExecution();
		execution.setPartId(8L);
		execution.setProcessId(processId);
		execution.setOperationId(operationId);
		execution.setStartTime(LocalDateTime.now().minusMinutes(5));
		return execution;
	}
}
