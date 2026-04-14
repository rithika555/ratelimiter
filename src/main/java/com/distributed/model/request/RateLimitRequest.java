package com.distributed.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class RateLimitRequest {

    
    @NotBlank(message = "userId must not be blank")
    @Size(max = 256, message = "userId must not exceed 256 characters")
    @JsonProperty("userId")
    private String userId;

    

    public RateLimitRequest() {}

    public RateLimitRequest(String userId) {
        this.userId = userId;
    }

    

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "RateLimitRequest{userId='" + userId + "'}";
    }
}