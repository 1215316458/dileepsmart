package com.ecommerce.dileepsmart.exceptions;

public class PaymentFailedException extends EcommerceException {
    public PaymentFailedException(String message) {
        super("PAYMENT_001", message);
    }
}
