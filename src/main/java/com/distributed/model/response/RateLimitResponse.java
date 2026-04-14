package com.distributed.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;


public class RateLimitResponse {

    @JsonProperty("userId")
    private String userId;

   
    @JsonProperty("allowed")
    private boolean allowed;

    
    @JsonProperty("limit")
    private int limit;

    
    @JsonProperty("remaining")
    private int remaining;

    
    @JsonProperty("windowResetAt")
    private Instant windowResetAt;

    
    @JsonProperty("message")
    private String message;

    

    private RateLimitResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final RateLimitResponse instance = new RateLimitResponse();

        public Builder userId(String userId)               { instance.userId = userId; return this; }
        public Builder allowed(boolean allowed)            { instance.allowed = allowed; return this; }
        public Builder limit(int limit)                    { instance.limit = limit; return this; }
        public Builder remaining(int remaining)            { instance.remaining = remaining; return this; }
        public Builder windowResetAt(Instant windowResetAt){ instance.windowResetAt = windowResetAt; return this; }
        public Builder message(String message)             { instance.message = message; return this; }

        public RateLimitResponse build() {
            return instance;
        }
    }

    

    public String getUserId()         { return userId; }
    public boolean isAllowed()        { return allowed; }
    public int getLimit()             { return limit; }
    public int getRemaining()         { return remaining; }
    public Instant getWindowResetAt() { return windowResetAt; }
    public String getMessage()        { return message; }

    @Override
    public String toString() {
        return "RateLimitResponse{userId='" + userId
                + "', allowed=" + allowed
                + ", limit=" + limit
                + ", remaining=" + remaining
                + ", windowResetAt=" + windowResetAt
                + ", message='" + message + "'}";
    }
}