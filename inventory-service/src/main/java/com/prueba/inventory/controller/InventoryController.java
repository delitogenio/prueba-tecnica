package com.prueba.inventory.controller;

import com.prueba.inventory.dto.ErrorResponse;
import com.prueba.inventory.dto.JsonApiResponse;
import com.prueba.inventory.dto.Links;
import com.prueba.inventory.dto.ResourceObject;
import com.prueba.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory", description = "Inventory management API")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    @GetMapping("/{productId}")
    @Operation(summary = "Get inventory by product ID", description = "Retrieves inventory information for a specific product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory found"),
            @ApiResponse(responseCode = "404", description = "Inventory or product not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public CompletableFuture<ResponseEntity<JsonApiResponse<ResourceObject>>> getInventoryByProductId(
            @Parameter(description = "Product ID") @PathVariable Long productId) {
        
        log.info("Retrieving inventory for product ID: {}", productId);
        
        return inventoryService.getInventoryByProductId(productId)
                .thenApply(inventory -> {
                    Links links = new Links();
                    links.setSelf("/api/inventory/" + productId);
                    
                    JsonApiResponse<ResourceObject> response = new JsonApiResponse<>();
                    response.setData(inventory);
                    response.setLinks(links);
                    
                    return ResponseEntity.ok(response);
                })
                .exceptionally(throwable -> {
                    log.error("Error retrieving inventory for product ID: {}", productId, throwable);
                    // Unwrap CompletionException if present
                    Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
                    
                    // Create error response
                    ErrorResponse.ErrorDetail errorDetail = new ErrorResponse.ErrorDetail();
                    errorDetail.setStatus("404");
                    errorDetail.setCode("INVENTORY_NOT_FOUND");
                    errorDetail.setTitle("Inventory Not Found");
                    errorDetail.setDetail(cause.getMessage());
                    
                    JsonApiResponse<ResourceObject> errorResponse = new JsonApiResponse<>();
                    errorResponse.setErrors(List.of(errorDetail));
                    
                    return ResponseEntity.status(404).body(errorResponse);
                });
    }
    
    @PatchMapping("/{productId}")
    @Operation(summary = "Update inventory quantity", description = "Updates the inventory quantity for a specific product")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inventory updated successfully"),
            @ApiResponse(responseCode = "404", description = "Inventory not found"),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid API key")
    })
    public ResponseEntity<JsonApiResponse<ResourceObject>> updateInventoryQuantity(
            @Parameter(description = "Product ID") @PathVariable Long productId,
            @Valid @RequestBody InventoryUpdateRequest request) {
        
        log.info("Updating inventory quantity for product ID: {} to {}", productId, request.getCantidad());
        
        ResourceObject inventory = inventoryService.updateInventoryQuantity(productId, request.getCantidad());
        
        Links links = new Links();
        links.setSelf("/api/inventory/" + productId);
        
        JsonApiResponse<ResourceObject> response = new JsonApiResponse<>();
        response.setData(inventory);
        response.setLinks(links);
        
        return ResponseEntity.ok(response);
    }
    
    // Request DTO
    public static class InventoryUpdateRequest {
        @NotNull(message = "Quantity is required")
        @PositiveOrZero(message = "Quantity must be zero or positive")
        private Integer cantidad;
        
        // Getters and setters
        public Integer getCantidad() { return cantidad; }
        public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
    }
}
