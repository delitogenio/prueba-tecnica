package com.prueba.inventory.client;

import com.prueba.inventory.dto.ProductDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductsServiceClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${app.products-service.url}")
    private String productsServiceUrl;
    
    @Value("${app.products-service.api-key}")
    private String productsServiceApiKey;
    
    public ProductDto getProductById(Long productId) {
        log.info("Calling Products service to get product with ID: {}", productId);
        
        String url = productsServiceUrl + "/api/products/" + productId;
        
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", productsServiceApiKey);
        headers.set("Content-Type", "application/json");
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        try {
            ResponseEntity<ProductDto> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    ProductDto.class
            );
            
            log.info("Successfully retrieved product from Products service");
            return response.getBody();
            
        } catch (Exception e) {
            log.error("Error calling Products service: {}", e.getMessage());
            throw new RuntimeException("Failed to retrieve product from Products service: " + e.getMessage(), e);
        }
    }
}
