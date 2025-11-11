package com.bajaj.qualifier.service;

import com.bajaj.qualifier.model.FinalQueryRequest;
import com.bajaj.qualifier.model.GenerateWebhookRequest;
import com.bajaj.qualifier.model.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class QualifierRunner implements ApplicationRunner {
	private static final Logger log = LoggerFactory.getLogger(QualifierRunner.class);

	private final WebClient webClient;

	@Value("${bfh.generateWebhookUrl:https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA}")
	private String generateWebhookUrl;

	@Value("${bfh.name:John Doe}")
	private String name;

	@Value("${bfh.regNo:REG12347}")
	private String regNo;

	@Value("${bfh.email:john@example.com}")
	private String email;

	@Value("${bfh.finalQuery:SELECT 1}")
	private String finalQuery;

	public QualifierRunner(WebClient webClient) {
		this.webClient = webClient;
	}

	@Override
	public void run(ApplicationArguments args) {
		log.info("Starting qualifier flow");

		GenerateWebhookRequest request = new GenerateWebhookRequest(name, regNo, email);

		GenerateWebhookResponse response = webClient.post()
			.uri(generateWebhookUrl)
			.contentType(MediaType.APPLICATION_JSON)
			.bodyValue(request)
			.retrieve()
			.bodyToMono(GenerateWebhookResponse.class)
			.block();

		if (response == null || response.getWebhook() == null || response.getAccessToken() == null) {
			throw new IllegalStateException("Invalid response from generateWebhook");
		}

		log.info("Received webhook URL and access token");

		String webhookUrl = response.getWebhook();
		String accessToken = response.getAccessToken();

		FinalQueryRequest finalQueryRequest = new FinalQueryRequest(finalQuery);

		String result = webClient.post()
			.uri(webhookUrl)
			.contentType(MediaType.APPLICATION_JSON)
			.headers(h -> h.set("Authorization", accessToken))
			.bodyValue(finalQueryRequest)
			.retrieve()
			.bodyToMono(String.class)
			.onErrorResume(ex -> {
				log.error("Error posting final query: {}", ex.getMessage());
				return Mono.just("ERROR: " + ex.getMessage());
			})
			.block();

		log.info("Submission response: {}", result);
	}
}


