package com.example.Part_Service.dto;

import java.util.List;

public record PartResponse(
        Long partId,
        String partNo,
        String partName,
        String partType,
        String partDescription,
        String processId,
        List<ProcessOperationResponse> processFlow
) {
}
