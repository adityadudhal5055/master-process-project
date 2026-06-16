package com.example.Part_Service.dto;

import java.util.List;

public record AssignedProcessResponse(
        String processId,
        Integer sequenceNo,
        List<OperationFlowResponse> processFlow
) {
}
