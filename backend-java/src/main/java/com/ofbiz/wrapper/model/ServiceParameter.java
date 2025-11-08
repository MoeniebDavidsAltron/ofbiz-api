package com.ofbiz.wrapper.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Service parameter definition")
public class ServiceParameter {

    @Schema(description = "Parameter name", example = "firstName", required = true)
    private String name;

    @Schema(description = "Parameter type", example = "String", required = true)
    private String type;

    @Schema(description = "Parameter mode (IN, OUT, INOUT)", example = "IN")
    @Builder.Default
    private String mode = "IN";

    @Schema(description = "Whether parameter is optional", example = "false")
    @Builder.Default
    private Boolean optional = false;

    @Schema(description = "Parameter description", example = "Person's first name")
    private String description;
}