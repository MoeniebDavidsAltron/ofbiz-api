package com.ofbiz.wrapper.controller;

import com.ofbiz.wrapper.model.*;
import com.ofbiz.wrapper.service.OFBizServiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "OFBiz Services", description = "OFBiz service management and invocation APIs")
public class OFBizServiceController {

    private final OFBizServiceService ofbizServiceService;

    @GetMapping("/")
    @Operation(summary = "Health check", description = "Simple health check endpoint")
    public Map<String, String> healthCheck() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "OFBiz REST API Wrapper is running");
        return response;
    }

    @GetMapping("/ofbiz/connection")
    @Operation(
        summary = "Test OFBiz connection",
        description = "Tests various endpoints to verify connectivity to the OFBiz server"
    )
    public ResponseEntity<ConnectionStatus> testConnection() {
        try {
            ConnectionStatus status = ofbizServiceService.testConnection();
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ConnectionStatus.builder()
                            .connected(false)
                            .error(e.getMessage())
                            .build());
        }
    }

    @GetMapping("/ofbiz/services")
    @Operation(
        summary = "Get all OFBiz services",
        description = "Returns a list of all discovered OFBiz services with their metadata. Can optionally refresh the cache or search for specific services."
    )
    public ResponseEntity<List<OFBizService>> getAllServices(
            @Parameter(description = "Force refresh from OFBiz")
            @RequestParam(required = false, defaultValue = "false") boolean refresh,
            @Parameter(description = "Search services by name or description")
            @RequestParam(required = false) String search
    ) {
        try {
            List<OFBizService> services = ofbizServiceService.getAllServices(refresh, search);
            return ResponseEntity.ok(services);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/ofbiz/discover")
    @Operation(
        summary = "Discover and refresh services cache",
        description = "Queries OFBiz to discover all available services and updates the local cache"
    )
    public ResponseEntity<Map<String, Object>> discoverServices() {
        try {
            Map<String, Object> result = ofbizServiceService.discoverServices();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/ofbiz/services/{serviceName}")
    @Operation(
        summary = "Get service details",
        description = "Returns detailed information about a specific OFBiz service including parameters, description, and invocation details"
    )
    public ResponseEntity<OFBizService> getServiceDetails(
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName
    ) {
        return ofbizServiceService.getServiceDetails(serviceName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ofbiz/services/{serviceName}/parameters")
    @Operation(
        summary = "Get service parameters",
        description = "Returns detailed information about all parameters required/supported by the service"
    )
    public ResponseEntity<List<ServiceParameter>> getServiceParameters(
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName
    ) {
        try {
            List<ServiceParameter> parameters = ofbizServiceService.getServiceParameters(serviceName);
            return ResponseEntity.ok(parameters);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/ofbiz/services/{serviceName}/invoke")
    @Operation(
        summary = "Invoke OFBiz service",
        description = "Executes the specified OFBiz service with the provided parameters and returns the result"
    )
    public ResponseEntity<ServiceInvocationResponse> invokeService(
            @Parameter(description = "Service name", required = true)
            @PathVariable String serviceName,
            @RequestBody ServiceInvocationRequest request
    ) {
        try {
            ServiceInvocationResponse response = ofbizServiceService.invokeService(
                    serviceName,
                    request.getParameters()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ServiceInvocationResponse errorResponse = ServiceInvocationResponse.builder()
                    .success(false)
                    .error(e.getMessage())
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
