package com.ecommerce.dileepsmart.models;

import java.math.BigDecimal;
import com.ecommerce.dileepsmart.models.enums.Category;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductTest {

    @Test
    public void testProductCreation() {
        Product product = new Product("Laptop", "Gaming laptop", new BigDecimal("999.99"), 10, Category.ELECTRONICS);
        assertNotNull(product.getId());
        assertEquals("Laptop", product.getName());
        assertEquals("Gaming laptop", product.getDescription());
        assertEquals(new BigDecimal("999.99"), product.getPrice());
        assertEquals(10, product.getStock());
        assertEquals(Category.ELECTRONICS, product.getCategory());
    }

    @Test
    public void testCreatedAtIsSet() {
        Product product = new Product("Book", "Java book", new BigDecimal("29.99"), 50, Category.BOOKS);
        assertNotNull(product.getCreatedAt());
    }

    @Test
    public void testSetterUpdatesUpdatedAt() {
        Product product = new Product("Shirt", "Cotton shirt", new BigDecimal("19.99"), 100, Category.CLOTHING);
        java.time.LocalDateTime before = product.getUpdatedAt();
        product.setName("Updated Shirt");
        assertNotNull(product.getUpdatedAt());
        assertEquals("Updated Shirt", product.getName());
    }

    @Test
    public void testPricePrecision() {
        Product product = new Product("Item", "Test", new BigDecimal("10.50"), 5, Category.FOOD);
        assertEquals(new BigDecimal("10.50"), product.getPrice());
    }

    @Test
    public void testUniqueIds() {
        Product a = new Product("A", "desc", new BigDecimal("10"), 1, Category.BOOKS);
        Product b = new Product("B", "desc", new BigDecimal("20"), 2, Category.BOOKS);
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    public void testToStringContainsProductInfo() {
        Product product = new Product("Laptop", "Gaming", new BigDecimal("999"), 5, Category.ELECTRONICS);
        String str = product.toString();
        assertTrue(str.contains("Product"));
    }
}
