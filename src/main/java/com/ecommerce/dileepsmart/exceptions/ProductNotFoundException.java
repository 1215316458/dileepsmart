package com.ecommerce.dileepsmart.exceptions;

public class ProductNotFoundException extends EcommerceException {
    public ProductNotFoundException(String message) {
        super("PRODUCT_001", message);
    }
}
