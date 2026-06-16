package com.example.orderservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${part-service.url}")
    private String partServiceUrl;

    @Bean
    public WebClient partServiceWebClient() {
        return WebClient.builder()
                .baseUrl(partServiceUrl)
                .build();
    }
}