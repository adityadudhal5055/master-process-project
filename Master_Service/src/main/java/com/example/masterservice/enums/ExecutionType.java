package com.example.masterservice.enums;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "How operations at the same level are executed.")
public enum ExecutionType {
    @Schema(description = "Operations run in sequence number order.")
    SEQUENTIAL,

    @Schema(description = "Any one of the available operations can satisfy this step.")
    ANY,

    @Schema(description = "All operations at this level must be completed.")
    ALL
}
