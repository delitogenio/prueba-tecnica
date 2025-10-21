package com.prueba.inventory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    
    @JsonProperty("errors")
    private List<ErrorDetail> errors;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDetail {
        
        @JsonProperty("status")
        private String status;
        
        @JsonProperty("code")
        private String code;
        
        @JsonProperty("title")
        private String title;
        
        @JsonProperty("detail")
        private String detail;
        
        @JsonProperty("source")
        private Source source;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Source {
        
        @JsonProperty("pointer")
        private String pointer;
    }
}
