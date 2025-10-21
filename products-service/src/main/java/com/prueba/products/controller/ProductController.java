package com.prueba.products.controller;

import com.prueba.products.dto.JsonApiResponse;
import com.prueba.products.dto.Links;
import com.prueba.products.dto.ResourceObject;
import com.prueba.products.model.Product;
import com.prueba.products.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Products", description = "Products management API")
public class ProductController {
    
    private final ProductService productService;
    
    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new product with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Product created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public ResponseEntity<JsonApiResponse<ResourceObject>> createProduct(
            @Valid @RequestBody ProductCreateRequest request) {
        
        log.info("Creating product: {}", request.getNombre());
        
        ResourceObject product = productService.createProduct(request.getNombre(), request.getPrecio());
        
        Links links = new Links();
        links.setSelf("/api/products/" + product.getId());
        
        JsonApiResponse<ResourceObject> response = new JsonApiResponse<>();
        response.setData(product);
        response.setLinks(links);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieves a specific product by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public ResponseEntity<JsonApiResponse<ResourceObject>> getProduct(
            @Parameter(description = "Product ID") @PathVariable Long id) {
        
        log.info("Retrieving product with ID: {}", id);
        
        ResourceObject product = productService.getProductById(id);
        
        Links links = new Links();
        links.setSelf("/api/products/" + id);
        
        JsonApiResponse<ResourceObject> response = new JsonApiResponse<>();
        response.setData(product);
        response.setLinks(links);
        
        return ResponseEntity.ok(response);
    }
    
    @PatchMapping("/{id}")
    @Operation(summary = "Update product", description = "Updates an existing product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public ResponseEntity<JsonApiResponse<ResourceObject>> updateProduct(
            @Parameter(description = "Product ID") @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {
        
        log.info("Updating product with ID: {}", id);
        
        ResourceObject product = productService.updateProduct(id, request.getNombre(), request.getPrecio());
        
        Links links = new Links();
        links.setSelf("/api/products/" + id);
        
        JsonApiResponse<ResourceObject> response = new JsonApiResponse<>();
        response.setData(product);
        response.setLinks(links);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete product", description = "Deletes a product by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Product not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public ResponseEntity<Void> deleteProduct(
            @Parameter(description = "Product ID") @PathVariable Long id) {
        
        log.info("Deleting product with ID: {}", id);
        
        productService.deleteProduct(id);
        
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping
    @Operation(summary = "List products", description = "Retrieves a paginated list of all products")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Products retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public ResponseEntity<JsonApiResponse<Page<ResourceObject>>> getAllProducts(
            @Parameter(description = "Page number (0-based)") 
            @RequestParam(value = "page[number]", defaultValue = "0") @Min(0) int page,
            @Parameter(description = "Page size") 
            @RequestParam(value = "page[size]", defaultValue = "10") @Min(1) int size) {
        
        log.info("Retrieving products - page: {}, size: {}", page, size);
        
        Page<ResourceObject> products = productService.getAllProducts(page, size);
        
        Links links = new Links();
        links.setSelf("/api/products?page[number]=" + page + "&page[size]=" + size);
        links.setFirst("/api/products?page[number]=0&page[size]=" + size);
        links.setLast("/api/products?page[number]=" + (products.getTotalPages() - 1) + "&page[size]=" + size);
        
        if (products.hasPrevious()) {
            links.setPrev("/api/products?page[number]=" + (page - 1) + "&page[size]=" + size);
        }
        
        if (products.hasNext()) {
            links.setNext("/api/products?page[number]=" + (page + 1) + "&page[size]=" + size);
        }
        
        Map<String, Object> meta = new HashMap<>();
        meta.put("total", products.getTotalElements());
        meta.put("page", page);
        meta.put("size", size);
        meta.put("totalPages", products.getTotalPages());
        
        JsonApiResponse<Page<ResourceObject>> response = new JsonApiResponse<>();
        response.setData(products);
        response.setLinks(links);
        response.setMeta(meta);
        
        return ResponseEntity.ok(response);
    }
    
    // Request DTOs
    public static class ProductCreateRequest {
        @NotBlank(message = "Product name is required")
        private String nombre;
        
        @NotNull(message = "Product price is required")
        @Positive(message = "Product price must be positive")
        private BigDecimal precio;
        
        // Getters and setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public BigDecimal getPrecio() { return precio; }
        public void setPrecio(BigDecimal precio) { this.precio = precio; }
    }
    
    public static class ProductUpdateRequest {
        private String nombre;
        private BigDecimal precio;
        
        // Getters and setters
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public BigDecimal getPrecio() { return precio; }
        public void setPrecio(BigDecimal precio) { this.precio = precio; }
    }
}
