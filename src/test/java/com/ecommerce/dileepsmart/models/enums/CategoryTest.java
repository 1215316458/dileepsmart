package com.ecommerce.dileepsmart.models.enums;

import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;

public class CategoryTest {

    @Test
    public void testAllCategoriesExist() {
        assertEquals(4, Category.values().length);
    }

    @Test
    public void testDisplayName() {
        assertEquals("electronics category", Category.ELECTRONICS.getDisplayName());
        assertEquals("fashion category", Category.CLOTHING.getDisplayName());
    }

    @Test
    public void testTaxRate() {
        assertEquals(10.2, Category.ELECTRONICS.getTaxRate(), 0.01);
        assertEquals(5.4, Category.BOOKS.getTaxRate(), 0.01);
    }

    @Test
    public void testFromStringValid() {
        Optional<Category> result = Category.fromString("ELECTRONICS");
        assertTrue(result.isPresent());
        assertEquals(Category.ELECTRONICS, result.get());
    }

    @Test
    public void testFromStringCaseInsensitive() {
        Optional<Category> result = Category.fromString("electronics");
        assertTrue(result.isPresent());
        assertEquals(Category.ELECTRONICS, result.get());
    }

    @Test
    public void testFromStringInvalid() {
        Optional<Category> result = Category.fromString("INVALID");
        assertFalse(result.isPresent());
    }

    @Test
    public void testFromStringEmpty() {
        Optional<Category> result = Category.fromString("");
        assertFalse(result.isPresent());
    }
}
