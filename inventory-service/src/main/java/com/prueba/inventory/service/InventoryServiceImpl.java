package com.prueba.inventory.service;

import com.prueba.inventory.client.ProductsServiceClient;
import com.prueba.inventory.dto.ProductDto;
import com.prueba.inventory.dto.ResourceObject;
import com.prueba.inventory.model.Inventory;
import com.prueba.inventory.repository.InventoryRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InventoryServiceImpl implements InventoryService {
    
    private final InventoryRepository inventoryRepository;
    private final ProductsServiceClient productsServiceClient;
    
    @Override
    @Transactional(readOnly = true)
    @CircuitBreaker(name = "productsService", fallbackMethod = "getInventoryByProductIdFallback")
    @Retry(name = "productsService")
    @TimeLimiter(name = "productsService")
    public CompletableFuture<ResourceObject> getInventoryByProductId(Long productId) {
        log.info("Getting inventory for product ID: {}", productId);
        
        // Get inventory information first
        Inventory inventory = inventoryRepository.findByProductoId(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product ID: " + productId));
        
        // Get product information from Products service
        ProductDto productDto = productsServiceClient.getProductById(productId);
        
        // Emit inventory change event
        emitInventoryEvent("INVENTORY_QUERIED", productId, inventory.getCantidad());
        
        // Create combined response
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto_id", inventory.getProductoId());
        attributes.put("cantidad", inventory.getCantidad());
        attributes.put("producto_nombre", productDto.getNombre());
        attributes.put("producto_precio", productDto.getPrecio());
        
        ResourceObject resourceObject = new ResourceObject(
                "inventory",
                inventory.getId().toString(),
                attributes
        );
        
        log.info("Successfully retrieved inventory for product: {}", productDto.getNombre());
        return CompletableFuture.completedFuture(resourceObject);
    }
    
    @Override
    public ResourceObject updateInventoryQuantity(Long productId, Integer newQuantity) {
        log.info("Updating inventory quantity for product ID: {} to {}", productId, newQuantity);
        
        Inventory inventory = inventoryRepository.findByProductoId(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for product ID: " + productId));
        
        Integer oldQuantity = inventory.getCantidad();
        inventory.setCantidad(newQuantity);
        
        Inventory updatedInventory = inventoryRepository.save(inventory);
        
        // Emit inventory change event
        emitInventoryEvent("INVENTORY_UPDATED", productId, newQuantity, oldQuantity);
        
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto_id", updatedInventory.getProductoId());
        attributes.put("cantidad", updatedInventory.getCantidad());
        
        ResourceObject resourceObject = new ResourceObject(
                "inventory",
                updatedInventory.getId().toString(),
                attributes
        );
        
        log.info("Successfully updated inventory quantity for product ID: {}", productId);
        return resourceObject;
    }
    
    // Fallback method for circuit breaker
    public CompletableFuture<ResourceObject> getInventoryByProductIdFallback(Long productId, Exception ex) {
        log.warn("Products service is unavailable, returning inventory without product details for product ID: {}", productId);
        
        Optional<Inventory> inventoryOpt = inventoryRepository.findByProductoId(productId);
        
        if (inventoryOpt.isEmpty()) {
            // If inventory doesn't exist, throw the exception to be handled by the controller
            return CompletableFuture.failedFuture(new RuntimeException("Inventory not found for product ID: " + productId));
        }
        
        Inventory inventory = inventoryOpt.get();
        
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("producto_id", inventory.getProductoId());
        attributes.put("cantidad", inventory.getCantidad());
        attributes.put("producto_nombre", "Product information unavailable");
        attributes.put("producto_precio", null);
        
        ResourceObject resourceObject = new ResourceObject(
                "inventory",
                inventory.getId().toString(),
                attributes
        );
        
        return CompletableFuture.completedFuture(resourceObject);
    }
    
    private void emitInventoryEvent(String eventType, Long productId, Integer newQuantity) {
        emitInventoryEvent(eventType, productId, newQuantity, null);
    }
    
    private void emitInventoryEvent(String eventType, Long productId, Integer newQuantity, Integer oldQuantity) {
        log.info("=== INVENTORY EVENT ===");
        log.info("Event Type: {}", eventType);
        log.info("Product ID: {}", productId);
        log.info("New Quantity: {}", newQuantity);
        if (oldQuantity != null) {
            log.info("Old Quantity: {}", oldQuantity);
        }
        log.info("Timestamp: {}", System.currentTimeMillis());
        log.info("========================");
    }
}
