package com.prueba.inventory.service;

import com.prueba.inventory.dto.ResourceObject;

public interface InventoryService {
    
    ResourceObject getInventoryByProductId(Long productId);
    
    ResourceObject updateInventoryQuantity(Long productId, Integer newQuantity);
}
