package com.distributed.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    @JsonProperty("status")
    private int status;

    @JsonProperty("success")
    private boolean success;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("data")
    private T data;

    @JsonProperty("error")
    private String error;

    
    private ApiResponse() {
        this.timestamp = Instant.now();
    }

    
    public static <T> ApiResponse<T> ok(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.status  = 200;
        response.success = true;
        response.data    = data;
        return response;
    }

    
    public static <T> ApiResponse<T> ok(T data, int statusCode) {
        ApiResponse<T> response = new ApiResponse<>();
        response.status  = statusCode;
        response.success = true;
        response.data    = data;
        return response;
    }

    
    public static <T> ApiResponse<T> error(String errorMessage, int statusCode) {
        ApiResponse<T> response = new ApiResponse<>();
        response.status  = statusCode;
        response.success = false;
        response.error   = errorMessage;
        return response;
    }

    

    public int getStatus()      { return status; }
    public boolean isSuccess()  { return success; }
    public Instant getTimestamp(){ return timestamp; }
    public T getData()          { return data; }
    public String getError()    { return error; }

    @Override
    public String toString() {
        return "ApiResponse{status=" + status + ", success=" + success
                + ", timestamp=" + timestamp
                + ", data=" + data + ", error='" + error + "'}";
    }
}