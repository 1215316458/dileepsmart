package com.ecommerce.dileepsmart.exceptions;

public class InvalidOrderStateException extends EcommerceException {
    public InvalidOrderStateException(String message) {
        super("ORDER_001", message);
    }
}
