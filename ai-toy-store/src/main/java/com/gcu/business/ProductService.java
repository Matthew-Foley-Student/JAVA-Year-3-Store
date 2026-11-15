package com.gcu.business;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;

import com.gcu.data.ProductDataService;
import com.gcu.data.entity.Category;
import com.gcu.data.entity.Inventory;
import com.gcu.data.entity.Product;
import com.gcu.model.ProductForm;

// Milestone 4: database version of the product module (MySQL products, categories and inventory tables)
// uses ProductDataService, which runs the SQL with Spring JDBC (JdbcTemplate)
// turned on with app.products.in-memory=false in application.properties (the default now)
// SpringConfig creates this class as the "productService" bean (IoC), so it has no @Service
public class ProductService implements ProductServiceInterface {

	private final ProductDataService productDataService;

	public ProductService(ProductDataService productDataService) {
		this.productDataService = productDataService;
	}

	@Override
	public void init() {
		System.out.println("ProductService.init(): products come from MySQL with Spring JDBC");
	}

	@Override
	public void destroy() {
		System.out.println("ProductService.destroy()");
	}

	@Override
	public List<Product> getAllProducts() {
		return productDataService.findAll();
	}

	// sort can be "name", "price-low" or "price-high" (from the shop page dropdown)
	@Override
	public List<Product> getActiveProducts(String sort) {
		return productDataService.findActive(sort);
	}

	@Override
	public List<Product> getProductsByCategory(String categoryName) {
		return productDataService.findActiveByCategory(categoryName);
	}

	@Override
	public List<Product> getFeaturedProducts() {
		return productDataService.findFeatured();
	}

	@Override
	public List<Product> getNewArrivals() {
		return productDataService.findNewest(4);
	}

	@Override
	public Product getProduct(Long id) {
		return productDataService.findById(id);
	}

	@Override
	public List<Category> getCategories() {
		return productDataService.findAllCategories();
	}

	@Override
	public boolean skuExists(String sku) {
		return productDataService.skuExists(sku);
	}

	// product creation: inserts into products and inventory
	@Override
	public Product createProduct(ProductForm form) {
		Product product = new Product();
		copyFormToProduct(form, product);
		return productDataService.create(product);
	}

	@Override
	public Product updateProduct(ProductForm form) {
		Product product = productDataService.findById(form.getId());
		if (product == null) {
			return null;
		}
		copyFormToProduct(form, product);
		productDataService.update(product);
		return productDataService.findById(product.getId());
	}

	// if the product is already in a cart or an order the foreign keys won't let us delete it,
	// so in that case we just set it inactive so it stops showing in the shop
	@Override
	public void deleteProduct(Long id) {
		if (productDataService.findById(id) == null) {
			return;
		}
		if (productDataService.isInCartOrOrder(id)) {
			productDataService.setActive(id, false);
			return;
		}
		try {
			productDataService.delete(id);
		} catch (DataIntegrityViolationException e) {
			// some other table still points at this product, so hide it instead
			productDataService.setActive(id, false);
		}
	}

	// used to fill in the update form with the current values
	@Override
	public ProductForm toForm(Product product) {
		ProductForm form = new ProductForm();
		form.setId(product.getId());
		form.setSku(product.getSku());
		form.setName(product.getName());
		form.setDescription(product.getDescription());
		form.setPrice(product.getPrice());
		form.setCategoryId(product.getCategory().getId());
		form.setQuantity(product.getStock());
		form.setFeatured(product.isFeatured());
		return form;
	}

	private void copyFormToProduct(ProductForm form, Product product) {
		Category category = productDataService.findCategoryById(form.getCategoryId());
		product.setCategory(category);
		product.setSku(form.getSku());
		product.setName(form.getName());
		product.setDescription(form.getDescription());
		product.setPrice(form.getPrice());
		product.setFeatured(form.isFeatured());
		// the quantity is saved to the inventory table by ProductDataService
		Inventory inventory = product.getInventory() != null ? product.getInventory() : new Inventory(product, 0);
		inventory.setQuantityOnHand(form.getQuantity());
		product.setInventory(inventory);
	}
}
