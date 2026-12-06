package com.gcu.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gcu.business.ProductServiceInterface;
import com.gcu.data.entity.Product;
import com.gcu.model.ProductDTO;

/**
 * Milestone 7: REST API for the product catalog.
 *
 * REST API 1: GET /api/products       returns all products in the store
 * REST API 2: GET /api/products/{id}  returns the one product with that id
 *
 * Both return JSON. SecurityConfig puts everything under /api/** behind HTTP Basic
 * authentication, and the username and password are checked against the users table
 * (BCrypt), so a request without a valid login gets 401 Unauthorized.
 *
 * This class is in the presentation layer like the other controllers. It only talks to
 * ProductServiceInterface (business layer), never to the database directly.
 */
@RestController
@RequestMapping(value = "/api/products", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductRestService {

	private final ProductServiceInterface productService;

	/**
	 * Spring injects the same "productService" bean the web pages use (from SpringConfig).
	 *
	 * @param productService the product business service
	 */
	@Autowired
	public ProductRestService(ProductServiceInterface productService) {
		this.productService = productService;
	}

	/**
	 * REST API 1: return all products.
	 *
	 * Returns every product that is for sale (active). Products that were "deleted" while they
	 * were in a cart or order are only hidden (active = false), so they are left out here too,
	 * the same as on the shop page.
	 *
	 * @param sort optional: "name" (default), "price-low" or "price-high"
	 * @return 200 OK with a JSON array of products (empty array if there are none)
	 */
	@GetMapping
	public ResponseEntity<List<ProductDTO>> getAllProducts(
			@RequestParam(name = "sort", required = false, defaultValue = "name") String sort) {
		List<ProductDTO> products = productService.getActiveProducts(sort).stream()
				.map(ProductDTO::fromEntity)
				.collect(Collectors.toList());
		return ResponseEntity.ok(products);
	}

	/**
	 * REST API 2: return a desired product.
	 *
	 * @param id the product id from the URL, for example /api/products/1
	 * @return 200 OK with the product as JSON, or 404 Not Found with a JSON error
	 *         if there is no product with that id or it was removed from the store
	 */
	@GetMapping("/{id}")
	public ResponseEntity<?> getProduct(@PathVariable("id") Long id) {
		Product product = productService.getProduct(id);
		// hidden (inactive) products count as not found, so the API matches the shop pages
		if (product == null || !product.isActive()) {
			return error(HttpStatus.NOT_FOUND, "Product " + id + " was not found", "/api/products/" + id);
		}
		return ResponseEntity.ok(ProductDTO.fromEntity(product));
	}

	/**
	 * Builds the JSON error body the API sends back, for example
	 * {"timestamp": "...", "status": 404, "error": "Not Found", "message": "...", "path": "..."}.
	 * It uses the same field names as Spring Boot's default error JSON, so the 401 from
	 * Spring Security and our 404 look the same to whoever calls the API.
	 */
	private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message, String path) {
		// LinkedHashMap keeps the fields in this order in the JSON
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", LocalDateTime.now().toString());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("message", message);
		body.put("path", path);
		return ResponseEntity.status(status).body(body);
	}
}
