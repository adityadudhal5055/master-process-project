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
@Schema(description = "Details needed to add a root operation to a manufacturing process.")
public class ProcessOperationLinkCreateDTO {

    @JsonIgnore
    @Schema(hidden = true)
    private String processId;

    @NotBlank(message = "Operation ID is mandatory.")
    @Schema(description = "Existing operation master ID to add to the process.", example = "op-001")
    private String operationId;

    @NotNull(message = "Sequence number is mandatory.")
    @Positive(message = "Sequence number must be greater than zero.")
    @JsonAlias("sequence")
    @Schema(description = "Position of the operation at the top level of the process.", example = "1")
    private Integer sequenceNo;

    @Schema(description = "How this operation is executed with other root operations.", example = "SEQUENTIAL")
    private ExecutionType executionType;

    @Schema(description = "Relationship for this root operation. Use PREVIOUS for normal top-level sequencing.", example = "PREVIOUS")
    private DependencyType dependencyType;

    @JsonIgnore
    @Schema(hidden = true)
    public Integer getSequence() {
        return sequenceNo;
    }
}
