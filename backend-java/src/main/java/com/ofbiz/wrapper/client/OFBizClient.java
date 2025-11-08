package com.ofbiz.wrapper.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ofbiz.wrapper.config.OFBizConfig;
import com.ofbiz.wrapper.model.ConnectionStatus;
import com.ofbiz.wrapper.model.OFBizService;
import com.ofbiz.wrapper.model.ServiceInvocationResponse;
import com.ofbiz.wrapper.model.ServiceParameter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Component;

import javax.net.ssl.*;
import java.security.cert.X509Certificate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class OFBizClient {

    private final OFBizConfig config;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OFBizClient(OFBizConfig config, ObjectMapper objectMapper) {
        this.config = config;
        this.objectMapper = objectMapper;
        this.httpClient = createHttpClient();
    }

    private OkHttpClient createHttpClient() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(config.getConnectionTimeout(), TimeUnit.SECONDS)
                .readTimeout(config.getReadTimeout(), TimeUnit.SECONDS)
                .authenticator((route, response) -> {
                    String credential = Credentials.basic(config.getUsername(), config.getPassword());
                    return response.request().newBuilder()
                            .header("Authorization", credential)
                            .build();
                });

        // Disable SSL verification if configured
        if (!config.getSsl().getVerify()) {
            try {
                final TrustManager[] trustAllCerts = new TrustManager[]{
                        new X509TrustManager() {
                            @Override
                            public void checkClientTrusted(X509Certificate[] chain, String authType) {
                            }

                            @Override
                            public void checkServerTrusted(X509Certificate[] chain, String authType) {
                            }

                            @Override
                            public X509Certificate[] getAcceptedIssuers() {
                                return new X509Certificate[]{};
                            }
                        }
                };

                final SSLContext sslContext = SSLContext.getInstance("SSL");
                sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
                final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

                builder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);
                builder.hostnameVerifier((hostname, session) -> true);
            } catch (Exception e) {
                log.error("Error configuring SSL", e);
            }
        }

        return builder.build();
    }

    public ConnectionStatus testConnection() {
        String[] endpoints = {
                "/rest/services",
                "/webtools/control/ServiceList",
                "/control/main",
                "/"
        };

        Map<String, ConnectionStatus.EndpointTestResult> results = new HashMap<>();
        boolean anySuccess = false;

        for (String endpoint : endpoints) {
            try {
                Request request = new Request.Builder()
                        .url(config.getUrl() + endpoint)
                        .addHeader("Authorization", Credentials.basic(config.getUsername(), config.getPassword()))
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    boolean success = response.isSuccessful();
                    anySuccess = anySuccess || success;
                    
                    results.put(endpoint, ConnectionStatus.EndpointTestResult.builder()
                            .status(response.code())
                            .success(success)
                            .build());
                }
            } catch (Exception e) {
                log.warn("Failed to test endpoint {}: {}", endpoint, e.getMessage());
                results.put(endpoint, ConnectionStatus.EndpointTestResult.builder()
                        .success(false)
                        .error(e.getMessage())
                        .build());
            }
        }

        return ConnectionStatus.builder()
                .connected(anySuccess)
                .baseUrl(config.getUrl())
                .endpointsTested(results)
                .build();
    }

    public List<OFBizService> discoverServices() {
        // Try REST endpoint first
        List<OFBizService> services = discoverServicesRest();
        
        // If REST fails, return mock services
        if (services.isEmpty()) {
            log.warn("Could not discover services from OFBiz, using mock data");
            return getMockServices();
        }
        
        return services;
    }

    private List<OFBizService> discoverServicesRest() {
        try {
            Request request = new Request.Builder()
                    .url(config.getUrl() + "/rest/services")
                    .addHeader("Authorization", Credentials.basic(config.getUsername(), config.getPassword()))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    // Parse response based on OFBiz REST API format
                    return parseServicesResponse(responseBody);
                }
            }
        } catch (Exception e) {
            log.error("Failed to discover services via REST: {}", e.getMessage());
        }
        
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    private List<OFBizService> parseServicesResponse(String responseBody) {
        try {
            Map<String, Object> response = objectMapper.readValue(responseBody, Map.class);
            
            List<OFBizService> services = new ArrayList<>();
            if (response.containsKey("services")) {
                List<Map<String, Object>> servicesList = (List<Map<String, Object>>) response.get("services");
                for (Map<String, Object> serviceData : servicesList) {
                    services.add(mapToService(serviceData));
                }
            }
            
            return services;
        } catch (Exception e) {
            log.error("Failed to parse services response: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    private OFBizService mapToService(Map<String, Object> data) {
        List<ServiceParameter> parameters = new ArrayList<>();
        if (data.containsKey("parameters")) {
            List<Map<String, Object>> paramsList = (List<Map<String, Object>>) data.get("parameters");
            for (Map<String, Object> paramData : paramsList) {
                parameters.add(ServiceParameter.builder()
                        .name((String) paramData.get("name"))
                        .type((String) paramData.get("type"))
                        .mode((String) paramData.getOrDefault("mode", "IN"))
                        .optional((Boolean) paramData.getOrDefault("optional", false))
                        .description((String) paramData.get("description"))
                        .build());
            }
        }

        return OFBizService.builder()
                .serviceName((String) data.get("serviceName"))
                .description((String) data.get("description"))
                .engineName((String) data.get("engineName"))
                .invoke((String) data.get("invoke"))
                .auth((Boolean) data.getOrDefault("auth", true))
                .parameters(parameters)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    public ServiceInvocationResponse invokeService(String serviceName, Map<String, Object> parameters) {
        try {
            String jsonParams = objectMapper.writeValueAsString(parameters);
            
            RequestBody body = RequestBody.create(
                    jsonParams,
                    MediaType.get("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(config.getUrl() + "/rest/services/" + serviceName)
                    .addHeader("Authorization", Credentials.basic(config.getUsername(), config.getPassword()))
                    .post(body)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                Map<String, Object> responseData = null;
                if (response.body() != null) {
                    String responseBody = response.body().string();
                    if (!responseBody.isEmpty()) {
                        responseData = objectMapper.readValue(responseBody, Map.class);
                    }
                }

                return ServiceInvocationResponse.builder()
                        .success(response.isSuccessful())
                        .statusCode(response.code())
                        .data(responseData)
                        .build();
            }
        } catch (Exception e) {
            log.error("Failed to invoke service {}: {}", serviceName, e.getMessage());
            return ServiceInvocationResponse.builder()
                    .success(false)
                    .error(e.getMessage())
                    .build();
        }
    }

    private List<OFBizService> getMockServices() {
        return Arrays.asList(
                OFBizService.builder()
                        .serviceName("createPerson")
                        .description("Create a new person in the system")
                        .engineName("entity-auto")
                        .invoke("create")
                        .auth(true)
                        .parameters(Arrays.asList(
                                ServiceParameter.builder()
                                        .name("firstName")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build(),
                                ServiceParameter.builder()
                                        .name("lastName")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build(),
                                ServiceParameter.builder()
                                        .name("birthDate")
                                        .type("Date")
                                        .mode("IN")
                                        .optional(true)
                                        .build()
                        ))
                        .lastUpdated(LocalDateTime.now())
                        .build(),
                OFBizService.builder()
                        .serviceName("updatePerson")
                        .description("Update an existing person")
                        .engineName("entity-auto")
                        .invoke("update")
                        .auth(true)
                        .parameters(Arrays.asList(
                                ServiceParameter.builder()
                                        .name("partyId")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build(),
                                ServiceParameter.builder()
                                        .name("firstName")
                                        .type("String")
                                        .mode("IN")
                                        .optional(true)
                                        .build(),
                                ServiceParameter.builder()
                                        .name("lastName")
                                        .type("String")
                                        .mode("IN")
                                        .optional(true)
                                        .build()
                        ))
                        .lastUpdated(LocalDateTime.now())
                        .build(),
                OFBizService.builder()
                        .serviceName("deletePerson")
                        .description("Delete a person from the system")
                        .engineName("entity-auto")
                        .invoke("delete")
                        .auth(true)
                        .parameters(Collections.singletonList(
                                ServiceParameter.builder()
                                        .name("partyId")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build()
                        ))
                        .lastUpdated(LocalDateTime.now())
                        .build(),
                OFBizService.builder()
                        .serviceName("getPartyInformation")
                        .description("Get detailed information about a party")
                        .engineName("simple")
                        .invoke("read")
                        .auth(true)
                        .parameters(Collections.singletonList(
                                ServiceParameter.builder()
                                        .name("partyId")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build()
                        ))
                        .lastUpdated(LocalDateTime.now())
                        .build(),
                OFBizService.builder()
                        .serviceName("createCustomer")
                        .description("Create a new customer record")
                        .engineName("entity-auto")
                        .invoke("create")
                        .auth(true)
                        .parameters(Arrays.asList(
                                ServiceParameter.builder()
                                        .name("firstName")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build(),
                                ServiceParameter.builder()
                                        .name("lastName")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build(),
                                ServiceParameter.builder()
                                        .name("emailAddress")
                                        .type("String")
                                        .mode("IN")
                                        .optional(false)
                                        .build()
                        ))
                        .lastUpdated(LocalDateTime.now())
                        .build()
        );
    }
}
