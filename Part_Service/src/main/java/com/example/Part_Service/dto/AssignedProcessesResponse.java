package com.example.Part_Service.dto;

import java.util.List;

public record AssignedProcessesResponse(
        List<GroupedProcessResponse> assignedProcesses
) {
}
