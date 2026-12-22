package com.orderservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.orderservice.entity.CustomerOrder;
import com.orderservice.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {

	@Autowired
	private OrderService orderService;

	@PostMapping
	public CustomerOrder createOrder(@RequestBody CustomerOrder order) {
		return orderService.createOrder(order);
	}

	@GetMapping
	public List<CustomerOrder> getAllOrders() {
		return orderService.getAllOrders();
	}
	
	@GetMapping("/getOrderId")
	public CustomerOrder getOrderById(@RequestParam Long id) {
		return orderService.getOrderById(id);
		
	}

}
