package com.orderservice.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

	private final RestClient restClient;

	public UserClient(RestClient.Builder builder, @Value("${user.service.url}") String userServiceUrl) {
        System.out.println("userServiceUrl = [" + userServiceUrl + "]");
		this.restClient = builder.baseUrl(userServiceUrl).build();
	}
	
    public Map<?, ?> getUser(Long userId) {
        return restClient.get()
                .uri("/users/{id}", userId)
                .retrieve()
                .body(Map.class);
    }

}
