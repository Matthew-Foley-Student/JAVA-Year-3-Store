package com.gcu;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Automated regression tests for the public product REST API.
 */
@SpringBootTest(properties = {
    "app.users.in-memory=true",
    "app.products.in-memory=true"
})
@AutoConfigureMockMvc
class ProductRestControllerTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void retrievesProductCatalog() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].sku").isString())
                .andExpect(jsonPath("$[0].price").isNumber());
    }

    @Test
    void retrievesIndividualProduct() throws Exception {
        mvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").isString());
    }

    @Test
    void missingProductReturnsNotFound() throws Exception {
        mvc.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void retrievesSortedCatalog() throws Exception {
        mvc.perform(get("/api/products")
                .param("sort", "price-low"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
