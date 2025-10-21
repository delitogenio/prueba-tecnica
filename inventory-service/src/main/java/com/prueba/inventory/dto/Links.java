package com.prueba.inventory.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Links {
    
    @JsonProperty("self")
    private String self;
    
    @JsonProperty("first")
    private String first;
    
    @JsonProperty("last")
    private String last;
    
    @JsonProperty("prev")
    private String prev;
    
    @JsonProperty("next")
    private String next;
}
