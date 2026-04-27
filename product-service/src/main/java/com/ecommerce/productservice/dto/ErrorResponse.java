package com.ecommerce.productservice.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class ErrorResponse {

    private String errorCode;
    private String message;
    private Map<String, String> fieldErrors;
    private LocalDateTime timestamp;
    private String path;

    public ErrorResponse(String errorCode, String message, String path) {
        this.errorCode = errorCode;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now();
    }

    public ErrorResponse(String errorCode, String message, Map<String, String> fieldErrors, String path) {
        this(errorCode, message, path);
        this.fieldErrors = fieldErrors;
    }

    public String getErrorCode() { return errorCode; }
    public String getMessage() { return message; }
    public Map<String, String> getFieldErrors() { return fieldErrors; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getPath() { return path; }
}
