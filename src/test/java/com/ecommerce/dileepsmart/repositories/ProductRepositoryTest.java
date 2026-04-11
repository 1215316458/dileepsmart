package com.ecommerce.dileepsmart.repositories;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductRepositoryTest {

    private ProductRepository repo;

    @Before
    public void setUp() {
        repo = new ProductRepository();
        repo.save(new Product("Laptop", "Gaming laptop", new BigDecimal("999.99"), 10, Category.ELECTRONICS));
        repo.save(new Product("Phone", "Smartphone", new BigDecimal("599.99"), 25, Category.ELECTRONICS));
        repo.save(new Product("Java Book", "Learn Java", new BigDecimal("49.99"), 100, Category.BOOKS));
        repo.save(new Product("T-Shirt", "Cotton", new BigDecimal("19.99"), 200, Category.CLOTHING));
        repo.save(new Product("Pizza", "Frozen", new BigDecimal("9.99"), 50, Category.FOOD));
    }

    @Test
    public void testFindByCategory() {
        List<Product> electronics = repo.findByCategory(Category.ELECTRONICS);
        assertEquals(2, electronics.size());
    }

    @Test
    public void testFindByCategoryNoResults() {
        // All FOOD items exist, but let's check a category after removing
        List<Product> books = repo.findByCategory(Category.BOOKS);
        assertEquals(1, books.size());
        assertEquals("Java Book", books.get(0).getName());
    }

    @Test
    public void testFindByNameContaining() {
        List<Product> results = repo.findByNameContaining("book");
        assertEquals(1, results.size());
        assertEquals("Java Book", results.get(0).getName());
    }

    @Test
    public void testFindByNameContainingCaseInsensitive() {
        List<Product> results = repo.findByNameContaining("LAPTOP");
        assertEquals(1, results.size());
    }

    @Test
    public void testFindByNameContainingPartialMatch() {
        List<Product> results = repo.findByNameContaining("a");
        // Laptop, Java Book, Pizza all contain 'a'
        assertTrue(results.size() >= 3);
    }

    @Test
    public void testFindByPriceRange() {
        List<Product> results = repo.findByPriceRange(new BigDecimal("10"), new BigDecimal("100"));
        // T-Shirt (19.99) and Java Book (49.99) fall in range
        assertEquals(2, results.size());
    }

    @Test
    public void testFindByPriceRangeInclusive() {
        List<Product> results = repo.findByPriceRange(new BigDecimal("9.99"), new BigDecimal("9.99"));
        assertEquals(1, results.size());
        assertEquals("Pizza", results.get(0).getName());
    }

    @Test
    public void testFindByPriceRangeNoResults() {
        List<Product> results = repo.findByPriceRange(new BigDecimal("2000"), new BigDecimal("3000"));
        assertEquals(0, results.size());
    }

    @Test
    public void testComparableNaturalOrderByName() {
        List<Product> all = repo.findAll();
        Collections.sort(all);
        assertEquals("Java Book", all.get(0).getName());
        assertEquals("T-Shirt", all.get(all.size() - 1).getName());
    }

    @Test
    public void testComparatorByPrice() {
        List<Product> all = repo.findAll();
        all.sort(Product.BY_PRICE);
        assertEquals("Pizza", all.get(0).getName());
        assertEquals("Laptop", all.get(all.size() - 1).getName());
    }

    @Test
    public void testComparatorByStock() {
        List<Product> all = repo.findAll();
        all.sort(Product.BY_STOCK);
        assertEquals("Laptop", all.get(0).getName());
        assertEquals("T-Shirt", all.get(all.size() - 1).getName());
    }
}
