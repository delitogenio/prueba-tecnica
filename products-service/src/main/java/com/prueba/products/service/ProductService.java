package com.prueba.products.service;

import com.prueba.products.dto.ResourceObject;
import com.prueba.products.model.Product;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;

public interface ProductService {
    
    ResourceObject createProduct(String nombre, BigDecimal precio);
    
    ResourceObject getProductById(Long id);
    
    ResourceObject updateProduct(Long id, String nombre, BigDecimal precio);
    
    void deleteProduct(Long id);
    
    Page<ResourceObject> getAllProducts(int page, int size);
}
