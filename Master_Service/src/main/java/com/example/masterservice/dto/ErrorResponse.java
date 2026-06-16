package com.example.masterservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
@Schema(description = "Error details returned when a request cannot be completed.")
public record ErrorResponse(
        @Schema(description = "Time when the error occurred.", example = "2026-06-04T12:00:00")
        LocalDateTime timestamp,

        @Schema(description = "HTTP status code.", example = "400")
        int status,

        @Schema(description = "Business-readable error message.", example = "Sequence number already exists under this parent.")
        String message,

        @Schema(description = "API path that received the request.", example = "/api/manufacturing/processes/process-001/operations")
        String path
) {
}
