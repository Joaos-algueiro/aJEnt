package com.ajent.backend.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "gemini.api")
public class GeminiProperties {
    private String key;
    private String baseUrl;
    private String model;
}
