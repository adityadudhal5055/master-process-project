package com.example.Part_Service.dto;

import java.util.ArrayList;
import java.util.List;

public record MasterProcessNode(
        String operationId,
        String operationName,
        Integer sequenceNo,
        String executionType,
        String dependencyType,
        List<MasterProcessNode> children
) {

    public MasterProcessNode {
        children = children == null ? new ArrayList<>() : children;
    }
}
