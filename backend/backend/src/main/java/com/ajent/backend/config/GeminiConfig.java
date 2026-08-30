package com.ajent.backend.config;

import com.google.genai.Client;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {
    @Bean
    public Client geminiClient(GeminiProperties props){
        return Client.builder().apiKey(props.getKey()).build();
    }
}
