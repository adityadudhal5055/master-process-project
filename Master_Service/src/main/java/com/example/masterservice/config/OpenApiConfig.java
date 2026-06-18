package com.example.masterservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI masterProcessServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Master Process Service API")
                        .version("v1")
                        .description("REST APIs for manufacturing processes and reusable operation hierarchy masters."))
                .servers(List.of(
                        new Server()
                                .url("/master")
                                .description("Gateway Route")
                ));
    }
}