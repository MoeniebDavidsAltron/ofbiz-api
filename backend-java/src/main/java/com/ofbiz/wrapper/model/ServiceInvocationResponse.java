package com.ofbiz.wrapper.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Service invocation response")
public class ServiceInvocationResponse {

    @Schema(description = "Whether invocation was successful", example = "true")
    private Boolean success;

    @Schema(description = "HTTP status code", example = "200")
    private Integer statusCode;

    @Schema(description = "Response data")
    private Map<String, Object> data;

    @Schema(description = "Error message if failed")
    private String error;
}