package com.productservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.productservice.entity.Product;
import com.productservice.service.ProductService;

@RestController
@RequestMapping("/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	// load balancing
	@Value("${server.port}")
	private String port;

	@GetMapping("/instance")
	public String getInstance() {
		return "Request handled by Product-Service on port: " + port;
	}

	@PostMapping
	public Product createProduct(@RequestBody Product product) {
		return productService.createProduct(product);
	}

	@GetMapping
	public List<Product> getAllProducts() {
		// System.out.println("Request Handeled by PORT ==" + port);
		return productService.getAllProducts();
	}

	@GetMapping("/{id}")
	public Product getProductById(@PathVariable Long id) throws InterruptedException {
		// Thread.sleep(5000); //uncomment for testing timeout
		Thread.sleep(2000);
		return productService.getProductById(id);
	}

	@DeleteMapping("/delete/{id}")
	public String deleteProduct(@PathVariable Long id) {
		productService.deleteProduct(id);
		return "Product Deleted";
	}

	@PostMapping("/{id}/reserve")
	public ResponseEntity<String> reserveStock(@PathVariable Long id, @RequestParam int quantity) {
		productService.reserveStock(id, quantity);
		return ResponseEntity.ok("Stock reserved successfully");
	}

	@PostMapping("/{id}/release")
	public ResponseEntity<String> releaseStock(@PathVariable Long id, @RequestParam int quantity) {
		productService.releaseStock(id, quantity);
		return ResponseEntity.ok("Stock released successfully");
	}

}