package com.productservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

	private final RestClient restClient;

	public UserClient(RestClient.Builder builder, @Value("${user.service.url}") String userServiceUrl) {
		this.restClient = builder.baseUrl(userServiceUrl).build();
	}
}
