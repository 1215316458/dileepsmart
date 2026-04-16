package com.ecommerce.dileepsmart.concurrency;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentCollectionsDemoTest {

    private ConcurrentCollectionsDemo demo;

    @Before
    public void setUp() {
        demo = new ConcurrentCollectionsDemo();
    }

    // ConcurrentHashMap tests
    @Test
    public void testRecordView() {
        demo.recordView(1L);
        demo.recordView(1L);
        demo.recordView(2L);
        assertEquals(2, demo.getViewCount(1L));
        assertEquals(1, demo.getViewCount(2L));
    }

    @Test
    public void testConcurrentViews() throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Thread t = new Thread(() -> demo.recordView(1L));
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        assertEquals(1000, demo.getViewCount(1L));
    }

    @Test
    public void testViewCountDefault() {
        assertEquals(0, demo.getViewCount(999L));
    }

    // CopyOnWriteArrayList tests
    @Test
    public void testUserSession() {
        demo.userLogin(1L);
        assertTrue(demo.isUserActive(1L));
        demo.userLogout(1L);
        assertFalse(demo.isUserActive(1L));
    }

    @Test
    public void testActiveSessionCount() {
        demo.userLogin(1L);
        demo.userLogin(2L);
        demo.userLogin(3L);
        assertEquals(3, demo.getActiveSessionCount());
    }

    @Test
    public void testDuplicateLogin() {
        demo.userLogin(1L);
        demo.userLogin(1L);
        assertEquals(1, demo.getActiveSessionCount());
    }

    // ConcurrentLinkedQueue tests
    @Test
    public void testBulkProcessCollectsErrors() {
        Product inStock = new Product("Laptop", "desc", new BigDecimal("100"), 10, Category.ELECTRONICS);
        Product outOfStock = new Product("Phone", "desc", new BigDecimal("200"), 0, Category.ELECTRONICS);
        demo.bulkProcessProducts(Arrays.asList(inStock, outOfStock));
        assertFalse(demo.getErrors().isEmpty());
    }

    @Test
    public void testClearErrors() {
        Product outOfStock = new Product("Phone", "desc", new BigDecimal("200"), 0, Category.ELECTRONICS);
        demo.bulkProcessProducts(Arrays.asList(outOfStock));
        demo.clearErrors();
        assertTrue(demo.getErrors().isEmpty());
    }

    // ForkJoinPool tests
    @Test
    public void testForkJoinInventoryValue() {
        List<Product> products = Arrays.asList(
                new Product("A", "desc", new BigDecimal("100"), 10, Category.ELECTRONICS),
                new Product("B", "desc", new BigDecimal("50"), 20, Category.BOOKS)
        );
        BigDecimal total = demo.calculateTotalInventoryValue(products);
        // 100*10 + 50*20 = 1000 + 1000 = 2000
        assertEquals(new BigDecimal("2000"), total);
    }

    @Test
    public void testForkJoinEmptyList() {
        BigDecimal total = demo.calculateTotalInventoryValue(new ArrayList<>());
        assertEquals(BigDecimal.ZERO, total);
    }
}
