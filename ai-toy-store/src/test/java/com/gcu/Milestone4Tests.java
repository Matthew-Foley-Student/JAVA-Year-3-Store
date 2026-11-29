package com.gcu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.gcu.business.ProductService;
import com.gcu.business.ProductServiceInterface;
import com.gcu.business.UserService;
import com.gcu.business.UserServiceInterface;
import com.gcu.data.entity.Product;

// Milestone 6: posts include the CSRF token, and the product tests run as an ADMIN user
// checks the Milestone 4 requirements: registration, login and product creation
// save to and read from the database with Spring JDBC.
// The tests use the H2 in-memory database (test application.properties) so MySQL doesn't have to be running.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@TestPropertySource(properties = { "app.users.in-memory=false", "app.products.in-memory=false" })
class Milestone4Tests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserServiceInterface userService;

	@Autowired
	private ProductServiceInterface productService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	// H2 starts empty, so add the same categories as Dominick's SQL script
	@BeforeEach
	void addCategories() {
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categories", Integer.class);
		if (count == 0) {
			jdbcTemplate.update("INSERT INTO categories (category_name, description) VALUES "
					+ "('AI Toy Models', 'Robotic dogs, cats, and dolls'), ('Accessories', 'Chargers'), "
					+ "('Add-ons', 'Extra features'), ('Merchandise', 'Mugs and shirts')");
		}
	}

	private int count(String sql, Object... args) {
		return jdbcTemplate.queryForObject(sql, Integer.class, args);
	}

	@Test
	void springInjectsTheDatabaseBeans() {
		assertTrue(userService instanceof UserService);
		assertTrue(productService instanceof ProductService);
		assertEquals(4, productService.getCategories().size());
	}

	@Test
	void registrationSavesToUsersTable() throws Exception {
		mvc.perform(post("/sign-up").with(csrf())
				.param("firstName", "Data").param("lastName", "Base").param("email", "DB@Test.com")
				.param("phone", "602-555-1111").param("username", "dbuser").param("password", "secret123"))
				.andExpect(redirectedUrl("/account"));

		assertEquals(1, count("SELECT COUNT(*) FROM users WHERE username = 'dbuser' AND email = 'db@test.com'"));
		// the password is stored as a BCrypt hash, never the plain text
		String hash = jdbcTemplate.queryForObject("SELECT password_hash FROM users WHERE username = 'dbuser'",
				String.class);
		assertTrue(hash.startsWith("$2"));
		assertTrue(userService.usernameTaken("DBUSER"));
		assertTrue(userService.emailTaken("db@test.com"));
	}

	@Test
	void duplicateUsernameIsRejected() throws Exception {
		mvc.perform(post("/sign-up").with(csrf())
				.param("firstName", "A").param("lastName", "B").param("email", "dup1@test.com")
				.param("phone", "602-555-2222").param("username", "dupuser").param("password", "secret123"))
				.andExpect(redirectedUrl("/account"));
		mvc.perform(post("/sign-up").with(csrf())
				.param("firstName", "A").param("lastName", "B").param("email", "dup2@test.com")
				.param("phone", "602-555-2222").param("username", "dupuser").param("password", "secret123"))
				.andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("signUpForm", "username"));
		assertEquals(1, count("SELECT COUNT(*) FROM users WHERE username = 'dupuser'"));
	}

	@Test
	void loginChecksTheDatabase() throws Exception {
		mvc.perform(post("/sign-up").with(csrf())
				.param("firstName", "Log").param("lastName", "In").param("email", "login@test.com")
				.param("phone", "602-555-3333").param("username", "loginuser").param("password", "secret123"))
				.andExpect(redirectedUrl("/account"));

		// username or email both work (Milestone 6: the POST /login is handled by Spring Security)
		mvc.perform(formLogin("/login").user("loginuser").password("secret123"))
				.andExpect(redirectedUrl("/account"));
		mvc.perform(formLogin("/login").user("login@test.com").password("secret123"))
				.andExpect(redirectedUrl("/account"));
		// wrong password goes back to the login page with an error
		mvc.perform(formLogin("/login").user("loginuser").password("wrong"))
				.andExpect(redirectedUrl("/login?error"));
		assertNull(userService.login("nobody", "secret123"));
	}

	@Test
	@WithMockUser(roles = "ADMIN") // Milestone 6: product pages are for admins
	void productCreationSavesProductAndInventory() throws Exception {
		mvc.perform(post("/products/create").with(csrf())
				.param("sku", "DB-TEST-001").param("name", "Database Toy").param("description", "Made in a test")
				.param("categoryId", "1").param("price", "24.99").param("quantity", "7").param("featured", "true"))
				.andExpect(status().is3xxRedirection());

		assertEquals(1, count("SELECT COUNT(*) FROM products WHERE sku = 'DB-TEST-001'"));
		assertEquals(7, count("SELECT i.quantity_on_hand FROM inventory i JOIN products p "
				+ "ON p.product_id = i.product_id WHERE p.sku = 'DB-TEST-001'"));
		assertTrue(productService.skuExists("DB-TEST-001"));
		assertTrue(productService.getFeaturedProducts().stream().anyMatch(p -> p.getSku().equals("DB-TEST-001")));
	}

	@Test
	@WithMockUser(roles = "ADMIN") // Milestone 6: product pages are for admins
	void productUpdateAndDelete() throws Exception {
		mvc.perform(post("/products/create").with(csrf())
				.param("sku", "DB-TEST-002").param("name", "Old Name").param("categoryId", "2")
				.param("price", "5.00").param("quantity", "1"))
				.andExpect(status().is3xxRedirection());
		Long id = jdbcTemplate.queryForObject("SELECT product_id FROM products WHERE sku = 'DB-TEST-002'", Long.class);

		mvc.perform(post("/products/update").with(csrf())
				.param("id", id.toString()).param("sku", "DB-TEST-002").param("name", "New Name")
				.param("categoryId", "3").param("price", "6.50").param("quantity", "12"))
				.andExpect(status().is3xxRedirection());
		Product updated = productService.getProduct(id);
		assertEquals("New Name", updated.getName());
		assertEquals("Add-ons", updated.getCategory().getName());
		assertEquals(12, updated.getStock());

		mvc.perform(post("/products/delete/" + id).with(csrf())).andExpect(status().is3xxRedirection());
		assertNull(productService.getProduct(id));
		assertEquals(0, count("SELECT COUNT(*) FROM inventory WHERE product_id = ?", id));
	}

	@Test
	@WithMockUser(roles = "ADMIN") // Milestone 6: product pages are for admins
	void duplicateSkuIsRejected() throws Exception {
		mvc.perform(post("/products/create").with(csrf())
				.param("sku", "DB-TEST-003").param("name", "First").param("categoryId", "1")
				.param("price", "1.00").param("quantity", "1"))
				.andExpect(status().is3xxRedirection());
		mvc.perform(post("/products/create").with(csrf())
				.param("sku", "DB-TEST-003").param("name", "Second").param("categoryId", "1")
				.param("price", "1.00").param("quantity", "1"))
				.andExpect(status().isOk())
				.andExpect(model().attributeHasFieldErrors("productForm", "sku"));
		assertEquals(1, count("SELECT COUNT(*) FROM products WHERE sku = 'DB-TEST-003'"));
	}

	@Test
	@WithMockUser(roles = "ADMIN") // Milestone 6: product pages are for admins
	void pagesLoadFromTheDatabase() throws Exception {
		mvc.perform(get("/products")).andExpect(status().isOk());
		mvc.perform(get("/shop")).andExpect(status().isOk());
		mvc.perform(get("/")).andExpect(status().isOk());
		mvc.perform(get("/sign-up")).andExpect(status().isOk());
		mvc.perform(get("/login")).andExpect(status().isOk());
		mvc.perform(get("/products/create")).andExpect(status().isOk());
		assertFalse(productService.getCategories().isEmpty());
		assertNotNull(productService.getActiveProducts("price-low"));
	}
}
