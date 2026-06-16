package com.example.Part_Service.service;

import com.example.Part_Service.dto.OperationQuantityRequest;
import com.example.Part_Service.dto.AssignedProcessesResponse;
import com.example.Part_Service.dto.PartCreateRequest;
import com.example.Part_Service.dto.PartProcessFlowResponse;
import com.example.Part_Service.dto.PartResponse;
import com.example.Part_Service.dto.PartUpdateRequest;
import com.example.Part_Service.dto.ProcessAssignmentRequest;
import com.example.Part_Service.dto.ProcessOperationAssignmentRequest;
import java.util.List;

public interface PartService {

    PartResponse createPart(PartCreateRequest request);

    List<PartResponse> getAllParts();

    PartResponse getPartById(Long partId);

    PartResponse updatePart(Long partId, PartUpdateRequest request);

    void deletePart(Long partId);

    PartResponse assignProcess(Long partId, String processId);

    PartResponse upsertOperationQuantities(Long partId, List<OperationQuantityRequest> requests);

    PartProcessFlowResponse assignProcesses(Long partId, List<ProcessAssignmentRequest> requests);

    PartProcessFlowResponse upsertProcessOperations(Long partId, List<ProcessOperationAssignmentRequest> requests);

    PartProcessFlowResponse getPartProcessFlow(Long partId);

    AssignedProcessesResponse getAssignedProcesses(Long partId);

    boolean checkPartExists(Long partId);
}
