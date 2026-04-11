package com.ecommerce.dileepsmart.exceptions;

public class InsufficientStockException extends EcommerceException {
    public InsufficientStockException(String message) {
        super("PRODUCT_002", message);
    }
}
