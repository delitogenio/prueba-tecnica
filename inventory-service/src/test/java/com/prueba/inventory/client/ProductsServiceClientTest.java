package com.prueba.inventory.client;

import com.prueba.inventory.dto.ProductDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductsServiceClientTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ProductsServiceClient productsServiceClient;

    private ProductDto testProductDto;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(productsServiceClient, "productsServiceUrl", "http://localhost:8081");
        ReflectionTestUtils.setField(productsServiceClient, "productsServiceApiKey", "test-api-key");
        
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
    void getProductById_ShouldReturnProduct_WhenProductExists() {
        // Given
        Long productId = 100L;
        ResponseEntity<ProductDto> responseEntity = new ResponseEntity<>(testProductDto, HttpStatus.OK);
        
        when(restTemplate.exchange(
                eq("http://localhost:8081/api/products/100"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(ProductDto.class)
        )).thenReturn(responseEntity);

        // When
        ProductDto result = productsServiceClient.getProductById(productId);

        // Then
        assertNotNull(result);
        assertEquals(Long.valueOf(100L), result.getId());
        assertEquals("Test Product", result.getNombre());
        assertEquals(new BigDecimal("99.99"), result.getPrecio());
        
        verify(restTemplate).exchange(
                eq("http://localhost:8081/api/products/100"),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(ProductDto.class)
        );
    }

    @Test
    void getProductById_ShouldThrowException_WhenProductNotFound() {
        // Given
        Long productId = 999L;
        
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(ProductDto.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND, "Product not found"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productsServiceClient.getProductById(productId));
        
        assertTrue(exception.getMessage().contains("Failed to retrieve product from Products service"));
        assertTrue(exception.getCause() instanceof HttpClientErrorException);
    }

    @Test
    void getProductById_ShouldThrowException_WhenServiceUnavailable() {
        // Given
        Long productId = 100L;
        
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(ProductDto.class)
        )).thenThrow(new HttpServerErrorException(HttpStatus.INTERNAL_SERVER_ERROR, "Service unavailable"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productsServiceClient.getProductById(productId));
        
        assertTrue(exception.getMessage().contains("Failed to retrieve product from Products service"));
        assertTrue(exception.getCause() instanceof HttpServerErrorException);
    }

    @Test
    void getProductById_ShouldThrowException_WhenConnectionTimeout() {
        // Given
        Long productId = 100L;
        
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(ProductDto.class)
        )).thenThrow(new ResourceAccessException("Connection timeout"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productsServiceClient.getProductById(productId));
        
        assertTrue(exception.getMessage().contains("Failed to retrieve product from Products service"));
        assertTrue(exception.getCause() instanceof ResourceAccessException);
    }

    @Test
    void getProductById_ShouldIncludeApiKeyInHeaders() {
        // Given
        Long productId = 100L;
        ResponseEntity<ProductDto> responseEntity = new ResponseEntity<>(testProductDto, HttpStatus.OK);
        
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(ProductDto.class)
        )).thenReturn(responseEntity);

        // When
        productsServiceClient.getProductById(productId);

        // Then
        verify(restTemplate).exchange(
                anyString(),
                eq(HttpMethod.GET),
                argThat(entity -> {
                    HttpEntity<?> httpEntity = (HttpEntity<?>) entity;
                    return httpEntity.getHeaders().containsKey("X-API-Key") &&
                           httpEntity.getHeaders().getFirst("X-API-Key").equals("test-api-key") &&
                           httpEntity.getHeaders().getFirst("Content-Type").equals("application/json");
                }),
                eq(ProductDto.class)
        );
    }
}
