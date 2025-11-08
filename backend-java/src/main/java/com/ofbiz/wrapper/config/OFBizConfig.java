package com.ofbiz.wrapper.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ofbiz")
public class OFBizConfig {
    private String url;
    private String username;
    private String password;
    private Ssl ssl = new Ssl();
    private Integer connectionTimeout = 30;
    private Integer readTimeout = 30;

    @Data
    public static class Ssl {
        private Boolean verify = false;
    }
}