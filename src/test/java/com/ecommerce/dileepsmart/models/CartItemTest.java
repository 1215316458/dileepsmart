package com.ecommerce.dileepsmart.models;

import java.math.BigDecimal;
import com.ecommerce.dileepsmart.models.enums.Category;
import org.junit.Test;
import static org.junit.Assert.*;

public class CartItemTest {

    @Test
    public void testCartItemCreation() {
        Product product = new Product("Laptop", "Gaming", new BigDecimal("500"), 10, Category.ELECTRONICS);
        CartItem item = new CartItem(product, 2);
        assertEquals(product, item.getProduct());
        assertEquals(2, item.getQuantity());
    }

    @Test
    public void testGetSubtotal() {
        Product product = new Product("Book", "Java", new BigDecimal("25.50"), 100, Category.BOOKS);
        CartItem item = new CartItem(product, 3);
        assertEquals(new BigDecimal("76.50"), item.getSubtotal());
    }

    @Test
    public void testSubtotalWithQuantityOne() {
        Product product = new Product("Shirt", "Cotton", new BigDecimal("19.99"), 50, Category.CLOTHING);
        CartItem item = new CartItem(product, 1);
        assertEquals(new BigDecimal("19.99"), item.getSubtotal());
    }

    @Test
    public void testUpdateQuantity() {
        Product product = new Product("Food", "Snack", new BigDecimal("5.00"), 200, Category.FOOD);
        CartItem item = new CartItem(product, 2);
        item.setQuantity(5);
        assertEquals(5, item.getQuantity());
        assertEquals(new BigDecimal("25.00"), item.getSubtotal());
    }
}
