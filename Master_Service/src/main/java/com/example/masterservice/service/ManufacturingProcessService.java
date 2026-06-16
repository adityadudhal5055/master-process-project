package com.example.masterservice.service;

import com.example.masterservice.dto.ManufacturingProcessDTO;
import com.example.masterservice.dto.ManufacturingProcessCreateDTO;
import com.example.masterservice.dto.OperationTreeLinkCreateDTO;
import com.example.masterservice.dto.ProcessOperationLinkCreateDTO;
import com.example.masterservice.entity.ManufacturingProcess;
import com.example.masterservice.entity.Operation;
import com.example.masterservice.entity.ProcessOperationMapping;
import com.example.masterservice.enums.DependencyType;
import com.example.masterservice.enums.ExecutionType;
import com.example.masterservice.exception.CircularDependencyException;
import com.example.masterservice.exception.DuplicateOperationException;
import com.example.masterservice.exception.DuplicateSequenceException;
import com.example.masterservice.exception.ProcessNotFoundException;
import com.example.masterservice.mapper.ManufacturingProcessMapper;
import com.example.masterservice.repository.ManufacturingProcessRepository;
import com.example.masterservice.repository.ProcessOperationMappingRepository;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ManufacturingProcessService {

    private final ManufacturingProcessRepository processRepository;
    private final ProcessOperationMappingRepository mappingRepository;
    private final OperationService operationService;
    private final ManufacturingProcessMapper processMapper;

    @Transactional
    public ManufacturingProcessDTO createProcess(ManufacturingProcessCreateDTO request) {
        ManufacturingProcess process = ManufacturingProcess.builder()
                .processId(generateProcessId())
                .processName(request.getProcessName())
                .description(request.getDescription())
                .expectedTimeMs(request.getExpectedTimeMs())
                .build();

        ManufacturingProcess savedProcess = processRepository.save(process);
        return getByProcessId(savedProcess.getProcessId());
    }

    @Transactional
    public ManufacturingProcessDTO attachOperationToProcess(ProcessOperationLinkCreateDTO request) {
        ManufacturingProcess process = findProcess(request.getProcessId());
        Operation operation = operationService.findByCode(request.getOperationId());

        validateRootMapping(request.getProcessId(), operation, request.getSequenceNo());

        ProcessOperationMapping mapping = ProcessOperationMapping.builder()
                .process(process)
                .operation(operation)
                .nodeId(operation.getOperationCode())
                .sequenceNo(request.getSequenceNo())
                .executionType(defaultExecutionType(request.getExecutionType()))
                .dependencyType(defaultDependencyType(request.getDependencyType()))
                .build();

        mappingRepository.save(mapping);
        return getByProcessId(request.getProcessId());
    }

    @Transactional
    public ManufacturingProcessDTO attachChildOperation(OperationTreeLinkCreateDTO request) {
        ManufacturingProcess process = findProcess(request.getProcessId());
        ProcessOperationMapping parent = findMapping(request.getParentId(), request.getProcessId());
        Operation childOperation = operationService.findByCode(request.getOperationId());

        validateChildMapping(request.getProcessId(), parent, childOperation, request.getSequenceNo());

        ProcessOperationMapping mapping = ProcessOperationMapping.builder()
                .process(process)
                .operation(childOperation)
                .parentOperation(parent)
                .nodeId("%s-%03d".formatted(parent.getNodeId(), request.getSequenceNo()))
                .sequenceNo(request.getSequenceNo())
                .executionType(defaultExecutionType(request.getExecutionType()))
                .dependencyType(defaultDependencyType(request.getDependencyType()))
                .build();

        mappingRepository.save(mapping);
        return getByProcessId(request.getProcessId());
    }

    @Transactional(readOnly = true)
    public ManufacturingProcessDTO getByProcessId(String processId) {
        ManufacturingProcess process = processRepository.findByProcessId(processId)
                .orElseThrow(() -> new ProcessNotFoundException(processId));
        return processMapper.toDto(process, mappingRepository.findTreeByProcessId(processId));
    }

    private ManufacturingProcess findProcess(String processId) {
        return processRepository.findByProcessId(processId)
                .orElseThrow(() -> new ProcessNotFoundException(processId));
    }

    private ProcessOperationMapping findMapping(String parentId, String processId) {
        return mappingRepository.findByProcessProcessIdAndNodeId(processId, parentId)
                .orElseThrow(() -> new ProcessNotFoundException(processId));
    }

    private void validateRootMapping(String processId, Operation operation, Integer sequenceNo) {
        if (mappingRepository.existsByProcessProcessIdAndParentOperationIsNullAndSequenceNo(processId, sequenceNo)) {
            throw new DuplicateSequenceException();
        }

        if (mappingRepository.existsByProcessProcessIdAndOperationOperationCode(processId, operation.getOperationCode())) {
            throw new DuplicateOperationException(operation.getName());
        }
    }

    private void validateChildMapping(
            String processId,
            ProcessOperationMapping parent,
            Operation childOperation,
            Integer sequenceNo
    ) {
        if (mappingRepository.existsByProcessProcessIdAndParentOperationIdAndSequenceNo(
                processId,
                parent.getId(),
                sequenceNo
        )) {
            throw new DuplicateSequenceException();
        }

        if (mappingRepository.existsByProcessProcessIdAndParentOperationIdAndOperationOperationCode(
                processId,
                parent.getId(),
                childOperation.getOperationCode()
        )) {
            throw new DuplicateOperationException(childOperation.getName(), parent.getOperation().getName());
        }

        validateNoAncestorReuse(parent, childOperation);

        if (mappingRepository.existsByProcessProcessIdAndOperationOperationCode(
                processId,
                childOperation.getOperationCode()
        )) {
            throw new DuplicateOperationException(childOperation.getName());
        }
    }

    private void validateNoAncestorReuse(ProcessOperationMapping parent, Operation childOperation) {
        Set<UUID> visitedMappingIds = new HashSet<>();
        ProcessOperationMapping current = parent;

        while (current != null) {
            if (!visitedMappingIds.add(current.getId())) {
                throw new CircularDependencyException(childOperation.getName());
            }

            String currentOperationCode = current.getOperation().getOperationCode();
            if (currentOperationCode.equals(childOperation.getOperationCode())) {
                throw new CircularDependencyException(childOperation.getName());
            }

            current = current.getParentOperation();
        }
    }

    private String generateProcessId() {
        String processId;
        do {
            processId = "process-%03d".formatted(nextProcessNumber());
        } while (processRepository.existsByProcessId(processId));
        return processId;
    }

    private int nextProcessNumber() {
        return processRepository.findAll().stream()
                .map(ManufacturingProcess::getProcessId)
                .filter(id -> id != null && id.matches("process-\\d{3}"))
                .mapToInt(id -> Integer.parseInt(id.substring(8)))
                .max()
                .orElse(0) + 1;
    }

    private ExecutionType defaultExecutionType(ExecutionType executionType) {
        return executionType == null ? ExecutionType.SEQUENTIAL : executionType;
    }

    private DependencyType defaultDependencyType(DependencyType dependencyType) {
        return dependencyType == null ? DependencyType.PREVIOUS : dependencyType;
    }

}
