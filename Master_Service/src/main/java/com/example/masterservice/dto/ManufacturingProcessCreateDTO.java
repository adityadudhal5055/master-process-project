package com.example.masterservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Schema(description = "Details needed to create a manufacturing process.")
public class ManufacturingProcessCreateDTO {

    @NotBlank(message = "Process name is mandatory.")
    @JsonAlias("processName")
    @Schema(description = "Business name of the manufacturing process.", example = "PRC 307 Manufacturing")
    private String name;

    @Schema(description = "Short business description of the process.", example = "Main manufacturing process")
    private String description;

    @Schema(description = "Expected total process time in milliseconds.", example = "3600000")
    private Long expectedTimeMs;

    @JsonIgnore
    @Schema(hidden = true)
    public String getProcessName() {
        return name;
    }
}
