package com.ecommerce.dileepsmart.concurrency;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class FlashSaleManager {

    // CountDownLatch — sale starts only when all services are ready
    private final CountDownLatch serviceReadyLatch = new CountDownLatch(3);

    // Semaphore — max 100 concurrent purchase attempts
    private final Semaphore purchaseSemaphore = new Semaphore(100);

    // AtomicInteger — remaining flash sale stock (lock-free)
    private final AtomicInteger remainingStock;

    // CyclicBarrier — batch processing, wait for 10 orders then process together
    private final CyclicBarrier batchBarrier;

    public FlashSaleManager(int totalStock, Runnable batchAction) {
        this.remainingStock = new AtomicInteger(totalStock);
        this.batchBarrier = new CyclicBarrier(10, batchAction);
    }

    // --- CountDownLatch: Service Readiness ---

    // Each service calls this when initialized
    public void serviceReady(String serviceName) {
        System.out.println("[Ready] " + serviceName + " initialized");
        serviceReadyLatch.countDown();
    }

    // Blocks until all 3 services are ready
    public void waitForServicesReady() throws InterruptedException {
        System.out.println("[Sale] Waiting for all services to initialize...");
        serviceReadyLatch.await();
        System.out.println("[Sale] All services ready! Flash sale started!");
    }

    // --- Semaphore: Concurrent Purchase Limit ---

    // Attempt to purchase — blocks if 100 concurrent attempts already in progress
    public boolean attemptPurchase(String userId) {
        try {
            purchaseSemaphore.acquire();
            try {
                return tryDecrementStock(userId);
            } finally {
                purchaseSemaphore.release();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    // --- AtomicInteger: Lock-Free Stock Decrement ---

    // CAS loop — retry until successful or out of stock
    private boolean tryDecrementStock(String userId) {
        while (true) {
            int current = remainingStock.get();
            if (current <= 0) {
                System.out.println("[Sold Out] " + userId + " — no stock remaining");
                return false;
            }
            // compareAndSet: "if stock is still 'current', set to 'current - 1'"
            // If another thread changed it between get() and CAS, retry
            if (remainingStock.compareAndSet(current, current - 1)) {
                System.out.println("[Purchased] " + userId + " got item. Remaining: " + (current - 1));
                return true;
            }
            // CAS failed — another thread changed stock, retry
        }
    }

    // --- CyclicBarrier: Batch Processing ---

    // Each order waits at the barrier. When 10 arrive, batchAction runs, all proceed.
    public void waitForBatch() throws Exception {
        batchBarrier.await();
    }

    // --- Getters ---

    public int getRemainingStock() {
        return remainingStock.get();
    }

    public int getAvailablePermits() {
        return purchaseSemaphore.availablePermits();
    }
}
