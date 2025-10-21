package com.prueba.products;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class ProductsServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullProductLifecycle_ShouldWorkCorrectly() throws Exception {
        // 1. Create a product
        String createRequest = """
                {
                    "nombre": "Integration Test Product",
                    "precio": 199.99
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/products")
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.type").value("products"))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Integration Test Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(199.99))
                .andReturn();

        // Extract product ID from response
        String responseBody = createResult.getResponse().getContentAsString();
        String productId = objectMapper.readTree(responseBody)
                .get("data").get("id").asText();

        // 2. Get the created product
        mockMvc.perform(get("/api/products/" + productId)
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(productId))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Integration Test Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(199.99));

        // 3. Update the product
        String updateRequest = """
                {
                    "nombre": "Updated Integration Test Product",
                    "precio": 299.99
                }
                """;

        mockMvc.perform(patch("/api/products/" + productId)
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(productId))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Updated Integration Test Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(299.99));

        // 4. Verify the update
        mockMvc.perform(get("/api/products/" + productId)
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.nombre").value("Updated Integration Test Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(299.99));

        // 5. Delete the product
        mockMvc.perform(delete("/api/products/" + productId)
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isNoContent());

        // 6. Verify the product is deleted
        mockMvc.perform(get("/api/products/" + productId)
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void pagination_ShouldWorkCorrectly() throws Exception {
        // Create multiple products
        for (int i = 1; i <= 5; i++) {
            String createRequest = String.format("""
                    {
                        "nombre": "Product %d",
                        "precio": %d.99
                    }
                    """, i, i * 100);

            mockMvc.perform(post("/api/products")
                            .header("X-API-Key", "products-api-key-123")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(createRequest))
                    .andExpect(status().isCreated());
        }

        // Test pagination
        mockMvc.perform(get("/api/products?page[number]=0&page[size]=3")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.meta.total").value(5))
                .andExpect(jsonPath("$.meta.page").value(0))
                .andExpect(jsonPath("$.meta.size").value(3))
                .andExpect(jsonPath("$.meta.totalPages").value(2))
                .andExpect(jsonPath("$.links.first").exists())
                .andExpect(jsonPath("$.links.last").exists())
                .andExpect(jsonPath("$.links.next").exists())
                .andExpect(jsonPath("$.links.prev").doesNotExist());

        // Test second page
        mockMvc.perform(get("/api/products?page[number]=1&page[size]=3")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.page").value(1))
                .andExpect(jsonPath("$.links.prev").exists())
                .andExpect(jsonPath("$.links.next").doesNotExist());
    }

    @Test
    void apiKeyAuthentication_ShouldWorkCorrectly() throws Exception {
        String requestBody = """
                {
                    "nombre": "Auth Test Product",
                    "precio": 99.99
                }
                """;

        // Test with valid API key
        mockMvc.perform(post("/api/products")
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Test with invalid API key
        mockMvc.perform(post("/api/products")
                        .header("X-API-Key", "invalid-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());

        // Test without API key
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationErrors_ShouldReturnProperErrorFormat() throws Exception {
        String invalidRequest = """
                {
                    "nombre": "",
                    "precio": -10.00
                }
                """;

        mockMvc.perform(post("/api/products")
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].status").value("400"))
                .andExpect(jsonPath("$.errors[0].code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].source.pointer").exists());
    }
}
