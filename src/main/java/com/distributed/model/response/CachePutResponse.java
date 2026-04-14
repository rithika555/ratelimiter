package com.distributed.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;


public class CachePutResponse {

    @JsonProperty("key")
    private String key;

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("message")
    private String message;

    
    @JsonProperty("currentCacheSize")
    private int currentCacheSize;

    

    private CachePutResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final CachePutResponse instance = new CachePutResponse();

        public Builder key(String key)                      { instance.key = key; return this; }
        public Builder success(boolean success)             { instance.success = success; return this; }
        public Builder message(String message)              { instance.message = message; return this; }
        public Builder currentCacheSize(int size)           { instance.currentCacheSize = size; return this; }

        public CachePutResponse build() { return instance; }
    }

    

    public String getKey()            { return key; }
    public boolean isSuccess()        { return success; }
    public String getMessage()        { return message; }
    public int getCurrentCacheSize()  { return currentCacheSize; }

    @Override
    public String toString() {
        return "CachePutResponse{key='" + key + "', success=" + success
                + ", currentCacheSize=" + currentCacheSize + "}";
    }
}