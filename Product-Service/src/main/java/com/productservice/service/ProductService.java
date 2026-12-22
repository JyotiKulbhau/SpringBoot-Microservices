package com.productservice.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.productservice.entity.Product;
import com.productservice.repository.ProductRepository;


@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	public Product createProduct(Product product) {
		return productRepository.save(product);
	}

	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	public void deleteProduct(Long id) {

		Product product = productRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Product Not Found for id " + id));
		productRepository.delete(product);
	}

	public Product getProductById(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new RuntimeException("Product Not Found"));
	}

	@Transactional
	public void reserveStock(Long productId, int quantity) {

		if (quantity <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
		}

		int updated = productRepository.decreaseStockIfAvailable(productId, quantity);

		if (updated == 0) {
			if (!productRepository.existsById(productId)) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
			}
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock");
		}
	}

	@Transactional
	public void releaseStock(Long productId, int quantity) {

		if (quantity <= 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be greater than zero");
		}

		int updated = productRepository.increaseStock(productId, quantity);

		if (updated == 0) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
		}
	}
}
