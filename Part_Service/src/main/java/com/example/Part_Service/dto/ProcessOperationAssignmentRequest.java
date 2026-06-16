package com.example.Part_Service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ProcessOperationAssignmentRequest(
        @NotBlank String processId,
        @NotBlank String operationId,
        @Min(1) Integer quantity
) {
}
