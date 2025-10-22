package com.prueba.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prueba.inventory.dto.ResourceObject;
import com.prueba.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest(InventoryController.class)
@Import(com.prueba.inventory.config.TestSecurityConfig.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getInventoryByProductId_ShouldReturnInventory_WhenInventoryExists() throws Exception {
        // Given
        Long productId = 100L;
        
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto_id", 100L);
        attributes.put("cantidad", 50);
        attributes.put("producto_nombre", "Test Product");
        attributes.put("producto_precio", new BigDecimal("99.99"));
        
        ResourceObject mockInventory = new ResourceObject("inventory", "1", attributes);
        
        when(inventoryService.getInventoryByProductId(productId))
                .thenReturn(CompletableFuture.completedFuture(mockInventory));

        // When & Then
        MvcResult mvcResult = mockMvc.perform(get("/api/inventory/" + productId)
                        .header("X-API-Key", "inventory-api-key-123"))
                .andExpect(request().asyncStarted())
                .andReturn();
        
        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("inventory"))
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.attributes.producto_id").value(100))
                .andExpect(jsonPath("$.data.attributes.cantidad").value(50))
                .andExpect(jsonPath("$.data.attributes.producto_nombre").value("Test Product"))
                .andExpect(jsonPath("$.data.attributes.producto_precio").value(99.99))
                .andExpect(jsonPath("$.links.self").value("/api/inventory/100"));
    }

    @Test
    void getInventoryByProductId_ShouldReturnNotFound_WhenInventoryNotExists() throws Exception {
        // Given
        Long productId = 999L;
        
        when(inventoryService.getInventoryByProductId(productId))
                .thenReturn(CompletableFuture.failedFuture(
                        new RuntimeException("Inventory not found for product ID: 999")));

        // When & Then
        MvcResult mvcResult = mockMvc.perform(get("/api/inventory/" + productId)
                        .header("X-API-Key", "inventory-api-key-123"))
                .andExpect(request().asyncStarted())
                .andReturn();
        
        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].status").value("404"))
                .andExpect(jsonPath("$.errors[0].code").value("INVENTORY_NOT_FOUND"))
                .andExpect(jsonPath("$.errors[0].title").value("Inventory Not Found"))
                .andExpect(jsonPath("$.errors[0].detail").value("Inventory not found for product ID: 999"));
    }

    @Test
    void getInventoryByProductId_ShouldReturnUnauthorized_WhenMissingApiKey() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/inventory/100"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateInventoryQuantity_ShouldReturnUpdatedInventory_WhenValidRequest() throws Exception {
        // Given
        Long productId = 100L;
        
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto_id", 100L);
        attributes.put("cantidad", 75);
        
        ResourceObject mockInventory = new ResourceObject("inventory", "1", attributes);
        
        when(inventoryService.updateInventoryQuantity(eq(productId), eq(75)))
                .thenReturn(mockInventory);

        String requestBody = """
                {
                    "cantidad": 75
                }
                """;

        // When & Then
        mockMvc.perform(patch("/api/inventory/" + productId)
                        .header("X-API-Key", "inventory-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.type").value("inventory"))
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.attributes.producto_id").value(100))
                .andExpect(jsonPath("$.data.attributes.cantidad").value(75))
                .andExpect(jsonPath("$.links.self").value("/api/inventory/100"));
    }

    @Test
    void updateInventoryQuantity_ShouldReturnBadRequest_WhenInvalidRequest() throws Exception {
        // Given
        Long productId = 100L;
        String requestBody = """
                {
                    "cantidad": -10
                }
                """;

        // When & Then
        mockMvc.perform(patch("/api/inventory/" + productId)
                        .header("X-API-Key", "inventory-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateInventoryQuantity_ShouldReturnNotFound_WhenInventoryNotExists() throws Exception {
        // Given
        Long productId = 999L;
        
        when(inventoryService.updateInventoryQuantity(eq(productId), any()))
                .thenThrow(new RuntimeException("Inventory not found for product ID: 999"));

        String requestBody = """
                {
                    "cantidad": 75
                }
                """;

        // When & Then
        mockMvc.perform(patch("/api/inventory/" + productId)
                        .header("X-API-Key", "inventory-api-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].detail").value("Inventory not found for product ID: 999"));
    }

    @Test
    void updateInventoryQuantity_ShouldReturnUnauthorized_WhenMissingApiKey() throws Exception {
        // Given
        String requestBody = """
                {
                    "cantidad": 75
                }
                """;

        // When & Then
        mockMvc.perform(patch("/api/inventory/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }
}
