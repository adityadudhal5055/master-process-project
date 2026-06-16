package com.example.Part_Service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProcessAssignmentRequest(
        @NotBlank String processId,
        @NotNull @Min(1) Integer sequenceNo
) {
}
