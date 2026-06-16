package com.example.Part_Service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OperationQuantityRequest(
        @NotBlank String operationId,
        @NotNull @Min(1) Integer quantity
) {
}
