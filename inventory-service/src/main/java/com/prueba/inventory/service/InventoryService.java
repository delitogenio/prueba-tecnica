package com.prueba.inventory.service;

import com.prueba.inventory.dto.ResourceObject;

import java.util.concurrent.CompletableFuture;

public interface InventoryService {
    
    CompletableFuture<ResourceObject> getInventoryByProductId(Long productId);
    
    ResourceObject updateInventoryQuantity(Long productId, Integer newQuantity);
}
