package com.example.demo.config;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.SerializationFeature;  // ← Changed import!
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class JacksonConfig {
    
    @Bean
    @Primary
    public JsonMapper jsonMapper() {
        return JsonMapper.builder()
            .enable(SerializationFeature.INDENT_OUTPUT)  // Now works!
            .build();
    }
}