package com.ecommerce.dileepsmart.concurrency;

import java.time.LocalDateTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.ecommerce.dileepsmart.repositories.ProductRepository;

public class ScheduledTaskManager {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);
    private final InventoryManager inventoryManager;
    private final OrderCounter orderCounter;
    private final ProductRepository productRepository;

    private ScheduledFuture<?> stockMonitorFuture;
    private ScheduledFuture<?> metricsReporterFuture;
    private ScheduledFuture<?> cartCleanupFuture;

    public ScheduledTaskManager(InventoryManager inventoryManager, OrderCounter orderCounter,
                                ProductRepository productRepository) {
        this.inventoryManager = inventoryManager;
        this.orderCounter = orderCounter;
        this.productRepository = productRepository;
    }

    public void startAll() {
        startStockMonitor();
        startMetricsReporter();
        startCartCleanup();
        System.out.println("[Scheduler] All tasks started");
    }

    // Task 1: Check low stock every 5 seconds (fixedRate)
    private void startStockMonitor() {
        stockMonitorFuture = scheduler.scheduleAtFixedRate(() -> {
            try {
                System.out.println("[StockMonitor] Checking stock levels...");
                productRepository.findAll().stream()
                        .filter(product -> product.getStock() < 10)
                        .forEach(product -> System.out.println(
                                "[StockMonitor] LOW STOCK: " + product.getName() + " — " + product.getStock() + " remaining"
                        ));
            } catch (Exception e) {
                System.out.println("[StockMonitor] Error: " + e.getMessage());
            }
        }, 0, 5, TimeUnit.SECONDS);
    }

    // Task 2: Print metrics every 10 seconds (fixedRate)
    private void startMetricsReporter() {
        metricsReporterFuture = scheduler.scheduleAtFixedRate(() -> {
            try {
                System.out.println("[Metrics] Time: " + LocalDateTime.now()
                        + " | Orders processed: " + orderCounter.getCount());
            } catch (Exception e) {
                System.out.println("[Metrics] Error: " + e.getMessage());
            }
        }, 0, 10, TimeUnit.SECONDS);
    }

    // Task 3: Clean up expired carts every 30 seconds (fixedDelay)
    private void startCartCleanup() {
        cartCleanupFuture = scheduler.scheduleWithFixedDelay(() -> {
            try {
                System.out.println("[CartCleanup] Cleaning up expired cart sessions...");
                // Simulate cleanup work
                Thread.sleep(500);
                System.out.println("[CartCleanup] Cleanup complete");
            } catch (Exception e) {
                System.out.println("[CartCleanup] Error: " + e.getMessage());
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    // Cancel individual tasks
    public void stopStockMonitor() {
        if (stockMonitorFuture != null) {
            stockMonitorFuture.cancel(false);
            System.out.println("[Scheduler] Stock monitor stopped");
        }
    }

    public void stopMetricsReporter() {
        if (metricsReporterFuture != null) {
            metricsReporterFuture.cancel(false);
            System.out.println("[Scheduler] Metrics reporter stopped");
        }
    }

    public void stopCartCleanup() {
        if (cartCleanupFuture != null) {
            cartCleanupFuture.cancel(false);
            System.out.println("[Scheduler] Cart cleanup stopped");
        }
    }

    // Graceful shutdown
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
        System.out.println("[Scheduler] All tasks shut down");
    }
}
