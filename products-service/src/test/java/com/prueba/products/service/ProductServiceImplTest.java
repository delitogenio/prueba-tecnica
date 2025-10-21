package com.prueba.products.service;

import com.prueba.products.dto.ResourceObject;
import com.prueba.products.model.Product;
import com.prueba.products.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;
    private BigDecimal testPrice;

    @BeforeEach
    void setUp() {
        testPrice = new BigDecimal("99.99");
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setNombre("Test Product");
        testProduct.setPrecio(testPrice);
    }

    @Test
    void createProduct_ShouldReturnResourceObject_WhenValidInput() {
        // Given
        String nombre = "Test Product";
        BigDecimal precio = new BigDecimal("99.99");
        
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        ResourceObject result = productService.createProduct(nombre, precio);

        // Then
        assertNotNull(result);
        assertEquals("products", result.getType());
        assertEquals("1", result.getId());
        assertEquals("Test Product", result.getAttributes().get("nombre"));
        assertEquals(testPrice, result.getAttributes().get("precio"));
        
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void getProductById_ShouldReturnResourceObject_WhenProductExists() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));

        // When
        ResourceObject result = productService.getProductById(productId);

        // Then
        assertNotNull(result);
        assertEquals("products", result.getType());
        assertEquals("1", result.getId());
        assertEquals("Test Product", result.getAttributes().get("nombre"));
        assertEquals(testPrice, result.getAttributes().get("precio"));
        
        verify(productRepository).findById(productId);
    }

    @Test
    void getProductById_ShouldThrowException_WhenProductNotFound() {
        // Given
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.getProductById(productId));
        
        assertEquals("Product not found with ID: 999", exception.getMessage());
        verify(productRepository).findById(productId);
    }

    @Test
    void updateProduct_ShouldReturnUpdatedResourceObject_WhenProductExists() {
        // Given
        Long productId = 1L;
        String newNombre = "Updated Product";
        BigDecimal newPrecio = new BigDecimal("149.99");
        
        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre(newNombre);
        updatedProduct.setPrecio(newPrecio);
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        ResourceObject result = productService.updateProduct(productId, newNombre, newPrecio);

        // Then
        assertNotNull(result);
        assertEquals("products", result.getType());
        assertEquals("1", result.getId());
        assertEquals(newNombre, result.getAttributes().get("nombre"));
        assertEquals(newPrecio, result.getAttributes().get("precio"));
        
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateProduct_ShouldThrowException_WhenProductNotFound() {
        // Given
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.updateProduct(productId, "New Name", new BigDecimal("100.00")));
        
        assertEquals("Product not found with ID: 999", exception.getMessage());
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProduct_ShouldUpdateOnlyProvidedFields_WhenPartialUpdate() {
        // Given
        Long productId = 1L;
        String newNombre = "Updated Product";
        
        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre(newNombre);
        updatedProduct.setPrecio(testPrice); // Price should remain unchanged
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        // When
        ResourceObject result = productService.updateProduct(productId, newNombre, null);

        // Then
        assertNotNull(result);
        assertEquals(newNombre, result.getAttributes().get("nombre"));
        assertEquals(testPrice, result.getAttributes().get("precio"));
        
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void deleteProduct_ShouldDeleteProduct_WhenProductExists() {
        // Given
        Long productId = 1L;
        when(productRepository.existsById(productId)).thenReturn(true);

        // When
        productService.deleteProduct(productId);

        // Then
        verify(productRepository).existsById(productId);
        verify(productRepository).deleteById(productId);
    }

    @Test
    void deleteProduct_ShouldThrowException_WhenProductNotFound() {
        // Given
        Long productId = 999L;
        when(productRepository.existsById(productId)).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.deleteProduct(productId));
        
        assertEquals("Product not found with ID: 999", exception.getMessage());
        verify(productRepository).existsById(productId);
        verify(productRepository, never()).deleteById(productId);
    }

    @Test
    void getAllProducts_ShouldReturnPaginatedResourceObjects_WhenProductsExist() {
        // Given
        int page = 0;
        int size = 10;
        
        Product product2 = new Product();
        product2.setId(2L);
        product2.setNombre("Product 2");
        product2.setPrecio(new BigDecimal("199.99"));
        
        List<Product> products = Arrays.asList(testProduct, product2);
        Page<Product> productPage = new PageImpl<>(products, PageRequest.of(page, size), 2);
        
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        // When
        Page<ResourceObject> result = productService.getAllProducts(page, size);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getTotalPages());
        assertEquals(2, result.getContent().size());
        
        ResourceObject firstProduct = result.getContent().get(0);
        assertEquals("products", firstProduct.getType());
        assertEquals("1", firstProduct.getId());
        assertEquals("Test Product", firstProduct.getAttributes().get("nombre"));
        
        verify(productRepository).findAll(any(Pageable.class));
    }

    @Test
    void getAllProducts_ShouldReturnEmptyPage_WhenNoProductsExist() {
        // Given
        int page = 0;
        int size = 10;
        Page<Product> emptyPage = new PageImpl<>(Arrays.asList(), PageRequest.of(page, size), 0);
        
        when(productRepository.findAll(any(Pageable.class))).thenReturn(emptyPage);

        // When
        Page<ResourceObject> result = productService.getAllProducts(page, size);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());
        
        verify(productRepository).findAll(any(Pageable.class));
    }
}
