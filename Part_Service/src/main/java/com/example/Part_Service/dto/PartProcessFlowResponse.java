package com.example.Part_Service.dto;

import java.util.List;

public record PartProcessFlowResponse(
        Long partId,
        String partNo,
        String partName,
        String partType,
        String partDescription,
        List<AssignedProcessResponse> processes
) {
}
