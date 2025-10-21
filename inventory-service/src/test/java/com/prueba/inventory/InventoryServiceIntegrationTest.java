package com.prueba.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class InventoryServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private WireMockServer wireMockServer;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("app.products-service.url", () -> "http://localhost:8089");
        registry.add("app.products-service.api-key", () -> "test-products-api-key");
    }

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(8089);
        wireMockServer.start();
        WireMock.configureFor("localhost", 8089);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void fullInventoryLifecycle_ShouldWorkCorrectly() throws Exception {
        // Setup WireMock for Products service
        setupProductsServiceMock();

        // 1. Get inventory for a product (this will create inventory if it doesn't exist)
        MvcResult getResult = mockMvc.perform(get("/api/inventory/100")
                        .header("X-API-Key", "inventory-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("inventory"))
                .andExpect(jsonPath("$.data.attributes.producto_id").value(100))
                .andExpect(jsonPath("$.data.attributes.producto_nombre").value("Test Product"))
                .andExpect(jsonPath("$.data.attributes.producto_precio").value(99.99))
                .andReturn();

        // Extract inventory ID from response
        String responseBody = getResult.getResponse().getContentAsString();
        String inventoryId = objectMapper.readTree(responseBody)
                .get("data").get("id").asText();

        // 2. Update inventory quantity
        String updateRequest = """
                {
                    "cantidad": 75
                }
                """;

        mockMvc.perform(patch("/api/inventory/100")
                        .header("X-API-Key", "inventory-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(inventoryId))
                .andExpect(jsonPath("$.data.attributes.producto_id").value(100))
                .andExpect(jsonPath("$.data.attributes.cantidad").value(75));

        // 3. Verify the update
        mockMvc.perform(get("/api/inventory/100")
                        .header("X-API-Key", "inventory-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributes.cantidad").value(75));
    }

    @Test
    void getInventory_ShouldUseFallback_WhenProductsServiceUnavailable() throws Exception {
        // Setup WireMock to return server error
        wireMockServer.stubFor(get(urlEqualTo("/api/products/100"))
                .withHeader("X-API-Key", equalTo("test-products-api-key"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Service unavailable\"}")));

        // When & Then
        mockMvc.perform(get("/api/inventory/100")
                        .header("X-API-Key", "inventory-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("inventory"))
                .andExpect(jsonPath("$.data.attributes.producto_id").value(100))
                .andExpect(jsonPath("$.data.attributes.producto_nombre").value("Product information unavailable"))
                .andExpect(jsonPath("$.data.attributes.producto_precio").isEmpty());
    }

    @Test
    void getInventory_ShouldReturnNotFound_WhenProductNotFoundInProductsService() throws Exception {
        // Setup WireMock to return 404
        wireMockServer.stubFor(get(urlEqualTo("/api/products/999"))
                .withHeader("X-API-Key", equalTo("test-products-api-key"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\": \"Product not found\"}")));

        // When & Then
        mockMvc.perform(get("/api/inventory/999")
                        .header("X-API-Key", "inventory-api-key-123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void apiKeyAuthentication_ShouldWorkCorrectly() throws Exception {
        // Setup WireMock
        setupProductsServiceMock();

        String requestBody = """
                {
                    "cantidad": 50
                }
                """;

        // Test with valid API key
        mockMvc.perform(patch("/api/inventory/100")
                        .header("X-API-Key", "inventory-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk());

        // Test with invalid API key
        mockMvc.perform(patch("/api/inventory/100")
                        .header("X-API-Key", "invalid-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());

        // Test without API key
        mockMvc.perform(patch("/api/inventory/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validationErrors_ShouldReturnProperErrorFormat() throws Exception {
        String invalidRequest = """
                {
                    "cantidad": -10
                }
                """;

        mockMvc.perform(patch("/api/inventory/100")
                        .header("X-API-Key", "inventory-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors[0].status").value("400"))
                .andExpect(jsonPath("$.errors[0].code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors[0].source.pointer").exists());
    }

    private void setupProductsServiceMock() {
        String productResponse = """
                {
                    "data": {
                        "type": "products",
                        "id": "100",
                        "attributes": {
                            "nombre": "Test Product",
                            "precio": 99.99
                        }
                    }
                }
                """;

        wireMockServer.stubFor(get(urlEqualTo("/api/products/100"))
                .withHeader("X-API-Key", equalTo("test-products-api-key"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(productResponse)));
    }
}
