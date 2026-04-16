package com.ecommerce.dileepsmart.concurrency;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.exceptions.InsufficientStockException;
import com.ecommerce.dileepsmart.exceptions.ProductNotFoundException;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.repositories.ProductRepository;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class InventoryManagerTest {

    private InventoryManager manager;
    private ProductRepository repo;
    private Product laptop;

    @Before
    public void setUp() {
        repo = new ProductRepository();
        laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 100, Category.ELECTRONICS);
        repo.save(laptop);
        manager = new InventoryManager(repo);
    }

    @Test
    public void testGetStock() {
        assertEquals(100, manager.getStock(laptop.getId()));
    }

    @Test(expected = ProductNotFoundException.class)
    public void testGetStockNotFound() {
        manager.getStock(999L);
    }

    @Test
    public void testCheckAvailabilityTrue() {
        assertTrue(manager.checkAvailability(laptop.getId(), 50));
    }

    @Test
    public void testCheckAvailabilityFalse() {
        assertFalse(manager.checkAvailability(laptop.getId(), 200));
    }

    @Test
    public void testReserveStock() {
        manager.reserveStock(laptop.getId(), 10);
        assertEquals(90, manager.getStock(laptop.getId()));
    }

    @Test(expected = InsufficientStockException.class)
    public void testReserveStockInsufficient() {
        manager.reserveStock(laptop.getId(), 200);
    }

    @Test
    public void testReleaseStock() {
        manager.reserveStock(laptop.getId(), 10);
        manager.releaseStock(laptop.getId(), 5);
        assertEquals(95, manager.getStock(laptop.getId()));
    }

    @Test
    public void testConcurrentReads() throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Thread t = new Thread(() -> {
                int stock = manager.getStock(laptop.getId());
                assertEquals(100, stock);
            });
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
    }

    @Test
    public void testConcurrentReserve() throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Thread t = new Thread(() -> manager.reserveStock(laptop.getId(), 1));
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        assertEquals(50, manager.getStock(laptop.getId()));
    }
}
