package com.example.Part_Service.dto;

import java.util.List;

public record ProcessOperationResponse(
        String operationId,
        String operationName,
        Integer sequenceNo,
        String executionType,
        String dependencyType,
        Integer quantity,
        List<ProcessOperationResponse> children
) {
}
