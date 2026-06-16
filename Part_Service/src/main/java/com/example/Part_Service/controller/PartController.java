package com.example.Part_Service.controller;

import com.example.Part_Service.dto.AssignedProcessesResponse;
import com.example.Part_Service.dto.OperationQuantityRequest;
import com.example.Part_Service.dto.PartCreateRequest;
import com.example.Part_Service.dto.PartProcessFlowResponse;
import com.example.Part_Service.dto.PartResponse;
import com.example.Part_Service.dto.PartUpdateRequest;
import com.example.Part_Service.dto.ProcessAssignmentRequest;
import com.example.Part_Service.dto.ProcessOperationAssignmentRequest;
import com.example.Part_Service.service.PartService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/parts")
public class PartController {

    private final PartService partService;

    @PostMapping
    @Operation(summary = "Create a part")
    public ResponseEntity<PartResponse> createPart(@Valid @RequestBody PartCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(partService.createPart(request));
    }

    @GetMapping
    @Operation(summary = "Get all parts")
    public List<PartResponse> getAllParts() {
        return partService.getAllParts();
    }

    // @GetMapping("/{id}")
    // @Operation(summary = "Get a part with latest process flow and quantities")
    // public PartResponse getPartById(@PathVariable Long id) {
    //     return partService.getPartById(id);
    // }

    @PutMapping("/{id}")
    @Operation(summary = "Update a part")
    public PartResponse updatePart(@PathVariable Long id, @Valid @RequestBody PartUpdateRequest request) {
        return partService.updatePart(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a part")
    public void deletePart(@PathVariable Long id) {
        partService.deletePart(id);
    }

    // @PutMapping("/{id}/process/{processId}")
    // @Operation(summary = "Assign a Master Process to a part")
    // public PartResponse assignProcess(@PathVariable Long id, @PathVariable String processId) {
    //     return partService.assignProcess(id, processId);
    // }

    // @PutMapping("/{id}/operation-quantities")
    // @Operation(summary = "Add or update operation quantities for a part")
    // public PartResponse upsertOperationQuantities(
    //         @PathVariable Long id,
    //         @Valid @RequestBody List<@Valid OperationQuantityRequest> requests
    // ) {
    //     return partService.upsertOperationQuantities(id, requests);
    // }

    @PostMapping("/{id}/processes")
    @Operation(summary = "Assign processes to a part with execution sequence")
    public PartProcessFlowResponse assignProcesses(
            @PathVariable Long id,
            @Valid @RequestBody List<@Valid ProcessAssignmentRequest> requests
    ) {
        return partService.assignProcesses(id, requests);
    }

    @PostMapping("/{id}/process-operations")
    @Operation(summary = "Add or update operation quantities for assigned part processes")
    public PartProcessFlowResponse upsertProcessOperations(
            @PathVariable Long id,
            @Valid @RequestBody List<@Valid ProcessOperationAssignmentRequest> requests
    ) {
        return partService.upsertProcessOperations(id, requests);
    }

    @GetMapping("/{id}/process-flow")
    @Operation(summary = "Get a part with grouped process operations")
    public PartProcessFlowResponse getPartProcessFlow(@PathVariable Long id) {
        return partService.getPartProcessFlow(id);
    }

    @GetMapping("/{id}/assigned-processes")
    @Operation(summary = "Get grouped assigned processes for a part")
    public AssignedProcessesResponse getAssignedProcesses(@PathVariable Long id) {
        return partService.getAssignedProcesses(id);
    }

    @GetMapping("/{id}/exists")
    @Operation(summary = "Check if a part exists by ID (Lightweight)")
    public ResponseEntity<Boolean> checkPartExists(@PathVariable Long id) {
    boolean exists = partService.checkPartExists(id);
    return ResponseEntity.ok(exists);
}
}
