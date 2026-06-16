package com.example.masterservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "Reusable operation master.")
public class OperationMasterDTO {

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(description = "Generated operation ID.", example = "op-001", accessMode = Schema.AccessMode.READ_ONLY)
    private String id;

    @NotBlank(message = "Operation name is mandatory.")
    @Schema(description = "Operation name.", example = "Cutting")
    private String name;

    @Schema(description = "Short business description of the operation.", example = "Cutting operation")
    private String description;
}
