package com.prueba.inventory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductDto {
    
    @JsonProperty("data")
    private ProductData data;
    
    @Data
    public static class ProductData {
        
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("id")
        private String id;
        
        @JsonProperty("attributes")
        private ProductAttributes attributes;
    }
    
    @Data
    public static class ProductAttributes {
        
        @JsonProperty("nombre")
        private String nombre;
        
        @JsonProperty("precio")
        private BigDecimal precio;
    }
    
    // Helper methods to extract data
    public Long getId() {
        return data != null && data.getId() != null ? Long.parseLong(data.getId()) : null;
    }
    
    public String getNombre() {
        return data != null && data.getAttributes() != null ? data.getAttributes().getNombre() : null;
    }
    
    public BigDecimal getPrecio() {
        return data != null && data.getAttributes() != null ? data.getAttributes().getPrecio() : null;
    }
}
