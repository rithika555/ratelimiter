package com.distributed.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;


public class CacheGetResponse {

    @JsonProperty("key")
    private String key;

    
    @JsonProperty("value")
    private Object value;

    
    @JsonProperty("hit")
    private boolean hit;

    @JsonProperty("message")
    private String message;

    

    private CacheGetResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final CacheGetResponse instance = new CacheGetResponse();

        public Builder key(String key)          { instance.key = key; return this; }
        public Builder value(Object value)      { instance.value = value; return this; }
        public Builder hit(boolean hit)         { instance.hit = hit; return this; }
        public Builder message(String message)  { instance.message = message; return this; }

        public CacheGetResponse build() { return instance; }
    }

    

    public String getKey()      { return key; }
    public Object getValue()    { return value; }
    public boolean isHit()      { return hit; }
    public String getMessage()  { return message; }

    @Override
    public String toString() {
        return "CacheGetResponse{key='" + key + "', hit=" + hit + ", value=" + value + "}";
    }
}