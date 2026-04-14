package com.distributed.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    @JsonProperty("status")
    private int status;

    @JsonProperty("error")
    private String error;

    @JsonProperty("message")
    private String message;

    @JsonProperty("path")
    private String path;

    @JsonProperty("timestamp")
    private Instant timestamp;

    
    @JsonProperty("validationErrors")
    private List<FieldError> validationErrors;

    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FieldError {

        @JsonProperty("field")
        private String field;

        @JsonProperty("rejectedValue")
        private Object rejectedValue;

        @JsonProperty("message")
        private String message;

        public FieldError(String field, Object rejectedValue, String message) {
            this.field         = field;
            this.rejectedValue = rejectedValue;
            this.message       = message;
        }

        public String getField()         { return field; }
        public Object getRejectedValue() { return rejectedValue; }
        public String getMessage()       { return message; }
    }

    

    private ErrorResponse() {
        this.timestamp = Instant.now();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private final ErrorResponse instance = new ErrorResponse();

        public Builder status(int status)                          { instance.status = status; return this; }
        public Builder error(String error)                         { instance.error = error; return this; }
        public Builder message(String message)                     { instance.message = message; return this; }
        public Builder path(String path)                           { instance.path = path; return this; }
        public Builder validationErrors(List<FieldError> errors)   { instance.validationErrors = errors; return this; }

        public ErrorResponse build() { return instance; }
    }

    

    public int getStatus()                      { return status; }
    public String getError()                    { return error; }
    public String getMessage()                  { return message; }
    public String getPath()                     { return path; }
    public Instant getTimestamp()               { return timestamp; }
    public List<FieldError> getValidationErrors(){ return validationErrors; }
}