package com.gcu.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gcu.business.ProductServiceInterface;
import com.gcu.data.entity.Product;

/**
 * REST API providing JSON access to the active product catalog.
 *
 * Reuses the existing product business service and separates
 * API responses from internal JPA persistence entities.
 */
@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    private final ProductServiceInterface productService;

    /**
     * Injects the configured product business service.
     *
     * @param productService product business service
     */
    public ProductRestController(
            ProductServiceInterface productService) {
        this.productService = productService;
    }

    /**
     * Retrieves all active products with optional sorting.
     *
     * @param sort requested catalog sort order
     * @return active products represented as JSON
     */
    @GetMapping
    public List<ProductResponse> getProducts(
            @RequestParam(defaultValue = "name") String sort) {

        return productService.getActiveProducts(sort)
                .stream()
                .map(ProductResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves an individual active product.
     *
     * @param id unique product identifier
     * @return product response or HTTP 404
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(
            @PathVariable Long id) {

        Product product = productService.getProduct(id);

        if (product == null || !product.isActive()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ProductResponse.from(product));
    }

    /**
     * Immutable API response containing public catalog information.
     */
    public record ProductResponse(
            Long id,
            String sku,
            String name,
            String description,
            BigDecimal price,
            Integer categoryId,
            int stock,
            boolean featured) {

        /**
         * Converts a persistence entity into a safe API response.
         *
         * @param product source product
         * @return public product representation
         */
        public static ProductResponse from(Product product) {
            return new ProductResponse(
                    product.getId(),
                    product.getSku(),
                    product.getName(),
                    product.getDescription(),
                    product.getPrice(),
                    product.getCategory() == null
                            ? null : product.getCategory().getId(),
                    product.getStock(),
                    product.isFeatured());
        }
    }
}
