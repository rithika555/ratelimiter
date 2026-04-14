package com.distributed.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;


public class CachePutRequest {

    
    @NotBlank(message = "key must not be blank")
    @Size(max = 512, message = "key must not exceed 512 characters")
    @JsonProperty("key")
    private String key;

    
    @NotNull(message = "value must not be null")
    @JsonProperty("value")
    private Object value;

    
    @Positive(message = "ttlSeconds must be a positive number")
    @JsonProperty("ttlSeconds")
    private Long ttlSeconds;

    
    public CachePutRequest() {}

    public CachePutRequest(String key, Object value, Long ttlSeconds) {
        this.key        = key;
        this.value      = value;
        this.ttlSeconds = ttlSeconds;
    }

    

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public Long getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(Long ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }

    @Override
    public String toString() {
        return "CachePutRequest{key='" + key + "', ttlSeconds=" + ttlSeconds + "}";
    }
}