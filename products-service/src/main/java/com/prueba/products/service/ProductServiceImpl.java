package com.prueba.products.service;

import com.prueba.products.dto.ResourceObject;
import com.prueba.products.model.Product;
import com.prueba.products.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {
    
    private final ProductRepository productRepository;
    
    @Override
    public ResourceObject createProduct(String nombre, BigDecimal precio) {
        log.info("Creating product with name: {} and price: {}", nombre, precio);
        
        Product product = new Product();
        product.setNombre(nombre);
        product.setPrecio(precio);
        
        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {}", savedProduct.getId());
        
        return mapToResourceObject(savedProduct);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResourceObject getProductById(Long id) {
        log.info("Retrieving product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
        
        log.info("Product found: {}", product.getNombre());
        return mapToResourceObject(product);
    }
    
    @Override
    public ResourceObject updateProduct(Long id, String nombre, BigDecimal precio) {
        log.info("Updating product with ID: {}", id);
        
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
        
        if (nombre != null) {
            product.setNombre(nombre);
        }
        if (precio != null) {
            product.setPrecio(precio);
        }
        
        Product updatedProduct = productRepository.save(product);
        log.info("Product updated successfully: {}", updatedProduct.getNombre());
        
        return mapToResourceObject(updatedProduct);
    }
    
    @Override
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);
        
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with ID: " + id);
        }
        
        productRepository.deleteById(id);
        log.info("Product deleted successfully with ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<ResourceObject> getAllProducts(int page, int size) {
        log.info("Retrieving products - page: {}, size: {}", page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Product> products = productRepository.findAll(pageable);
        
        log.info("Found {} products", products.getTotalElements());
        return products.map(this::mapToResourceObject);
    }
    
    private ResourceObject mapToResourceObject(Product product) {
        Map<String, Object> attributes = new HashMap<>();
        attributes.put("nombre", product.getNombre());
        attributes.put("precio", product.getPrecio());
        
        return new ResourceObject(
                "products",
                product.getId().toString(),
                attributes
        );
    }
}
