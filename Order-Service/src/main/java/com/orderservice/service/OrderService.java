package com.orderservice.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.orderservice.client.ProductClient;
import com.orderservice.client.UserClient;
import com.orderservice.dto.Product;
import com.orderservice.entity.CustomerOrder;
import com.orderservice.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;
	private final UserClient userClient;
	private final ProductClient productClient;

	public OrderService(OrderRepository orderRepository, UserClient userClient, ProductClient productClient) {

		this.orderRepository = orderRepository;
		this.userClient = userClient;
		this.productClient = productClient;
	}

	public CustomerOrder createOrder(CustomerOrder order) {

		// 1. Validate the requested quantity
		if (order.getQuantity() <= 0) {
			throw new org.springframework.web.server.ResponseStatusException(
					org.springframework.http.HttpStatus.BAD_REQUEST, "Order quantity must be greater than zero");
		}

		// 2. Verify that the user exists
		userClient.getUser(order.getUserId());

		// 3. Fetch product details from Product-Service
		Product product = productClient.getProduct(order.getProductId());

		// 4. Read the available stock
		/*
		 * Object stockValue = product.getQuantity(); if (!(stockValue instanceof
		 * Number)) { throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
		 * "Invalid stock information received from Product-Service"); }
		 */
		//int availableStock = ((Number) stockValue).intValue();
		int availableStock = product.getQuantity();

		int requestedQuantity = order.getQuantity();

		// 5. Check whether enough stock is available
		if (requestedQuantity > availableStock) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Insufficient stock. Available: " + availableStock + ", Requested: " + requestedQuantity);
		}

		productClient.reserveStock(order.getProductId(), order.getQuantity());

		// 6. Save only when validation succeeds
		order.setStatus("CREATED");

		try {
			return orderRepository.save(order);
		} catch (RuntimeException ex) {
			try {
				productClient.releaseStock(order.getProductId(), order.getQuantity());
			} catch (RuntimeException compensationError) {
				ex.addSuppressed(compensationError);
			}
			throw ex;
		}
	}

	public List<CustomerOrder> getAllOrders() {
		return orderRepository.findAll();
	}

	public CustomerOrder getOrderById(Long id) {
		return orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
	}

}
