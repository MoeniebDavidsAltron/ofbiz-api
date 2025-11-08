package com.ofbiz.wrapper.repository;

import com.ofbiz.wrapper.model.OFBizService;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends MongoRepository<OFBizService, String> {
    
    List<OFBizService> findByServiceNameContainingIgnoreCase(String serviceName);
    
    List<OFBizService> findByDescriptionContainingIgnoreCase(String description);
}