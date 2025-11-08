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
@Schema(description = "OFBiz connection status")
public class ConnectionStatus {

    @Schema(description = "Whether connection is successful", example = "true")
    private Boolean connected;

    @Schema(description = "OFBiz base URL", example = "https://localhost:8443")
    private String baseUrl;

    @Schema(description = "Test results for endpoints")
    private Map<String, EndpointTestResult> endpointsTested;

    @Schema(description = "Error message if connection failed")
    private String error;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EndpointTestResult {
        private Integer status;
        private Boolean success;
        private String error;
    }
}