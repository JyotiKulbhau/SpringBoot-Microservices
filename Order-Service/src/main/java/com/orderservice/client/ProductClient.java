package com.orderservice.client;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import com.orderservice.dto.Product;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;

@Component
public class ProductClient {

	private final RestClient restClient;
	private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;
	private final RetryRegistry retryRegistry;
	private final Retry productServiceRetry;

	public ProductClient(RestClient.Builder builder, @Value("${product.service.url}") String productServiceUrl,
			CircuitBreakerFactory<?, ?> circuitBreakerFactory, RetryRegistry retryRegistry) {

		System.out.println("Product URL = [" + productServiceUrl + "]");

		//this.restClient = builder.baseUrl(productServiceUrl).build();
		
		//TimeOut
		SimpleClientHttpRequestFactory requestFactory =
		        new SimpleClientHttpRequestFactory();

		requestFactory.setConnectTimeout(Duration.ofSeconds(3));
		requestFactory.setReadTimeout(Duration.ofSeconds(3));

		this.restClient = builder
		        .baseUrl(productServiceUrl)
		        .requestFactory(requestFactory)
		        .build();
		
		this.circuitBreakerFactory = circuitBreakerFactory;
		this.retryRegistry = retryRegistry;

		this.productServiceRetry = retryRegistry.retry("productServiceRetry");

		this.productServiceRetry.getEventPublisher().onRetry(event -> System.out.println("RETRY ATTEMPT: "
				+ event.getNumberOfRetryAttempts() + " | Error: " + event.getLastThrowable().getMessage()));
	}

	// 1. Get product details using only CircuitBreaker
	/*
	 * public Product getProduct(Long productId) {
	 * 
	 * CircuitBreaker circuitBreaker =
	 * circuitBreakerFactory.create("productService"); return circuitBreaker.run( ()
	 * -> restClient.get().uri("/products/{id}",
	 * productId).retrieve().body(Product.class),
	 * 
	 * throwable -> getProductFallback(productId, throwable)); }
	 */

// with retry
	public Product getProduct(Long productId) {
		CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productService");

		// Retry retry = retryRegistry.retry("productServiceRetry");
		Retry retry = productServiceRetry;
		System.out.println("retry===" + retry);
		return circuitBreaker.run(
				() -> retry.executeSupplier(
						() -> restClient.get().uri("/products/{id}", productId).retrieve().body(Product.class)),
				throwable -> getProductFallback(productId, throwable));
	}

	private Product getProductFallback(Long productId, Throwable throwable) {

		System.out.println("Get Product fallback executed: " + throwable.getMessage());

		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Product service is currently unavailable. Please try again later.");
	}

	// 2. Reserve product stock
	public void reserveStock(Long productId, int quantity) {

		CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productService");

		circuitBreaker.run(() -> {
			restClient.post().uri(uriBuilder -> uriBuilder.path("/products/{id}/reserve")
					.queryParam("quantity", quantity).build(productId)).retrieve().toBodilessEntity();

			return true;
		}, throwable -> reserveStockFallback(productId, throwable));
	}

	private Boolean reserveStockFallback(Long productId, Throwable throwable) {

		System.out.println("Reserve Stock fallback executed: " + throwable.getMessage());

		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Unable to reserve product stock. Product service is unavailable.");
	}

	// 3. Release product stock (compensation)
	public void releaseStock(Long productId, int quantity) {

		CircuitBreaker circuitBreaker = circuitBreakerFactory.create("productRelease");

		circuitBreaker.run(() -> {
			restClient.post().uri(uriBuilder -> uriBuilder.path("/products/{id}/release")
					.queryParam("quantity", quantity).build(productId)).retrieve().toBodilessEntity();

			return true;
		}, throwable -> releaseStockFallback(productId, throwable));
	}

	private Boolean releaseStockFallback(Long productId, Throwable throwable) {

		System.out.println("Release Stock fallback executed: " + throwable.getMessage());

		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Unable to release product stock. Manual recovery may be required.");
	}

	/*
	 * public Map<?, ?> getProduct(Long productId) { return
	 * restClient.get().uri("/products/{id}", productId).retrieve().body(Map.class);
	 * }
	 * 
	 * public void reserveStock(Long productId, int quantity) { try {
	 * restClient.post().uri(uriBuilder -> uriBuilder.path("/products/{id}/reserve")
	 * .queryParam("quantity",
	 * quantity).build(productId)).retrieve().toBodilessEntity();
	 * 
	 * } catch (RestClientResponseException ex) { throw new
	 * ResponseStatusException(HttpStatus.valueOf(ex.getStatusCode().value()),
	 * "Product stock reservation failed: " + ex.getResponseBodyAsString()); } }
	 * 
	 * public void releaseStock(Long productId, int quantity) {
	 * restClient.post().uri(uriBuilder ->
	 * uriBuilder.path("/products/{id}/release").queryParam("quantity", quantity)
	 * .build(productId)).retrieve().toBodilessEntity(); }
	 */
}