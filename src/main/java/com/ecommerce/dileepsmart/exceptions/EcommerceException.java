package com.ecommerce.dileepsmart.exceptions;

public abstract class EcommerceException extends RuntimeException {
    private final String errorCode;

    public EcommerceException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
