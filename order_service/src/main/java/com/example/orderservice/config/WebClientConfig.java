package com.example.orderservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
@Configuration
public class WebClientConfig {

    @Value("${part-service.url}")
    private String partServiceUrl;
@Bean
@LoadBalanced
public WebClient.Builder webClientBuilder() {
    return WebClient.builder();
}

@Bean
public WebClient partServiceWebClient(WebClient.Builder builder) {
    return builder
            .baseUrl(partServiceUrl)
            .build();
}
}