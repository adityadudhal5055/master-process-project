package com.example.Part_Service.dto;

import java.util.List;

public record GroupedProcessResponse(
        String processId,
        List<OperationFlowResponse> processFlow
) {
}
