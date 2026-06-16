package com.example.Part_Service.mapper;

import com.example.Part_Service.dto.PartCreateRequest;
import com.example.Part_Service.dto.PartResponse;
import com.example.Part_Service.dto.PartUpdateRequest;
import com.example.Part_Service.dto.ProcessOperationResponse;
import com.example.Part_Service.entity.Part;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PartMapper {

    public Part toEntity(PartCreateRequest request) {
        return Part.builder()
                .partNo(request.partNo())
                .partName(request.partName())
                .partType(request.partType())
                .partDescription(request.partDescription())
                .build();
    }

    public void updateEntity(Part part, PartUpdateRequest request) {
        part.setPartNo(request.partNo());
        part.setPartName(request.partName());
        part.setPartType(request.partType());
        part.setPartDescription(request.partDescription());
    }

    public PartResponse toResponse(Part part, List<ProcessOperationResponse> processFlow) {
        return new PartResponse(
                part.getPartId(),
                part.getPartNo(),
                part.getPartName(),
                part.getPartType(),
                part.getPartDescription(),
                part.getProcessId(),
                processFlow
        );
    }
}
