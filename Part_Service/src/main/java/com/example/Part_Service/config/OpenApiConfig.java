package com.example.Part_Service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI partServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Part Service API")
                        .version("1.0.0")
                        .description("APIs to manage parts, assign manufacturing processes, and store part-specific operation quantities."));
    }
}
