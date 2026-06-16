package com.example.masterservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "Manufacturing process with its operation tree.")
public class ManufacturingProcessDTO {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "Generated process ID.", example = "process-001", accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @NotBlank(message = "Process name is mandatory.")
    @Schema(description = "Business name of the manufacturing process.", example = "PRC 307 Manufacturing")
    private String processName;

    @Schema(description = "Short business description of the process.", example = "Main manufacturing process")
    private String description;

    @Schema(description = "Expected total process time in milliseconds.", example = "3600000")
    private Long expectedTimeMs;

    @Valid
    @Builder.Default
    @Schema(description = "Operations attached to the process, arranged as a tree.")
    private List<OperationDTO> operations = new ArrayList<>();
}
