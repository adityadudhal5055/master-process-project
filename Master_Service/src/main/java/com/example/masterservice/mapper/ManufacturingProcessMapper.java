package com.example.masterservice.mapper;

import com.example.masterservice.dto.ManufacturingProcessDTO;
import com.example.masterservice.dto.OperationDTO;
import com.example.masterservice.entity.ManufacturingProcess;
import com.example.masterservice.entity.ProcessOperationMapping;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ManufacturingProcessMapper {

    public ManufacturingProcessDTO toDto(ManufacturingProcess process, List<ProcessOperationMapping> mappings) {
        Map<UUID, OperationDTO> operationByMappingId = new LinkedHashMap<>();
        Map<UUID, List<OperationDTO>> childrenByParentId = new LinkedHashMap<>();
        List<OperationDTO> roots = new ArrayList<>();

        mappings.stream()
                .sorted(Comparator.comparing(ProcessOperationMapping::getSequenceNo))
                .forEach(mapping -> {
                    OperationDTO operation = toOperationDto(mapping);
                    operationByMappingId.put(mapping.getId(), operation);

                    if (mapping.getParentOperation() == null) {
                        roots.add(operation);
                    } else {
                        childrenByParentId
                                .computeIfAbsent(mapping.getParentOperation().getId(), ignored -> new ArrayList<>())
                                .add(operation);
                    }
                });

        operationByMappingId.forEach((mappingId, operation) ->
                operation.setChildren(childrenByParentId.getOrDefault(mappingId, new ArrayList<>())));

        return ManufacturingProcessDTO.builder()
                .id(process.getProcessId())
                .processName(process.getProcessName())
                .description(process.getDescription())
                .expectedTimeMs(process.getExpectedTimeMs())
                .operations(roots)
                .build();
    }

    private OperationDTO toOperationDto(ProcessOperationMapping mapping) {
        return OperationDTO.builder()
                .processOperationId(mapping.getId().toString())
                .id(mapping.getNodeId() != null ? mapping.getNodeId() : mapping.getOperation().getOperationCode())
                .name(mapping.getOperation().getName())
                .description(mapping.getOperation().getDescription())
                .sequenceNo(mapping.getSequenceNo())
                .executionType(mapping.getExecutionType())
                .dependencyType(mapping.getDependencyType())
                .children(new ArrayList<>())
                .build();
    }
}
