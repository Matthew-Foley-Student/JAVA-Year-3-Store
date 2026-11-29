package com.gcu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.gcu.business.UserServiceInterface;
import com.gcu.security.AppUserDetails;

// checks the Milestone 6 requirements: Spring Security login and logout with BCrypt passwords
// from the MySQL users table, public vs. protected pages, the ADMIN role for the product pages,
// and CSRF protection on forms. Uses the H2 in-memory database like the Milestone 4 tests.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@TestPropertySource(properties = { "app.users.in-memory=false", "app.products.in-memory=false" })
class Milestone6Tests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private UserServiceInterface userService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void addCategories() {
		Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM categories", Integer.class);
		if (count == 0) {
			jdbcTemplate.update("INSERT INTO categories (category_name, description) VALUES "
					+ "('AI Toy Models', 'Robotic dogs, cats, and dolls'), ('Accessories', 'Chargers'), "
					+ "('Add-ons', 'Extra features'), ('Merchandise', 'Mugs and shirts')");
		}
	}

	private void signUp(String username, String email, String password) throws Exception {
		mvc.perform(post("/sign-up").with(csrf())
				.param("firstName", "Sec").param("lastName", "Test").param("email", email)
				.param("phone", "602-555-6666").param("username", username).param("password", password))
				.andExpect(redirectedUrl("/account"));
	}

	@Test
	void publicPagesDoNotNeedALogin() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk());
		mvc.perform(get("/home")).andExpect(status().isOk());
		mvc.perform(get("/shop")).andExpect(status().isOk());
		mvc.perform(get("/about-us")).andExpect(status().isOk());
		mvc.perform(get("/help-faqs")).andExpect(status().isOk());
		mvc.perform(get("/login")).andExpect(status().isOk());
		mvc.perform(get("/sign-up")).andExpect(status().isOk());
	}

	@Test
	void protectedPagesRedirectToLogin() throws Exception {
		mvc.perform(get("/account")).andExpect(redirectedUrlPattern("**/login"));
		mvc.perform(get("/cart")).andExpect(redirectedUrlPattern("**/login"));
		mvc.perform(get("/products")).andExpect(redirectedUrlPattern("**/login"));
		mvc.perform(get("/products/create")).andExpect(redirectedUrlPattern("**/login"));
	}

	@Test
	void registrationStoresABCryptHashAndTheCustomerRole() throws Exception {
		signUp("secuser", "sec@test.com", "secret123");
		String hash = jdbcTemplate.queryForObject("SELECT password_hash FROM users WHERE username = 'secuser'",
				String.class);
		// BCrypt hashes are 60 characters and start with $2a$ (the same checks as Dominick's SQL test)
		assertEquals(60, hash.length());
		assertTrue(hash.startsWith("$2a$"));
		assertFalse(hash.contains("secret123"));
		assertTrue(passwordEncoder.matches("secret123", hash));
		assertEquals("CUSTOMER",
				jdbcTemplate.queryForObject("SELECT role FROM users WHERE username = 'secuser'", String.class));
	}

	@Test
	void signUpLogsTheNewUserIn() throws Exception {
		MvcResult result = mvc.perform(post("/sign-up").with(csrf())
				.param("firstName", "New").param("lastName", "User").param("email", "new@test.com")
				.param("phone", "602-555-7777").param("username", "newuser").param("password", "secret123"))
				.andExpect(redirectedUrl("/account"))
				.andExpect(authenticated().withUsername("newuser").withRoles("CUSTOMER"))
				.andReturn();
		MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
		mvc.perform(get("/account").session(session))
				.andExpect(status().isOk())
				.andExpect(content().string(Matchers.containsString("new@test.com")));
	}

	@Test
	void loginWithUsernameOrEmailThroughSpringSecurity() throws Exception {
		signUp("loginsec", "loginsec@test.com", "secret123");
		mvc.perform(formLogin("/login").user("loginsec").password("secret123"))
				.andExpect(redirectedUrl("/account"))
				.andExpect(authenticated().withUsername("loginsec").withRoles("CUSTOMER"));
		mvc.perform(formLogin("/login").user("LoginSec@Test.com").password("secret123"))
				.andExpect(authenticated());
	}

	@Test
	void badLoginsAreRejected() throws Exception {
		signUp("badlogin", "badlogin@test.com", "secret123");
		mvc.perform(formLogin("/login").user("badlogin").password("wrong"))
				.andExpect(redirectedUrl("/login?error"))
				.andExpect(unauthenticated());
		mvc.perform(formLogin("/login").user("nobody").password("secret123"))
				.andExpect(redirectedUrl("/login?error"))
				.andExpect(unauthenticated());
	}

	@Test
	void userDetailsServiceLoadsFromTheUsersTable() throws Exception {
		signUp("detailsuser", "details@test.com", "secret123");
		UserDetails details = userService.loadUserByUsername("detailsuser");
		assertTrue(details instanceof AppUserDetails);
		assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
		assertTrue(details.getPassword().startsWith("$2a$"));
		try {
			userService.loadUserByUsername("missing-user");
			assertTrue(false, "should have thrown");
		} catch (UsernameNotFoundException expected) {
			// a missing user is reported to Spring Security as a bad login
		}
	}

	@Test
	void customersCannotOpenTheProductAdminPages() throws Exception {
		mvc.perform(get("/products").with(user("shopper").roles("CUSTOMER")))
				.andExpect(status().isForbidden())
				.andExpect(forwardedUrl("/access-denied"));
		mvc.perform(post("/products/delete/1").with(csrf()).with(user("shopper").roles("CUSTOMER")))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminsCanOpenTheProductAdminPages() throws Exception {
		// promote a real account to ADMIN in the database, then log in with it
		signUp("adminsec", "adminsec@test.com", "admin123");
		jdbcTemplate.update("UPDATE users SET role = 'ADMIN' WHERE username = 'adminsec'");
		MvcResult login = mvc.perform(formLogin("/login").user("adminsec").password("admin123"))
				.andExpect(authenticated().withRoles("ADMIN"))
				.andReturn();
		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
		mvc.perform(get("/products").session(session)).andExpect(status().isOk());
		mvc.perform(get("/products/create").session(session)).andExpect(status().isOk());
	}

	@Test
	void formsNeedTheCsrfToken() throws Exception {
		mvc.perform(post("/sign-up")
				.param("firstName", "No").param("lastName", "Token").param("email", "notoken@test.com")
				.param("phone", "602-555-8888").param("username", "notoken").param("password", "secret123"))
				.andExpect(status().isForbidden());
		assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users WHERE username = 'notoken'",
				Integer.class));
	}

	@Test
	void logoutEndsTheSession() throws Exception {
		signUp("logoutuser", "logout@test.com", "secret123");
		MvcResult login = mvc.perform(formLogin("/login").user("logoutuser").password("secret123"))
				.andExpect(authenticated()).andReturn();
		MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
		mvc.perform(get("/account").session(session)).andExpect(status().isOk());

		mvc.perform(post("/logout").with(csrf()).session(session))
				.andExpect(redirectedUrl("/login?logout"))
				.andExpect(unauthenticated());
		assertTrue(session.isInvalid());
	}

	@Test
	void headerShowsTheRightLinks() throws Exception {
		mvc.perform(get("/home"))
				.andExpect(content().string(Matchers.containsString("Sign In")))
				.andExpect(content().string(Matchers.not(Matchers.containsString("Log Out"))));
		mvc.perform(get("/home").with(user("admin").roles("ADMIN")))
				.andExpect(content().string(Matchers.containsString("Log Out")))
				.andExpect(content().string(Matchers.containsString("Manage Products")));
		mvc.perform(get("/home").with(user("shopper").roles("CUSTOMER")))
				.andExpect(content().string(Matchers.not(Matchers.containsString("Manage Products"))));
	}
}
