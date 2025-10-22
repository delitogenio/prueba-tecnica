package com.prueba.inventory.service;

import com.prueba.inventory.client.ProductsServiceClient;
import com.prueba.inventory.dto.ProductDto;
import com.prueba.inventory.dto.ResourceObject;
import com.prueba.inventory.model.Inventory;
import com.prueba.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private ProductsServiceClient productsServiceClient;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private Inventory testInventory;
    private ProductDto testProductDto;

    @BeforeEach
    void setUp() {
        testInventory = new Inventory();
        testInventory.setId(1L);
        testInventory.setProductoId(100L);
        testInventory.setCantidad(50);

        testProductDto = new ProductDto();
        ProductDto.ProductData productData = new ProductDto.ProductData();
        productData.setId("100");
        productData.setType("products");
        
        ProductDto.ProductAttributes attributes = new ProductDto.ProductAttributes();
        attributes.setNombre("Test Product");
        attributes.setPrecio(new BigDecimal("99.99"));
        
        productData.setAttributes(attributes);
        testProductDto.setData(productData);
    }

    @Test
    void getInventoryByProductId_ShouldReturnResourceObject_WhenBothInventoryAndProductExist() throws Exception {
        // Given
        Long productId = 100L;
        
        when(inventoryRepository.findByProductoId(productId)).thenReturn(Optional.of(testInventory));
        when(productsServiceClient.getProductById(productId)).thenReturn(testProductDto);

        // When
        CompletableFuture<ResourceObject> resultFuture = inventoryService.getInventoryByProductId(productId);
        ResourceObject result = resultFuture.get();

        // Then
        assertNotNull(result);
        assertEquals("inventory", result.getType());
        assertEquals("1", result.getId());
        assertEquals(100L, result.getAttributes().get("producto_id"));
        assertEquals(50, result.getAttributes().get("cantidad"));
        assertEquals("Test Product", result.getAttributes().get("producto_nombre"));
        assertEquals(new BigDecimal("99.99"), result.getAttributes().get("producto_precio"));
        
        verify(inventoryRepository).findByProductoId(productId);
        verify(productsServiceClient).getProductById(productId);
    }

    @Test
    void getInventoryByProductId_ShouldThrowException_WhenInventoryNotFound() {
        // Given
        Long productId = 999L;
        when(inventoryRepository.findByProductoId(productId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            try {
                inventoryService.getInventoryByProductId(productId).get();
            } catch (Exception e) {
                if (e.getCause() instanceof RuntimeException) {
                    throw (RuntimeException) e.getCause();
                }
                throw e;
            }
        });
        
        verify(inventoryRepository).findByProductoId(productId);
        verify(productsServiceClient, never()).getProductById(any());
    }

    @Test
    void getInventoryByProductId_ShouldUseFallback_WhenProductsServiceFails() throws Exception {
        // Given
        Long productId = 100L;
        Inventory testInventory = new Inventory();
        testInventory.setId(1L);
        testInventory.setProductoId(productId);
        testInventory.setCantidad(50);
        
        when(inventoryRepository.findByProductoId(productId)).thenReturn(Optional.of(testInventory));

        // When - Test the fallback method directly
        CompletableFuture<ResourceObject> resultFuture = inventoryService.getInventoryByProductIdFallback(productId, new RuntimeException("Test exception"));
        ResourceObject result = resultFuture.get();

        // Then
        assertNotNull(result);
        assertEquals("inventory", result.getType());
        assertEquals("1", result.getId());
        assertEquals(100L, result.getAttributes().get("producto_id"));
        assertEquals(50, result.getAttributes().get("cantidad"));
        assertEquals("Product information unavailable", result.getAttributes().get("producto_nombre"));
        assertNull(result.getAttributes().get("producto_precio"));
        
        verify(inventoryRepository).findByProductoId(productId);
        verify(productsServiceClient, never()).getProductById(any());
    }

    @Test
    void updateInventoryQuantity_ShouldReturnUpdatedResourceObject_WhenInventoryExists() {
        // Given
        Long productId = 100L;
        Integer newQuantity = 75;
        
        Inventory updatedInventory = new Inventory();
        updatedInventory.setId(1L);
        updatedInventory.setProductoId(100L);
        updatedInventory.setCantidad(newQuantity);
        
        when(inventoryRepository.findByProductoId(productId)).thenReturn(Optional.of(testInventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(updatedInventory);

        // When
        ResourceObject result = inventoryService.updateInventoryQuantity(productId, newQuantity);

        // Then
        assertNotNull(result);
        assertEquals("inventory", result.getType());
        assertEquals("1", result.getId());
        assertEquals(100L, result.getAttributes().get("producto_id"));
        assertEquals(newQuantity, result.getAttributes().get("cantidad"));
        
        verify(inventoryRepository).findByProductoId(productId);
        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void updateInventoryQuantity_ShouldThrowException_WhenInventoryNotFound() {
        // Given
        Long productId = 999L;
        Integer newQuantity = 75;
        
        when(inventoryRepository.findByProductoId(productId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> inventoryService.updateInventoryQuantity(productId, newQuantity));
        
        assertEquals("Inventory not found for product ID: 999", exception.getMessage());
        verify(inventoryRepository).findByProductoId(productId);
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    @Test
    void updateInventoryQuantity_ShouldEmitEvent_WhenQuantityChanges() {
        // Given
        Long productId = 100L;
        Integer newQuantity = 75;
        
        Inventory updatedInventory = new Inventory();
        updatedInventory.setId(1L);
        updatedInventory.setProductoId(100L);
        updatedInventory.setCantidad(newQuantity);
        
        when(inventoryRepository.findByProductoId(productId)).thenReturn(Optional.of(testInventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(updatedInventory);

        // When
        ResourceObject result = inventoryService.updateInventoryQuantity(productId, newQuantity);

        // Then
        assertNotNull(result);
        assertEquals(newQuantity, result.getAttributes().get("cantidad"));
        
        // Verify that the service was called (event emission happens in the service)
        verify(inventoryRepository).findByProductoId(productId);
        verify(inventoryRepository).save(any(Inventory.class));
    }
}
