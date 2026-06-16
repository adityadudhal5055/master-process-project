package com.example.job_service.part;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class PartServiceClient {

	private final WebClient partServiceWebClient;

	public PartServiceClient(WebClient partServiceWebClient) {
		this.partServiceWebClient = partServiceWebClient;
	}

	public PartServicePartResponse getProcessFlow(Long partId) {
		return partServiceWebClient.get()
				.uri("/parts/{id}/process-flow", partId)
				.retrieve()
				.bodyToMono(PartServicePartResponse.class)
				.block();
	}
}
