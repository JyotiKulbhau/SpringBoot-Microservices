package com.productservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {

	private final RestClient restClient;

	public ProductClient(RestClient.Builder builder, @Value("${product.service.url") String productServiceUrl) {
		this.restClient = builder.baseUrl(productServiceUrl).build();
	}
}
