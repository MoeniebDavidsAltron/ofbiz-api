package com.ofbiz.wrapper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.Contact;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "OFBiz REST API Wrapper",
        version = "1.0.0",
        description = "REST API wrapper for OFBiz services with service discovery and invocation",
        contact = @Contact(
            name = "OFBiz API Support",
            email = "support@example.com"
        )
    )
)
public class OfbizWrapperApplication {

    public static void main(String[] args) {
        SpringApplication.run(OfbizWrapperApplication.class, args);
    }
}