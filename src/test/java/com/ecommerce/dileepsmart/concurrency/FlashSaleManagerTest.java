package com.ecommerce.dileepsmart.concurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;
import static org.junit.Assert.*;

public class FlashSaleManagerTest {

    @Test
    public void testCountDownLatch() throws InterruptedException {
        FlashSaleManager manager = new FlashSaleManager(100, () -> {});

        Thread service1 = new Thread(() -> manager.serviceReady("InventoryService"));
        Thread service2 = new Thread(() -> manager.serviceReady("PricingService"));
        Thread service3 = new Thread(() -> manager.serviceReady("NotificationService"));

        service1.start();
        service2.start();
        service3.start();

        // Should not block since all 3 services call serviceReady
        manager.waitForServicesReady();
    }

    @Test
    public void testAtomicStockDecrement() {
        FlashSaleManager manager = new FlashSaleManager(10, () -> {});
        for (int i = 0; i < 10; i++) {
            assertTrue(manager.attemptPurchase("user-" + i));
        }
        // 11th attempt should fail
        assertFalse(manager.attemptPurchase("user-extra"));
        assertEquals(0, manager.getRemainingStock());
    }

    @Test
    public void testConcurrentPurchases() throws InterruptedException {
        FlashSaleManager manager = new FlashSaleManager(100, () -> {});
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            final int userId = i;
            Thread t = new Thread(() -> {
                if (manager.attemptPurchase("user-" + userId)) {
                    successCount.incrementAndGet();
                } else {
                    failCount.incrementAndGet();
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        // Exactly 100 should succeed, 100 should fail
        assertEquals(100, successCount.get());
        assertEquals(100, failCount.get());
        assertEquals(0, manager.getRemainingStock());
    }

    @Test
    public void testSemaphorePermits() {
        FlashSaleManager manager = new FlashSaleManager(100, () -> {});
        assertEquals(100, manager.getAvailablePermits());
        manager.attemptPurchase("user-1");
        // Permits should be back to 100 after purchase completes
        assertEquals(100, manager.getAvailablePermits());
    }
}
