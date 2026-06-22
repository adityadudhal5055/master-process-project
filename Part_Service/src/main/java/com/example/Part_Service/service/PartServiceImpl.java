package com.example.Part_Service.service;

import com.example.Part_Service.dto.AssignedProcessResponse;
import com.example.Part_Service.dto.AssignedProcessesResponse;
import com.example.Part_Service.dto.GroupedProcessResponse;
import com.example.Part_Service.dto.MasterProcessNode;
import com.example.Part_Service.dto.OperationFlowResponse;
import com.example.Part_Service.dto.OperationQuantityRequest;
import com.example.Part_Service.dto.PartCreateRequest;
import com.example.Part_Service.dto.PartProcessFlowResponse;
import com.example.Part_Service.dto.PartResponse;
import com.example.Part_Service.dto.PartUpdateRequest;
import com.example.Part_Service.dto.ProcessAssignmentRequest;
import com.example.Part_Service.dto.ProcessOperationResponse;
import com.example.Part_Service.dto.ProcessOperationAssignmentRequest;
import com.example.Part_Service.entity.Part;
import com.example.Part_Service.entity.PartOperationQuantity;
import com.example.Part_Service.entity.PartProcessAssignment;
import com.example.Part_Service.exception.BusinessValidationException;
import com.example.Part_Service.exception.ResourceNotFoundException;
import com.example.Part_Service.mapper.PartMapper;
import com.example.Part_Service.repository.PartOperationQuantityRepository;
import com.example.Part_Service.repository.PartProcessAssignmentRepository;
import com.example.Part_Service.repository.PartRepository;
import com.example.Part_Service.service.client.MasterProcessClient;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartServiceImpl implements PartService {

    private static final int DEFAULT_OPERATION_QUANTITY = 1;

    private final PartRepository partRepository;
    private final PartOperationQuantityRepository quantityRepository;
    private final PartProcessAssignmentRepository processAssignmentRepository;
    private final MasterProcessClient masterProcessClient;
    private final PartMapper partMapper;

    @Override
    @Transactional
    public PartResponse createPart(PartCreateRequest request) {
        validateUniquePartNo(request.partNo(), null);
        Part part = partRepository.save(partMapper.toEntity(request));
        return partMapper.toResponse(part, List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PartResponse> getAllParts() {
        return partRepository.findAll().stream()
                .map(part -> partMapper.toResponse(part, List.of()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PartResponse getPartById(Long partId) {
        Part part = findPart(partId);
        return partMapper.toResponse(part, buildProcessFlow(part));
    }

    @Override
    @CacheEvict(value = "part-flow", key = "#partId")
    @Transactional
    public PartResponse updatePart(Long partId, PartUpdateRequest request) {
        Part part = findPart(partId);
        validateUniquePartNo(request.partNo(), partId);
        partMapper.updateEntity(part, request);
        return partMapper.toResponse(partRepository.save(part), buildProcessFlow(part));
    }

    @Override
    @CacheEvict(value = "part-flow", key = "#partId")
    @Transactional
    public void deletePart(Long partId) {
        if (!partRepository.existsById(partId)) {
            throw new ResourceNotFoundException("Part id " + partId + " was not found");
        }
        quantityRepository.deleteByPartPartId(partId);
        processAssignmentRepository.deleteByPartPartId(partId);
        partRepository.deleteById(partId);
    }

    @Override
    @CacheEvict(value = "part-flow", key = "#partId")
    @Transactional
    public PartResponse assignProcess(Long partId, String processId) {
        Part part = findPart(partId);
        List<MasterProcessNode> processTree = masterProcessClient.fetchProcessTree(processId);
        if (part.getProcessId() != null && !part.getProcessId().equals(processId)) {
            quantityRepository.deleteByPartPartId(partId);
        }
        part.setProcessId(processId);
        Part savedPart = partRepository.save(part);
        processAssignmentRepository.findByPartPartIdAndProcessId(partId, processId)
                .orElseGet(() -> processAssignmentRepository.save(PartProcessAssignment.builder()
                        .part(savedPart)
                        .processId(processId)
                        .sequenceNo(loadSequenceMap(partId).getOrDefault(processId, 1))
                        .build()));
        return partMapper.toResponse(savedPart, mergeQuantities(processTree, loadQuantityMap(partId, processId)));
    }

    @Override
    @CacheEvict(value = "part-flow", key = "#partId")
    @Transactional
    public PartResponse upsertOperationQuantities(Long partId, List<OperationQuantityRequest> requests) {
        Part part = findPart(partId);
        if (requests == null || requests.isEmpty()) {
            throw new BusinessValidationException("At least one operation quantity is required");
        }
        if (part.getProcessId() == null || part.getProcessId().isBlank()) {
            throw new BusinessValidationException("Assign a process before adding operation quantities");
        }

        List<MasterProcessNode> processTree = masterProcessClient.fetchProcessTree(part.getProcessId());
        Set<String> validOperationIds = collectOperationIds(processTree);

        for (OperationQuantityRequest request : requests) {
            if (!validOperationIds.contains(request.operationId())) {
                throw new BusinessValidationException("Operation id " + request.operationId() + " does not exist in the latest process tree");
            }

            PartOperationQuantity quantity = quantityRepository
                    .findByPartPartIdAndProcessIdAndOperationId(partId, part.getProcessId(), request.operationId())
                    .orElseGet(() -> PartOperationQuantity.builder()
                            .part(part)
                            .processId(part.getProcessId())
                            .sequenceNo(loadSequenceMap(partId).getOrDefault(part.getProcessId(), 1))
                            .operationId(request.operationId())
                            .build());
            quantity.setQuantity(request.quantity());
            quantityRepository.save(quantity);
        }

        return partMapper.toResponse(part, mergeQuantities(processTree, loadQuantityMap(partId, part.getProcessId())));
    }

    @Override
    @CacheEvict(value = "part-flow", key = "#partId")
    @Transactional
    public PartProcessFlowResponse assignProcesses(Long partId, List<ProcessAssignmentRequest> requests) {
        Part part = findPart(partId);
        if (requests == null || requests.isEmpty()) {
            throw new BusinessValidationException("At least one process assignment is required");
        }
        validateNoDuplicateProcessAssignments(requests);

        for (ProcessAssignmentRequest request : requests) {
            masterProcessClient.fetchProcessTree(request.processId());
            PartProcessAssignment assignment = processAssignmentRepository
                    .findByPartPartIdAndProcessId(partId, request.processId())
                    .orElseGet(() -> PartProcessAssignment.builder()
                            .part(part)
                            .processId(request.processId())
                            .build());
            assignment.setSequenceNo(request.sequenceNo());
            processAssignmentRepository.save(assignment);

            quantityRepository.findByPartPartId(partId).stream()
                    .filter(quantity -> request.processId().equals(quantity.getProcessId()))
                    .forEach(quantity -> {
                        quantity.setSequenceNo(request.sequenceNo());
                        quantityRepository.save(quantity);
                    });
        }

        return getPartProcessFlow(partId);
    }

    @Override
    @CacheEvict(value = "part-flow", key = "#partId")
    @Transactional
    public PartProcessFlowResponse upsertProcessOperations(Long partId, List<ProcessOperationAssignmentRequest> requests) {
        System.out.println("CACHE EVICT METHOD CALLED FOR PART ID = " + partId);

        Part part = findPart(partId);
        if (requests == null || requests.isEmpty()) {
            throw new BusinessValidationException("At least one process operation is required");
        }

        Map<String, List<ProcessOperationAssignmentRequest>> requestsByProcess = requests.stream()
                .collect(Collectors.groupingBy(
                        ProcessOperationAssignmentRequest::processId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
        validateNoDuplicateProcessOperations(requests);

        Map<String, Integer> sequenceByProcess = loadSequenceMap(partId);

        Map<String, Set<String>> validOperationsByProcess = new HashMap<>();
        for (String processId : requestsByProcess.keySet()) {
            if (!processAssignmentRepository.existsByPartPartIdAndProcessId(partId, processId)) {
                throw new BusinessValidationException("Assign process " + processId + " to part before adding operation quantities");
            }
            validOperationsByProcess.put(processId, collectOperationIds(masterProcessClient.fetchProcessTree(processId)));
        }

        for (ProcessOperationAssignmentRequest request : requests) {
            if (!validOperationsByProcess.get(request.processId()).contains(request.operationId())) {
                throw new BusinessValidationException(
                        "Operation id " + request.operationId()
                                + " does not exist in process " + request.processId()
                );
            }

            PartOperationQuantity quantity = quantityRepository
                    .findByPartPartIdAndProcessIdAndOperationId(partId, request.processId(), request.operationId())
                    .orElseGet(() -> PartOperationQuantity.builder()
                            .part(part)
                            .processId(request.processId())
                            .operationId(request.operationId())
                            .build());
            quantity.setSequenceNo(sequenceByProcess.get(request.processId()));
            quantity.setQuantity(request.quantity() == null ? DEFAULT_OPERATION_QUANTITY : request.quantity());
            quantityRepository.save(quantity);
        }

        return getPartProcessFlow(partId);
    }

    @Override
    @Cacheable(value = "part-flow", key = "#partId")
    @Transactional(readOnly = true)
    public PartProcessFlowResponse getPartProcessFlow(Long partId) {
        Part part = findPart(partId);
        return new PartProcessFlowResponse(
                part.getPartId(),
                part.getPartNo(),
                part.getPartName(),
                part.getPartType(),
                part.getPartDescription(),
                buildAssignedProcessResponses(partId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AssignedProcessesResponse getAssignedProcesses(Long partId) {
        findPart(partId);
        List<GroupedProcessResponse> assignedProcesses = buildAssignedProcessResponses(partId).stream()
                .map(process -> new GroupedProcessResponse(process.processId(), process.processFlow()))
                .toList();
        return new AssignedProcessesResponse(assignedProcesses);
    }

    private Part findPart(Long partId) {
        return partRepository.findById(partId)
                .orElseThrow(() -> new ResourceNotFoundException("Part id " + partId + " was not found"));
    }

    private void validateUniquePartNo(String partNo, Long partId) {
        boolean exists = partId == null
                ? partRepository.existsByPartNo(partNo)
                : partRepository.existsByPartNoAndPartIdNot(partNo, partId);
        if (exists) {
            throw new BusinessValidationException("Part number " + partNo + " already exists");
        }
    }

    private List<ProcessOperationResponse> buildProcessFlow(Part part) {
        if (part.getProcessId() == null || part.getProcessId().isBlank()) {
            return List.of();
        }
        List<MasterProcessNode> latestTree = masterProcessClient.fetchProcessTree(part.getProcessId());
        return mergeQuantities(latestTree, loadQuantityMap(part.getPartId(), part.getProcessId()));
    }

    private Map<String, Integer> loadQuantityMap(Long partId, String processId) {
        Map<String, Integer> quantities = new HashMap<>();
        quantityRepository.findByPartPartId(partId)
                .stream()
                .filter(quantity -> processId.equals(quantity.getProcessId()))
                .forEach(quantity -> quantities.put(quantity.getOperationId(), quantity.getQuantity()));
        return quantities;
    }

    private Map<String, Integer> loadSequenceMap(Long partId) {
        Map<String, Integer> sequences = new LinkedHashMap<>();
        processAssignmentRepository.findByPartPartIdOrderBySequenceNoAsc(partId)
                .forEach(assignment -> sequences.put(assignment.getProcessId(), assignment.getSequenceNo()));
        return sequences;
    }

    private List<AssignedProcessResponse> buildAssignedProcessResponses(Long partId) {
        Map<String, List<PartOperationQuantity>> mappingsByProcess = quantityRepository.findByPartPartId(partId).stream()
                .collect(Collectors.groupingBy(
                        PartOperationQuantity::getProcessId,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        return processAssignmentRepository.findByPartPartIdOrderBySequenceNoAsc(partId).stream()
                .map(assignment -> {
                    List<PartOperationQuantity> mappings = mappingsByProcess.getOrDefault(assignment.getProcessId(), List.of());
                    Map<String, Integer> quantities = mappings.stream()
                            .collect(Collectors.toMap(
                                    PartOperationQuantity::getOperationId,
                                    mapping -> mapping.getQuantity() == null ? DEFAULT_OPERATION_QUANTITY : mapping.getQuantity(),
                                    (first, second) -> second,
                                    LinkedHashMap::new
                            ));
                    List<OperationFlowResponse> processFlow = mergeOperationFlow(
                            masterProcessClient.fetchProcessTree(assignment.getProcessId()),
                            quantities
                    );
                    return new AssignedProcessResponse(assignment.getProcessId(), assignment.getSequenceNo(), processFlow);
                })
                .toList();
    }

    private void validateNoDuplicateProcessAssignments(List<ProcessAssignmentRequest> requests) {
        Set<String> processIds = new HashSet<>();
        Set<Integer> sequences = new HashSet<>();
        for (ProcessAssignmentRequest request : requests) {
            if (!processIds.add(request.processId())) {
                throw new BusinessValidationException("Duplicate process id " + request.processId());
            }
            if (!sequences.add(request.sequenceNo())) {
                throw new BusinessValidationException("Duplicate sequence no " + request.sequenceNo());
            }
        }
    }

    private List<OperationFlowResponse> mergeOperationFlow(List<MasterProcessNode> nodes, Map<String, Integer> quantities) {
        return nodes.stream()
                .map(node -> new OperationFlowResponse(
                        node.operationId(),
                        node.operationName(),
                        node.sequenceNo(),
                        node.executionType(),
                        node.dependencyType(),
                        quantities.getOrDefault(node.operationId(), DEFAULT_OPERATION_QUANTITY),
                        mergeOperationFlow(node.children(), quantities)
                ))
                .toList();
    }

    private void validateNoDuplicateProcessOperations(List<ProcessOperationAssignmentRequest> requests) {
        Set<String> uniqueKeys = new HashSet<>();
        for (ProcessOperationAssignmentRequest request : requests) {
            String key = request.processId() + "\u0000" + request.operationId();
            if (!uniqueKeys.add(key)) {
                throw new BusinessValidationException(
                        "Duplicate operation id " + request.operationId()
                                + " for process " + request.processId()
                );
            }
        }
    }

    private List<ProcessOperationResponse> mergeQuantities(List<MasterProcessNode> nodes, Map<String, Integer> quantities) {
        return nodes.stream()
                .map(node -> new ProcessOperationResponse(
                        node.operationId(),
                        node.operationName(),
                        node.sequenceNo(),
                        node.executionType(),
                        node.dependencyType(),
                        quantities.getOrDefault(node.operationId(), DEFAULT_OPERATION_QUANTITY),
                        mergeQuantities(node.children(), quantities)
                ))
                .toList();
    }

    private Set<String> collectOperationIds(List<MasterProcessNode> nodes) {
        Set<String> ids = new HashSet<>();
        collectOperationIds(nodes, ids);
        return ids;
    }

    private void collectOperationIds(List<MasterProcessNode> nodes, Set<String> ids) {
        for (MasterProcessNode node : nodes) {
            ids.add(node.operationId());
            collectOperationIds(node.children(), ids);
        }
    }

    @Transactional(readOnly = true)
    public boolean checkPartExists(Long partId) {
        return partRepository.existsById(partId);
    }
}
