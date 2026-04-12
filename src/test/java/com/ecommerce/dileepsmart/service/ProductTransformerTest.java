package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;

import com.ecommerce.dileepsmart.dto.ProductDTO;
import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductTransformerTest {

    private Product product;

    @Before
    public void setUp() {
        product = new Product("Laptop", "Gaming laptop", new BigDecimal("999"), 10, Category.ELECTRONICS);
    }

    @Test
    public void testToSummary() {
        ProductDTO dto = ProductTransformer.toSummary().apply(product);
        assertNotNull(dto.getId());
        assertEquals("Laptop", dto.getName());
        assertEquals(new BigDecimal("999"), dto.getPrice());
        assertNull(dto.getDescription());
        assertEquals(0, dto.getStock());
        assertNull(dto.getCategoryName());
    }

    @Test
    public void testToDetailed() {
        ProductDTO dto = ProductTransformer.toDetailed().apply(product);
        assertNotNull(dto.getId());
        assertEquals("Laptop", dto.getName());
        assertEquals("Gaming laptop", dto.getDescription());
        assertEquals(new BigDecimal("999"), dto.getPrice());
        assertEquals(10, dto.getStock());
        assertEquals("ELECTRONICS", dto.getCategoryName());
    }

    @Test
    public void testToCatalogEntry() {
        ProductDTO dto = ProductTransformer.toCatalogEntry().apply(product);
        assertNull(dto.getId());
        assertEquals("Laptop", dto.getName());
        assertEquals(new BigDecimal("999"), dto.getPrice());
        assertEquals("ELECTRONICS", dto.getCategoryName());
        assertNull(dto.getDescription());
    }
}
