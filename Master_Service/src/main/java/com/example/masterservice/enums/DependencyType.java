package com.example.masterservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Relationship of an operation to another operation in the process.")
public enum DependencyType {
    @Schema(description = "The operation follows the previous operation at the same level.")
    PREVIOUS,

    @Schema(description = "The operation is a child of the selected parent operation.")
    CHILD
}
