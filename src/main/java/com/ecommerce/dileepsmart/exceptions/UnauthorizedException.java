package com.ecommerce.dileepsmart.exceptions;

public class UnauthorizedException extends EcommerceException {
    public UnauthorizedException(String message) {
        super("AUTH_001", message);
    }
}
