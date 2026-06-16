package com.example.job_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record JobOperationResponse(
		String message,
		LocalDateTime startTime,
		LocalDateTime endTime
) {
	public static JobOperationResponse started(LocalDateTime startTime) {
		return new JobOperationResponse("Operation started successfully", startTime, null);
	}

	public static JobOperationResponse completed(LocalDateTime endTime) {
		return new JobOperationResponse("Operation completed successfully", null, endTime);
	}

	public static JobOperationResponse message(String message) {
		return new JobOperationResponse(message, null, null);
	}
}
