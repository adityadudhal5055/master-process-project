package com.example.job_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record JobOperationRequest(
		@NotNull Long partId,
		@NotBlank String processId,
		@NotBlank String operationId
) {
}
