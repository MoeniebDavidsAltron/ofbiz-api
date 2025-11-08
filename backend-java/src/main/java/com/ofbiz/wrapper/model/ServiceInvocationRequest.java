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
@Schema(description = "Service invocation request")
public class ServiceInvocationRequest {

    @Schema(description = "Service parameters as key-value pairs", 
            example = "{\"firstName\": \"John\", \"lastName\": \"Doe\"}")
    private Map<String, Object> parameters;
}