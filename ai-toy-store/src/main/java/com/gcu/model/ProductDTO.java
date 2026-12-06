package com.gcu.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.gcu.data.entity.Product;

/**
 * Milestone 7: the JSON shape of a product in the REST API.
 *
 * The REST service returns this instead of the Product entity. The entity has a link to
 * Inventory, and Inventory links back to Product, so turning the entity straight into JSON
 * would loop forever. This class only has plain fields, so Jackson can write it as is.
 */
public class ProductDTO {

	private Long id;
	private String sku;
	private String name;
	private String description;
	private BigDecimal price;
	private Integer categoryId;
	private String categoryName;
	private boolean featured;
	private LocalDate releaseDate;
	// quantity on hand from the inventory table (0 if there's no inventory row)
	private int stock;

	/** Empty constructor so Jackson can build one when it reads JSON. */
	public ProductDTO() {
	}

	/**
	 * Copies the fields the API shows from a Product entity.
	 *
	 * @param product the product loaded by the business layer
	 * @return the JSON-ready version of the product
	 */
	public static ProductDTO fromEntity(Product product) {
		ProductDTO dto = new ProductDTO();
		dto.id = product.getId();
		dto.sku = product.getSku();
		dto.name = product.getName();
		dto.description = product.getDescription();
		dto.price = product.getPrice();
		// every product has a category (category_id is NOT NULL), but check anyway
		if (product.getCategory() != null) {
			dto.categoryId = product.getCategory().getId();
			dto.categoryName = product.getCategory().getName();
		}
		dto.featured = product.isFeatured();
		dto.releaseDate = product.getReleaseDate();
		dto.stock = product.getStock();
		return dto;
	}

	public Long getId() {
		return id;
	}

	public String getSku() {
		return sku;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public Integer getCategoryId() {
		return categoryId;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public boolean isFeatured() {
		return featured;
	}

	public LocalDate getReleaseDate() {
		return releaseDate;
	}

	public int getStock() {
		return stock;
	}
}
