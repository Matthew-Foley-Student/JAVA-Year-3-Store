package com.gcu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.gcu.business.InMemoryProductService;
import com.gcu.business.InMemoryUserService;
import com.gcu.business.ProductServiceInterface;
import com.gcu.business.UserServiceInterface;
import com.gcu.data.entity.User;

/**
 * Regression tests for dependency injection, product management,
 * authentication, validation and role-based authorization.
 *
 * Tests use isolated in-memory services rather than live MySQL data.
 */
@SpringBootTest(properties = {
    "app.users.in-memory=true",
    "app.products.in-memory=true"
})
@AutoConfigureMockMvc
@DirtiesContext
class Milestone3Tests {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserServiceInterface userService;

    @Autowired
    private ProductServiceInterface productService;

    /**
     * Assigns a role to the isolated test account.
     */
    private Long testUserWithRole(String role) {
        assertTrue(userService instanceof InMemoryUserService);

        User user = userService.login("testuser", "password123");
        assertNotNull(user);

        user.setRole(role);
        return user.getId();
    }

    /**
     * Verifies Spring dependency injection and sample data.
     */
    @Test
    void springInjectsTheInMemoryBeans() {
        assertTrue(userService instanceof InMemoryUserService);
        assertTrue(productService instanceof InMemoryProductService);
        assertTrue(productService.skuExists("TOY-DOG-001"));
        assertNotNull(userService.login("testuser", "password123"));
    }

    /**
     * Verifies authorized product creation and persistence
     * within the in-memory service.
     */
    @Test
    void createProductWithoutDatabase() throws Exception {
        Long adminId = testUserWithRole("ADMIN");
        int before = productService.getAllProducts().size();

        mvc.perform(post("/products/create")
                .sessionAttr("userId", adminId)
                .param("sku", "TEST-001")
                .param("name", "Test Toy")
                .param("categoryId", "1")
                .param("price", "9.99")
                .param("quantity", "3"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern("/products/*"));

        assertEquals(before + 1,
                productService.getAllProducts().size());

        assertTrue(productService.skuExists("TEST-001"));
    }

    /**
     * Verifies server-side validation for an authorized administrator.
     */
    @Test
    void createProductShowsErrors() throws Exception {
        Long adminId = testUserWithRole("ADMIN");

        mvc.perform(post("/products/create")
                .sessionAttr("userId", adminId)
                .param("sku", "TOY-DOG-001"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors(
                        "productForm", "sku", "name",
                        "price", "categoryId"));
    }

    /**
     * Verifies registration, successful login and invalid credentials.
     */
    @Test
    void signUpThenLogin() throws Exception {
        mvc.perform(post("/sign-up")
                .param("firstName", "Test")
                .param("lastName", "Two")
                .param("email", "two@test.com")
                .param("phone", "602-555-0000")
                .param("username", "testtwo")
                .param("password", "secret123"))
                .andExpect(redirectedUrl("/account"));

        mvc.perform(post("/login")
                .param("username", "testtwo")
                .param("password", "secret123"))
                .andExpect(redirectedUrl("/account"));

        mvc.perform(post("/login")
                .param("username", "testtwo")
                .param("password", "wrong"))
                .andExpect(status().isOk());
    }

    /**
     * Guests must authenticate before managing products.
     */
    @Test
    void guestCannotAccessAdministration() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mvc.perform(post("/products/create"))
                .andExpect(redirectedUrl("/login"));
    }

    /**
     * Authenticated customers cannot manage products.
     */
    @Test
    void customerCannotAccessAdministration() throws Exception {
        Long customerId = testUserWithRole("CUSTOMER");

        mvc.perform(get("/products")
                .sessionAttr("userId", customerId))
                .andExpect(status().isForbidden());

        mvc.perform(post("/products/create")
                .sessionAttr("userId", customerId))
                .andExpect(status().isForbidden());
    }

    /**
     * Administrators can access the product management dashboard.
     */
    @Test
    void administratorCanAccessAdministration() throws Exception {
        Long adminId = testUserWithRole("ADMIN");

        mvc.perform(get("/products")
                .sessionAttr("userId", adminId))
                .andExpect(status().isOk());
    }
}
