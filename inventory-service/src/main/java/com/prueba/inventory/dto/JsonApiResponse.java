package com.prueba.inventory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JsonApiResponse<T> {
    
    @JsonProperty("data")
    private T data;
    
    @JsonProperty("links")
    private Links links;
    
    @JsonProperty("meta")
    private Map<String, Object> meta;
    
    @JsonProperty("errors")
    private Object errors;
}
