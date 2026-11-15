package com.gcu.data;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.gcu.data.entity.Category;
import com.gcu.data.entity.Inventory;
import com.gcu.data.entity.Product;

// Milestone 4: data access for the product creation module using Spring JDBC (JdbcTemplate)
// works with the products, categories and inventory tables from Dominick's schema
// used by ProductService
@Repository
public class ProductDataService implements DataAccessInterface<Product> {

	// every product query joins its category, and its inventory row for the stock count
	private static final String SELECT_PRODUCT = "SELECT p.product_id, p.sku, p.product_name, p.description, p.price, "
			+ "p.active, p.release_date, p.is_featured, p.created_at, "
			+ "c.category_id, c.category_name, c.description AS category_description, "
			+ "i.inventory_id, i.quantity_on_hand, i.updated_at AS inventory_updated_at "
			+ "FROM products p "
			+ "JOIN categories c ON c.category_id = p.category_id "
			+ "LEFT JOIN inventory i ON i.product_id = p.product_id";

	private final JdbcTemplate jdbcTemplate;

	public ProductDataService(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// turns one joined row into a Product with its Category and Inventory filled in
	private final RowMapper<Product> productMapper = (ResultSet rs, int rowNum) -> {
		Category category = new Category();
		category.setId(rs.getInt("category_id"));
		category.setName(rs.getString("category_name"));
		category.setDescription(rs.getString("category_description"));

		Product product = new Product();
		product.setId(rs.getLong("product_id"));
		product.setSku(rs.getString("sku"));
		product.setName(rs.getString("product_name"));
		product.setDescription(rs.getString("description"));
		product.setPrice(rs.getBigDecimal("price"));
		product.setActive(rs.getBoolean("active"));
		if (rs.getDate("release_date") != null) {
			product.setReleaseDate(rs.getDate("release_date").toLocalDate());
		}
		product.setFeatured(rs.getBoolean("is_featured"));
		if (rs.getTimestamp("created_at") != null) {
			product.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
		}
		product.setCategory(category);

		// LEFT JOIN, so inventory_id is null if the product has no inventory row yet
		long inventoryId = rs.getLong("inventory_id");
		if (!rs.wasNull()) {
			Inventory inventory = new Inventory(product, rs.getInt("quantity_on_hand"));
			inventory.setId(inventoryId);
			if (rs.getTimestamp("inventory_updated_at") != null) {
				inventory.setUpdatedAt(rs.getTimestamp("inventory_updated_at").toLocalDateTime());
			}
			product.setInventory(inventory);
		}
		return product;
	};

	private final RowMapper<Category> categoryMapper = (ResultSet rs, int rowNum) -> {
		Category category = new Category();
		category.setId(rs.getInt("category_id"));
		category.setName(rs.getString("category_name"));
		category.setDescription(rs.getString("description"));
		return category;
	};

	// ---------- CRUD (DataAccessInterface) ----------

	@Override
	public List<Product> findAll() {
		return jdbcTemplate.query(SELECT_PRODUCT + " ORDER BY p.product_id", productMapper);
	}

	@Override
	public Product findById(Long id) {
		List<Product> products = jdbcTemplate.query(SELECT_PRODUCT + " WHERE p.product_id = ?", productMapper, id);
		return products.isEmpty() ? null : products.get(0);
	}

	// product creation: inserts the product, then its inventory row, in one transaction
	// (if the inventory insert fails the product insert is rolled back too)
	@Override
	@Transactional
	public Product create(Product product) {
		String sql = "INSERT INTO products (category_id, sku, product_name, description, price, active, is_featured, created_at) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
		LocalDateTime now = LocalDateTime.now();
		KeyHolder keyHolder = new GeneratedKeyHolder();
		jdbcTemplate.update(connection -> {
			PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			ps.setInt(1, product.getCategory().getId());
			ps.setString(2, product.getSku());
			ps.setString(3, product.getName());
			ps.setString(4, product.getDescription());
			ps.setBigDecimal(5, product.getPrice());
			ps.setBoolean(6, product.isActive());
			ps.setBoolean(7, product.isFeatured());
			ps.setTimestamp(8, Timestamp.valueOf(now));
			return ps;
		}, keyHolder);
		Long id = keyHolder.getKey().longValue();

		// every product gets a row in inventory
		jdbcTemplate.update("INSERT INTO inventory (product_id, quantity_on_hand, updated_at) VALUES (?, ?, ?)", id,
				product.getStock(), Timestamp.valueOf(now));
		return findById(id);
	}

	// updates the product row and its quantity in inventory
	@Override
	@Transactional
	public boolean update(Product product) {
		int rows = jdbcTemplate.update(
				"UPDATE products SET category_id = ?, sku = ?, product_name = ?, description = ?, price = ?, "
						+ "active = ?, is_featured = ? WHERE product_id = ?",
				product.getCategory().getId(), product.getSku(), product.getName(), product.getDescription(),
				product.getPrice(), product.isActive(), product.isFeatured(), product.getId());
		if (rows == 0) {
			return false;
		}
		Timestamp now = Timestamp.valueOf(LocalDateTime.now());
		int inventoryRows = jdbcTemplate.update(
				"UPDATE inventory SET quantity_on_hand = ?, updated_at = ? WHERE product_id = ?", product.getStock(),
				now, product.getId());
		if (inventoryRows == 0) {
			jdbcTemplate.update("INSERT INTO inventory (product_id, quantity_on_hand, updated_at) VALUES (?, ?, ?)",
					product.getId(), product.getStock(), now);
		}
		return true;
	}

	// deletes the inventory row first because of the foreign key, then the product
	@Override
	@Transactional
	public boolean delete(Long id) {
		jdbcTemplate.update("DELETE FROM inventory WHERE product_id = ?", id);
		return jdbcTemplate.update("DELETE FROM products WHERE product_id = ?", id) == 1;
	}

	// ---------- extra queries for the shop and product pages ----------

	// sort can be "name", "price-low" or "price-high"
	public List<Product> findActive(String sort) {
		String orderBy = " ORDER BY p.product_name";
		if ("price-low".equals(sort)) {
			orderBy = " ORDER BY p.price ASC";
		} else if ("price-high".equals(sort)) {
			orderBy = " ORDER BY p.price DESC";
		}
		return jdbcTemplate.query(SELECT_PRODUCT + " WHERE p.active = TRUE" + orderBy, productMapper);
	}

	public List<Product> findActiveByCategory(String categoryName) {
		return jdbcTemplate.query(SELECT_PRODUCT + " WHERE p.active = TRUE AND c.category_name = ? ORDER BY p.product_name",
				productMapper, categoryName);
	}

	public List<Product> findFeatured() {
		return jdbcTemplate.query(SELECT_PRODUCT + " WHERE p.active = TRUE AND p.is_featured = TRUE ORDER BY p.product_name",
				productMapper);
	}

	public List<Product> findNewest(int limit) {
		return jdbcTemplate.query(
				SELECT_PRODUCT + " WHERE p.active = TRUE ORDER BY p.created_at DESC, p.product_id DESC LIMIT ?",
				productMapper, limit);
	}

	public boolean skuExists(String sku) {
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM products WHERE sku = ?", Integer.class, sku);
		return count != null && count > 0;
	}

	// true if the product is in someone's cart or in an order (foreign keys block deleting it then)
	public boolean isInCartOrOrder(Long id) {
		Integer carts = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM cart_items WHERE product_id = ?",
				Integer.class, id);
		Integer orders = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM order_items WHERE product_id = ?",
				Integer.class, id);
		return (carts != null && carts > 0) || (orders != null && orders > 0);
	}

	// hides a product from the shop without deleting it
	public boolean setActive(Long id, boolean active) {
		return jdbcTemplate.update("UPDATE products SET active = ? WHERE product_id = ?", active, id) == 1;
	}

	public List<Category> findAllCategories() {
		return jdbcTemplate.query("SELECT category_id, category_name, description FROM categories ORDER BY category_id",
				categoryMapper);
	}

	public Category findCategoryById(Integer id) {
		List<Category> categories = jdbcTemplate.query(
				"SELECT category_id, category_name, description FROM categories WHERE category_id = ?", categoryMapper,
				id);
		return categories.isEmpty() ? null : categories.get(0);
	}
}
