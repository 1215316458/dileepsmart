package com.ecommerce.dileepsmart.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class InMemoryRepositoryTest {

    private ProductRepository repo;

    @Before
    public void setUp() {
        repo = new ProductRepository();
    }

    @Test
    public void testSaveAndFindById() {
        Product product = new Product("Laptop", "Gaming", new BigDecimal("1000"), 10, Category.ELECTRONICS);
        repo.save(product);
        Optional<Product> found = repo.findById(product.getId());
        assertTrue(found.isPresent());
        assertEquals("Laptop", found.get().getName());
    }

    @Test
    public void testFindByIdNotFound() {
        Optional<Product> found = repo.findById(999L);
        assertFalse(found.isPresent());
    }

    @Test
    public void testFindAll() {
        repo.save(new Product("A", "desc", new BigDecimal("10"), 5, Category.BOOKS));
        repo.save(new Product("B", "desc", new BigDecimal("20"), 3, Category.CLOTHING));
        List<Product> all = repo.findAll();
        assertEquals(2, all.size());
    }

    @Test
    public void testDeleteById() {
        Product product = new Product("Item", "desc", new BigDecimal("50"), 10, Category.FOOD);
        repo.save(product);
        assertTrue(repo.existsById(product.getId()));
        repo.deleteById(product.getId());
        assertFalse(repo.existsById(product.getId()));
    }

    @Test
    public void testExistsById() {
        Product product = new Product("Item", "desc", new BigDecimal("50"), 10, Category.FOOD);
        assertFalse(repo.existsById(product.getId()));
        repo.save(product);
        assertTrue(repo.existsById(product.getId()));
    }

    @Test
    public void testCount() {
        assertEquals(0, repo.count());
        repo.save(new Product("A", "desc", new BigDecimal("10"), 5, Category.BOOKS));
        repo.save(new Product("B", "desc", new BigDecimal("20"), 3, Category.CLOTHING));
        assertEquals(2, repo.count());
    }

    @Test
    public void testSaveOverwritesExisting() {
        Product product = new Product("Item", "desc", new BigDecimal("50"), 10, Category.FOOD);
        repo.save(product);
        product.setName("Updated Item");
        repo.save(product);
        assertEquals(1, repo.count());
        assertEquals("Updated Item", repo.findById(product.getId()).get().getName());
    }
}
