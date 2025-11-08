package com.ofbiz.wrapper.service;

import com.ofbiz.wrapper.client.OFBizClient;
import com.ofbiz.wrapper.model.ConnectionStatus;
import com.ofbiz.wrapper.model.OFBizService;
import com.ofbiz.wrapper.model.ServiceInvocationResponse;
import com.ofbiz.wrapper.model.ServiceParameter;
import com.ofbiz.wrapper.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OFBizServiceService {

    private final OFBizClient ofbizClient;
    private final ServiceRepository serviceRepository;

    public ConnectionStatus testConnection() {
        return ofbizClient.testConnection();
    }

    public List<OFBizService> getAllServices(boolean refresh, String search) {
        // If refresh is requested or cache is empty, discover from OFBiz
        if (refresh || serviceRepository.count() == 0) {
            List<OFBizService> services = ofbizClient.discoverServices();
            
            // Clear cache and store new services
            if (!services.isEmpty()) {
                serviceRepository.deleteAll();
                services.forEach(service -> service.setLastUpdated(LocalDateTime.now()));
                serviceRepository.saveAll(services);
            }
            
            return applySearch(services, search);
        }
        
        // Return cached services
        List<OFBizService> services = serviceRepository.findAll();
        return applySearch(services, search);
    }

    public Map<String, Object> discoverServices() {
        List<OFBizService> services = ofbizClient.discoverServices();
        
        // Clear cache and store new services
        serviceRepository.deleteAll();
        services.forEach(service -> service.setLastUpdated(LocalDateTime.now()));
        serviceRepository.saveAll(services);
        
        return Map.of(
            "success", true,
            "services_discovered", services.size(),
            "services", services
        );
    }

    public Optional<OFBizService> getServiceDetails(String serviceName) {
        // Check cache first
        Optional<OFBizService> cached = serviceRepository.findById(serviceName);
        
        if (cached.isPresent()) {
            return cached;
        }
        
        // Try to discover from OFBiz
        List<OFBizService> services = ofbizClient.discoverServices();
        return services.stream()
                .filter(s -> s.getServiceName().equals(serviceName))
                .findFirst()
                .map(service -> {
                    service.setLastUpdated(LocalDateTime.now());
                    serviceRepository.save(service);
                    return service;
                });
    }

    public List<ServiceParameter> getServiceParameters(String serviceName) {
        return getServiceDetails(serviceName)
                .map(OFBizService::getParameters)
                .orElseThrow(() -> new RuntimeException("Service not found: " + serviceName));
    }

    public ServiceInvocationResponse invokeService(String serviceName, Map<String, Object> parameters) {
        return ofbizClient.invokeService(serviceName, parameters);
    }

    private List<OFBizService> applySearch(List<OFBizService> services, String search) {
        if (search == null || search.trim().isEmpty()) {
            return services;
        }
        
        String searchLower = search.toLowerCase();
        return services.stream()
                .filter(service -> 
                    service.getServiceName().toLowerCase().contains(searchLower) ||
                    (service.getDescription() != null && 
                     service.getDescription().toLowerCase().contains(searchLower))
                )
                .collect(Collectors.toList());
    }
}