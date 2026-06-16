package com.example.Part_Service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public WebClient masterProcessWebClient(
            WebClient.Builder builder,
            @Value("${master-process.base-url}") String baseUrl) {

        return builder
                .baseUrl(baseUrl)
                .build();
    }
}