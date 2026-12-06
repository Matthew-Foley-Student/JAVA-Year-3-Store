package com.gcu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.gcu.business.ProductServiceInterface;
import com.gcu.business.UserServiceInterface;
import com.gcu.data.entity.Product;
import com.gcu.model.ProductForm;
import com.gcu.model.SignUpForm;

/**
 * Milestone 7: tests for the product REST API (API-01 to API-12 in the test plan).
 *
 * The requests use real HTTP Basic headers (httpBasic(...)) instead of a mock user, so every
 * test goes through the whole login: Spring Security loads the account from the users table
 * and checks the password with BCrypt. Uses the H2 in-memory database like the other tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@TestPropertySource(properties = { "app.users.in-memory=false", "app.products.in-memory=false" })
class Milestone7Tests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserServiceInterface userService;

	@Autowired
	private ProductServiceInterface productService;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	// id of the test product, set in setUp()
	private Long robotDogId;

	/** Adds the categories, two products and a customer and admin account once (H2 keeps them between tests). */
	@BeforeEach
	void setUp() {
		Integer categories = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categories", Integer.class);
		if (categories == 0) {
			jdbcTemplate.update("INSERT INTO categories (category_name, description) VALUES "
					+ "('AI Toy Models', 'Robotic dogs, cats, and dolls'), ('Accessories', 'Chargers'), "
					+ "('Add-ons', 'Extra features'), ('Merchandise', 'Mugs and shirts')");
		}
		Integer categoryId = jdbcTemplate.queryForObject(
				"SELECT category_id FROM categories WHERE category_name = 'AI Toy Models'", Integer.class);
		if (!productService.skuExists("API-DOG")) {
			productService.createProduct(product("API-DOG", "API Robot Dog", "49.99", categoryId, 12));
			productService.createProduct(product("API-CAT", "API Robot Cat", "39.99", categoryId, 5));
		}
		robotDogId = jdbcTemplate.queryForObject("SELECT product_id FROM products WHERE sku = 'API-DOG'", Long.class);
		if (!userService.usernameTaken("apicustomer")) {
			userService.register(signUp("apicustomer", "apicustomer@test.com", "secret123"));
			userService.register(signUp("apiadmin", "apiadmin@test.com", "admin123"));
			jdbcTemplate.update("UPDATE users SET role = 'ADMIN' WHERE username = 'apiadmin'");
		}
	}

	private ProductForm product(String sku, String name, String price, Integer categoryId, int quantity) {
		ProductForm form = new ProductForm();
		form.setSku(sku);
		form.setName(name);
		form.setDescription(name + " for the REST API tests");
		form.setPrice(new BigDecimal(price));
		form.setCategoryId(categoryId);
		form.setQuantity(quantity);
		return form;
	}

	private SignUpForm signUp(String username, String email, String password) {
		SignUpForm form = new SignUpForm();
		form.setFirstName("Api");
		form.setLastName("Tester");
		form.setEmail(email);
		form.setPhone("602-555-7777");
		form.setUsername(username);
		form.setPassword(password);
		return form;
	}

	// API-01: REST API 1 returns all products as JSON for a logged in user
	@Test
	void getAllProductsWithValidLogin() throws Exception {
		mvc.perform(get("/api/products").with(httpBasic("apicustomer", "secret123")))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$").isArray())
				.andExpect(jsonPath("$[*].sku", Matchers.hasItems("API-DOG", "API-CAT")))
				// the password hash or inventory back link must never be in the JSON
				.andExpect(content().string(Matchers.not(Matchers.containsString("password"))));
	}

	// API-02: REST API 2 returns the product that was asked for
	@Test
	void getOneProductWithValidLogin() throws Exception {
		mvc.perform(get("/api/products/" + robotDogId).with(httpBasic("apicustomer", "secret123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(robotDogId))
				.andExpect(jsonPath("$.sku").value("API-DOG"))
				.andExpect(jsonPath("$.name").value("API Robot Dog"))
				.andExpect(jsonPath("$.price").value(49.99))
				.andExpect(jsonPath("$.categoryName").value("AI Toy Models"))
				.andExpect(jsonPath("$.stock").value(12));
	}

	// API-03: an id that doesn't exist gets 404 with a JSON error
	@Test
	void unknownProductIsNotFound() throws Exception {
		mvc.perform(get("/api/products/999999").with(httpBasic("apicustomer", "secret123")))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.error").value("Not Found"))
				.andExpect(jsonPath("$.message").value("Product 999999 was not found"));
	}

	// API-04: no login at all gets 401 and the Basic challenge, not a redirect to the HTML login page
	@Test
	void noLoginIsUnauthorized() throws Exception {
		mvc.perform(get("/api/products"))
				.andExpect(status().isUnauthorized())
				.andExpect(header().string("WWW-Authenticate", Matchers.containsString("Basic")));
		mvc.perform(get("/api/products/" + robotDogId))
				.andExpect(status().isUnauthorized());
	}

	// API-05: a wrong password gets 401
	@Test
	void wrongPasswordIsUnauthorized() throws Exception {
		mvc.perform(get("/api/products").with(httpBasic("apicustomer", "wrongpassword")))
				.andExpect(status().isUnauthorized());
	}

	// API-06: the JSON matches what is in the products table
	@Test
	void jsonMatchesTheDatabase() throws Exception {
		Integer activeCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM products WHERE active = TRUE", Integer.class);
		BigDecimal price = jdbcTemplate.queryForObject("SELECT price FROM products WHERE product_id = ?",
				BigDecimal.class, robotDogId);
		mvc.perform(get("/api/products").with(httpBasic("apicustomer", "secret123")))
				.andExpect(jsonPath("$.length()").value(activeCount));
		mvc.perform(get("/api/products/" + robotDogId).with(httpBasic("apicustomer", "secret123")))
				.andExpect(jsonPath("$.price").value(price.doubleValue()));
	}

	// API-07: a username that isn't in the users table gets 401
	@Test
	void unknownUserIsUnauthorized() throws Exception {
		mvc.perform(get("/api/products").with(httpBasic("nobody", "secret123")))
				.andExpect(status().isUnauthorized());
	}

	// API-08: the email works as the username too, same as the login page
	@Test
	void emailWorksAsUsername() throws Exception {
		mvc.perform(get("/api/products").with(httpBasic("apicustomer@test.com", "secret123")))
				.andExpect(status().isOk());
	}

	// API-09: both roles can read the catalog
	@Test
	void adminCanUseTheApiToo() throws Exception {
		mvc.perform(get("/api/products").with(httpBasic("apiadmin", "admin123")))
				.andExpect(status().isOk());
		mvc.perform(get("/api/products/" + robotDogId).with(httpBasic("apiadmin", "admin123")))
				.andExpect(status().isOk());
	}

	// API-10: the API is stateless, so no session is made for a Basic request
	@Test
	void apiDoesNotCreateASession() throws Exception {
		mvc.perform(get("/api/products").with(httpBasic("apicustomer", "secret123")))
				.andExpect(status().isOk())
				.andExpect(request().sessionAttributeDoesNotExist("SPRING_SECURITY_CONTEXT"));
	}

	// API-11: a product removed from the store (active = false) isn't returned
	@Test
	void hiddenProductIsNotReturned() throws Exception {
		Product hidden = productService.createProduct(product("API-HIDDEN-" + System.nanoTime(), "Hidden Toy", "9.99",
				jdbcTemplate.queryForObject("SELECT category_id FROM categories WHERE category_name = 'Accessories'",
						Integer.class), 1));
		jdbcTemplate.update("UPDATE products SET active = FALSE WHERE product_id = ?", hidden.getId());
		mvc.perform(get("/api/products/" + hidden.getId()).with(httpBasic("apicustomer", "secret123")))
				.andExpect(status().isNotFound());
		mvc.perform(get("/api/products").with(httpBasic("apicustomer", "secret123")))
				.andExpect(jsonPath("$[*].id", Matchers.not(Matchers.hasItem(hidden.getId().intValue()))));
	}

	// API-12: the web pages still use the form login from Milestone 6 (Basic doesn't leak into them)
	@Test
	void webPagesStillUseFormLogin() throws Exception {
		mvc.perform(get("/account"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrlPattern("**/login"));
		assertEquals(Integer.valueOf(1),
				jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username = 'apiadmin' AND role = 'ADMIN'",
						Integer.class));
	}
}
