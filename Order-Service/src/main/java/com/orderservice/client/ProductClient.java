package com.orderservice.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ProductClient {

	private final RestClient restClient;

	public ProductClient(RestClient.Builder builder, @Value("${product.service.url}") String productServiceUrl) {
		System.out.println("Product URL = [" + productServiceUrl + "]");
		this.restClient = builder.baseUrl(productServiceUrl).build();
	}

	public Map<?, ?> getProduct(Long productId) {
		return restClient.get().uri("/products/{id}", productId).retrieve().body(Map.class);
	}

	public void reserveStock(Long productId, int quantity) {
		try {
			restClient.post().uri(uriBuilder -> uriBuilder.path("/products/{id}/reserve")
					.queryParam("quantity", quantity).build(productId)).retrieve().toBodilessEntity();

		} catch (RestClientResponseException ex) {
			throw new ResponseStatusException(HttpStatus.valueOf(ex.getStatusCode().value()),
					"Product stock reservation failed: " + ex.getResponseBodyAsString());
		}
	}

	public void releaseStock(Long productId, int quantity) {
		restClient.post().uri(uriBuilder -> uriBuilder.path("/products/{id}/release").queryParam("quantity", quantity)
				.build(productId)).retrieve().toBodilessEntity();
	}

}
