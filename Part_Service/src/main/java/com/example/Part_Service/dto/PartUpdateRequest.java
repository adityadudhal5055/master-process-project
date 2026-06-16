package com.example.Part_Service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PartUpdateRequest(
        @NotBlank @Size(max = 80) String partNo,
        @NotBlank @Size(max = 150) String partName,
        @NotBlank @Size(max = 80) String partType,
        @Size(max = 1000) String partDescription
) {
}
