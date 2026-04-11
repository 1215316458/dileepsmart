package com.ecommerce.dileepsmart.cart;

import java.math.BigDecimal;
import java.util.Optional;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductCacheTest {

    private ProductCache cache;

    @Before
    public void setUp() {
        cache = new ProductCache();
    }

    @Test
    public void testPutAndGet() {
        Product product = new Product("Laptop", "Gaming", new BigDecimal("1000"), 10, Category.ELECTRONICS);
        cache.put(product.getId(), product);
        Optional<Product> found = cache.get(product.getId());
        assertTrue(found.isPresent());
        assertEquals("Laptop", found.get().getName());
    }

    @Test
    public void testGetMissReturnsEmpty() {
        Optional<Product> found = cache.get(999L);
        assertFalse(found.isPresent());
    }

    @Test
    public void testSize() {
        Product p1 = new Product("A", "desc", new BigDecimal("10"), 5, Category.BOOKS);
        Product p2 = new Product("B", "desc", new BigDecimal("20"), 3, Category.CLOTHING);
        cache.put(p1.getId(), p1);
        cache.put(p2.getId(), p2);
        assertEquals(2, cache.size());
    }

    @Test
    public void testClear() {
        Product product = new Product("Item", "desc", new BigDecimal("50"), 10, Category.FOOD);
        cache.put(product.getId(), product);
        cache.clear();
        assertEquals(0, cache.size());
    }
}
