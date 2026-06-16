package com.example.masterservice.controller;

import com.example.masterservice.dto.ManufacturingProcessCreateDTO;
import com.example.masterservice.dto.ManufacturingProcessDTO;
import com.example.masterservice.dto.OperationMasterDTO;
import com.example.masterservice.dto.OperationTreeLinkCreateDTO;
import com.example.masterservice.dto.ProcessOperationLinkCreateDTO;
import com.example.masterservice.service.ManufacturingProcessService;
import com.example.masterservice.service.OperationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manufacturing")
@RequiredArgsConstructor
@Tag(
        name = "Manufacturing Process Flow",
        description = "APIs for creating operation masters and building manufacturing process trees."
)
public class ManufacturingWorkflowController {

    private final ManufacturingProcessService processService;
    private final OperationService operationService;

    @PostMapping("/operations")
    @Operation(
            summary = "Create an operation master",
            description = "Creates a reusable operation, such as Cutting or Packaging, that can be attached to one or more manufacturing processes."
    )
    public ResponseEntity<OperationMasterDTO> createOperation(@Valid @RequestBody OperationMasterDTO request) {
        OperationMasterDTO response = operationService.create(request);
        return ResponseEntity.created(URI.create("/api/manufacturing/operations/" + response.getId())).body(response);
    }

    @PostMapping("/processes")
    @Operation(
            summary = "Create a manufacturing process",
            description = "Creates a new manufacturing process. Operations can be added to the process after it is created."
    )
    public ResponseEntity<ManufacturingProcessDTO> createProcess(
            @Valid @RequestBody ManufacturingProcessCreateDTO request
    ) {
        ManufacturingProcessDTO response = processService.createProcess(request);
        return ResponseEntity.created(URI.create("/api/manufacturing/processes/" + response.getId())).body(response);
    }

    @PostMapping("/processes/{processId}/operations")
    @Operation(
            summary = "Add a root operation to a process",
            description = "Adds an existing operation master as a top-level step in the selected manufacturing process."
    )
    public ResponseEntity<ManufacturingProcessDTO> attachOperationToProcessByPath(
            @Parameter(description = "Process ID returned when the manufacturing process was created.", example = "process-001")
            @PathVariable String processId,
            @Valid @RequestBody ProcessOperationLinkCreateDTO request
    ) {
        request.setProcessId(processId);
        ManufacturingProcessDTO response = processService.attachOperationToProcess(request);
        return ResponseEntity.created(URI.create("/api/manufacturing/processes/" + response.getId() + "/tree"))
                .body(response);
    }

    @PostMapping("/processes/{processId}/operations/children")
    @Operation(
            summary = "Add a child operation to a process step",
            description = "Adds an existing operation master under another operation in the process tree."
    )
    public ResponseEntity<ManufacturingProcessDTO> attachChildOperationByPath(
            @Parameter(description = "Process ID returned when the manufacturing process was created.", example = "process-001")
            @PathVariable String processId,
            @Valid @RequestBody OperationTreeLinkCreateDTO request
    ) {
        request.setProcessId(processId);
        ManufacturingProcessDTO response = processService.attachChildOperation(request);
        return ResponseEntity.created(URI.create("/api/manufacturing/processes/" + response.getId() + "/tree"))
                .body(response);
    }

    @GetMapping("/processes/{processId}/tree")
    @Operation(
            summary = "Get a process tree",
            description = "Returns the selected manufacturing process with its operations arranged in sequence and parent-child order."
    )
    public ResponseEntity<ManufacturingProcessDTO> getProcessTree(
            @Parameter(description = "Process ID returned when the manufacturing process was created.", example = "process-001")
            @PathVariable String processId
    ) {
        return ResponseEntity.ok(processService.getByProcessId(processId));
    }
}
