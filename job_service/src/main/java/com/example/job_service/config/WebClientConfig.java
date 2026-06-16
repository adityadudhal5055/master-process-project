package com.example.job_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient partServiceWebClient(
            WebClient.Builder builder,
            @Value("${part-service.url}") String partServiceUrl) {

        return builder
                .baseUrl(partServiceUrl)
                .build();
    }
}