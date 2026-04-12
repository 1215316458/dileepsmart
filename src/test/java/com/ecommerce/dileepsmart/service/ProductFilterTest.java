package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductFilterTest {

    private List<Product> products;

    @Before
    public void setUp() {
        products = Arrays.asList(
            new Product("Laptop", "Gaming", new BigDecimal("999"), 10, Category.ELECTRONICS),
            new Product("Phone", "Smart", new BigDecimal("599"), 0, Category.ELECTRONICS),
            new Product("Book", "Java", new BigDecimal("49"), 100, Category.BOOKS),
            new Product("Shirt", "Cotton", new BigDecimal("25"), 50, Category.CLOTHING)
        );
    }

    @Test
    public void testByCategory() {
        List<Product> result = products.stream()
                .filter(ProductFilter.byCategory(Category.ELECTRONICS))
                .collect(Collectors.toList());
        assertEquals(2, result.size());
    }

    @Test
    public void testByPriceRange() {
        List<Product> result = products.stream()
                .filter(ProductFilter.byPriceRange(new BigDecimal("20"), new BigDecimal("100")))
                .collect(Collectors.toList());
        assertEquals(2, result.size());
    }

    @Test
    public void testByInStock() {
        List<Product> result = products.stream()
                .filter(ProductFilter.byInStock())
                .collect(Collectors.toList());
        assertEquals(3, result.size());
    }

    @Test
    public void testByNameContains() {
        List<Product> result = products.stream()
                .filter(ProductFilter.byNameContains("lap"))
                .collect(Collectors.toList());
        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
    }

    @Test
    public void testComposedFilters() {
        Predicate<Product> filter = ProductFilter.byCategory(Category.ELECTRONICS)
                .and(ProductFilter.byInStock());
        List<Product> result = products.stream()
                .filter(filter)
                .collect(Collectors.toList());
        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
    }
}
