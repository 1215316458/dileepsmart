package com.ecommerce.dileepsmart.exceptions;

import org.junit.Test;
import static org.junit.Assert.*;

public class EcommerceExceptionTest {

    @Test
    public void testProductNotFoundException() {
        ProductNotFoundException ex = new ProductNotFoundException("Product not found");
        assertEquals("PRODUCT_001", ex.getErrorCode());
        assertEquals("Product not found", ex.getMessage());
        assertTrue(ex instanceof EcommerceException);
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    public void testInsufficientStockException() {
        InsufficientStockException ex = new InsufficientStockException("Not enough stock");
        assertEquals("PRODUCT_002", ex.getErrorCode());
        assertEquals("Not enough stock", ex.getMessage());
    }

    @Test
    public void testInvalidOrderStateException() {
        InvalidOrderStateException ex = new InvalidOrderStateException("Invalid transition");
        assertEquals("ORDER_001", ex.getErrorCode());
        assertEquals("Invalid transition", ex.getMessage());
    }

    @Test
    public void testDuplicateEmailException() {
        DuplicateEmailException ex = new DuplicateEmailException("Email exists");
        assertEquals("USER_001", ex.getErrorCode());
        assertEquals("Email exists", ex.getMessage());
    }

    @Test
    public void testPaymentFailedException() {
        PaymentFailedException ex = new PaymentFailedException("Payment failed");
        assertEquals("PAYMENT_001", ex.getErrorCode());
        assertEquals("Payment failed", ex.getMessage());
    }

    @Test
    public void testUnauthorizedException() {
        UnauthorizedException ex = new UnauthorizedException("Not authorized");
        assertEquals("AUTH_001", ex.getErrorCode());
        assertEquals("Not authorized", ex.getMessage());
    }

    @Test(expected = ProductNotFoundException.class)
    public void testExceptionCanBeThrown() {
        throw new ProductNotFoundException("test");
    }

    @Test
    public void testExceptionIsCaughtAsEcommerceException() {
        try {
            throw new DuplicateEmailException("duplicate");
        } catch (EcommerceException ex) {
            assertEquals("USER_001", ex.getErrorCode());
        }
    }
}
