package com.example.job_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI jobServiceOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("Job Service API")
						.version("1.0")
						.description("Tracks operation execution timestamps and dynamically calculates operation, process, and part status."))
						.servers(List.of(
						new Server()
								.url("/job")
								.description("Gateway Route")
						));
	}
}
