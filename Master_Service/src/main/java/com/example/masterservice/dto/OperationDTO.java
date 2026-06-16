package com.example.masterservice.dto;

import com.example.masterservice.enums.DependencyType;
import com.example.masterservice.enums.ExecutionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Operation shown inside a manufacturing process tree.")
public class OperationDTO {

    @JsonIgnore
    @Schema(hidden = true)
    private String processOperationId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "Operation node ID used when adding child operations.", example = "op-002-001", accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @NotBlank(message = "Operation name is mandatory.")
    @Schema(description = "Operation name.", example = "Packaging")
    private String name;

    @Schema(description = "Short business description of the operation.", example = "Packaging operation")
    private String description;

    @NotNull(message = "Sequence number is mandatory.")
    @Positive(message = "Sequence number must be greater than zero.")
    @Schema(description = "Position of this operation under the same parent.", example = "1")
    private Integer sequenceNo;

    @NotNull(message = "Execution type is mandatory.")
    @Schema(description = "How this operation is executed with nearby operations.", example = "SEQUENTIAL")
    private ExecutionType executionType;

    @NotNull(message = "Dependency type is mandatory.")
    @Schema(description = "Relationship between this operation and its parent or previous step.", example = "CHILD")
    private DependencyType dependencyType;

    @Valid
    @Builder.Default
    @Schema(description = "Child operations under this operation.")
    private List<OperationDTO> children = new ArrayList<>();
}
