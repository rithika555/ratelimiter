package com.distributed.exception;


public class RateLimiterException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    
    public RateLimiterException(String message) {
        super(message);
    }

    
    public RateLimiterException(String message, Throwable cause) {
        super(message, cause);
    }
}