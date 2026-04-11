package com.ecommerce.dileepsmart.exceptions;

public class DuplicateEmailException extends EcommerceException {
    public DuplicateEmailException(String message) {
        super("USER_001", message);
    }
}
