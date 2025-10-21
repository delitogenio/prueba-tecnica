package com.prueba.products.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prueba.products.dto.ResourceObject;
import com.prueba.products.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createProduct_ShouldReturnCreatedProduct_WhenValidRequest() throws Exception {
        // Given
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("nombre", "Test Product");
        attributes.put("precio", new BigDecimal("99.99"));
        
        ResourceObject mockProduct = new ResourceObject("products", "1", attributes);
        
        when(productService.createProduct(eq("Test Product"), any(BigDecimal.class)))
                .thenReturn(mockProduct);

        String requestBody = """
                {
                    "nombre": "Test Product",
                    "precio": 99.99
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/products")
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.type").value("products"))
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Test Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(99.99))
                .andExpect(jsonPath("$.links.self").value("/api/products/1"));
    }

    @Test
    void createProduct_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        String requestBody = """
                {
                    "nombre": "",
                    "precio": -10.00
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/products")
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createProduct_ShouldReturnUnauthorized_WhenMissingApiKey() throws Exception {
        // Given
        String requestBody = """
                {
                    "nombre": "Test Product",
                    "precio": 99.99
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProduct_ShouldReturnProduct_WhenProductExists() throws Exception {
        // Given
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("nombre", "Test Product");
        attributes.put("precio", new BigDecimal("99.99"));
        
        ResourceObject mockProduct = new ResourceObject("products", "1", attributes);
        
        when(productService.getProductById(1L)).thenReturn(mockProduct);

        // When & Then
        mockMvc.perform(get("/api/products/1")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("products"))
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Test Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(99.99))
                .andExpect(jsonPath("$.links.self").value("/api/products/1"));
    }

    @Test
    void getProduct_ShouldReturnNotFound_WhenProductNotExists() throws Exception {
        // Given
        when(productService.getProductById(999L))
                .thenThrow(new RuntimeException("Product not found with ID: 999"));

        // When & Then
        mockMvc.perform(get("/api/products/999")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].detail").value("Product not found with ID: 999"));
    }

    @Test
    void updateProduct_ShouldReturnUpdatedProduct_WhenValidRequest() throws Exception {
        // Given
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("nombre", "Updated Product");
        attributes.put("precio", new BigDecimal("149.99"));
        
        ResourceObject mockProduct = new ResourceObject("products", "1", attributes);
        
        when(productService.updateProduct(eq(1L), eq("Updated Product"), any(BigDecimal.class)))
                .thenReturn(mockProduct);

        String requestBody = """
                {
                    "nombre": "Updated Product",
                    "precio": 149.99
                }
                """;

        // When & Then
        mockMvc.perform(patch("/api/products/1")
                        .header("X-API-Key", "products-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("products"))
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.attributes.nombre").value("Updated Product"))
                .andExpect(jsonPath("$.data.attributes.precio").value(149.99))
                .andExpect(jsonPath("$.links.self").value("/api/products/1"));
    }

    @Test
    void deleteProduct_ShouldReturnNoContent_WhenProductExists() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/products/1")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getAllProducts_ShouldReturnPaginatedProducts_WhenProductsExist() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/products?page[number]=0&page[size]=10")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.links.self").exists())
                .andExpect(jsonPath("$.meta").exists());
    }

    @Test
    void getAllProducts_ShouldUseDefaultPagination_WhenNoParametersProvided() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/products")
                        .header("X-API-Key", "products-api-key-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.links.self").value("/api/products?page[number]=0&page[size]=10"));
    }
}
