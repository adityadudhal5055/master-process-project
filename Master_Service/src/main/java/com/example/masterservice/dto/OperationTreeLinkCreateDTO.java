package com.example.masterservice.dto;

import com.example.masterservice.enums.DependencyType;
import com.example.masterservice.enums.ExecutionType;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
@Schema(description = "Details needed to add a child operation under an existing process operation.")
public class OperationTreeLinkCreateDTO {

    @JsonIgnore
    @Schema(hidden = true)
    private String processId;

    @NotBlank(message = "Parent ID is mandatory.")
    @JsonAlias("parentProcessOperationId")
    @Schema(description = "Operation node ID of the parent step in the process tree.", example = "op-002")
    private String parentId;

    @NotBlank(message = "Child ID is mandatory.")
    @JsonAlias("operationId")
    @Schema(description = "Existing operation master ID to add under the parent step.", example = "op-003")
    private String childId;

    @NotNull(message = "Sequence number is mandatory.")
    @Positive(message = "Sequence number must be greater than zero.")
    @JsonAlias("sequence")
    @Schema(description = "Position of the child operation under the selected parent.", example = "1")
    private Integer sequenceNo;

    @Schema(description = "How this operation is executed with other child operations under the same parent.", example = "ALL")
    private ExecutionType executionType;

    @Schema(description = "Relationship for this child operation. Use CHILD when adding an operation under a parent step.", example = "CHILD")
    private DependencyType dependencyType;

    @JsonIgnore
    @Schema(hidden = true)
    public String getOperationId() {
        return childId;
    }

    @JsonIgnore
    @Schema(hidden = true)
    public Integer getSequence() {
        return sequenceNo;
    }
}
