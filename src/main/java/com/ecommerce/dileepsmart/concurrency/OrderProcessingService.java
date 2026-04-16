package com.ecommerce.dileepsmart.concurrency;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;

public class OrderProcessingService {

    private final ExecutorService executor;
    private final InventoryManager inventoryManager;
    private final OrderCounter orderCounter;

    public OrderProcessingService(InventoryManager inventoryManager, OrderCounter orderCounter) {
        this.executor = Executors.newFixedThreadPool(10);
        this.inventoryManager = inventoryManager;
        this.orderCounter = orderCounter;
    }

    // Main pipeline — chains all 5 stages
    public CompletableFuture<Order> processOrder(Order order) {
        return validateOrder(order)
                .thenCompose(this::reserveInventory)
                .thenCompose(this::processPayment)
                .thenCompose(this::confirmOrder)
                .thenApply(this::sendConfirmation)
                .exceptionally(ex -> handleFailure(order, ex));
    }

    // Batch — process all orders in parallel, wait for all
    public CompletableFuture<Void> processAllOrders(List<Order> orders) {
        CompletableFuture<?>[] futures = orders.stream()
                .map(this::processOrder)
                .toArray(CompletableFuture[]::new);
        return CompletableFuture.allOf(futures);
    }

    // Stage 1: Validate order
    private CompletableFuture<Order> validateOrder(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay(200);
            if (order.getItems() == null || order.getItems().isEmpty()) {
                throw new RuntimeException("Order has no items");
            }
            if (order.getUserId() == null) {
                throw new RuntimeException("Order has no userId");
            }
            System.out.println("[Validate] Order #" + order.getId() + " is valid");
            return order;
        }, executor);
    }

    // Stage 2: Reserve inventory for each item
    private CompletableFuture<Order> reserveInventory(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay(500);
            for (CartItem item : order.getItems()) {
                inventoryManager.reserveStock(item.getProduct().getId(), item.getQuantity());
            }
            System.out.println("[Reserve] Stock reserved for Order #" + order.getId());
            return order;
        }, executor);
    }

    // Stage 3: Process payment (simulates random success/failure)
    private CompletableFuture<Order> processPayment(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay(1000);
            // Simulate 90% success rate
            if (Math.random() < 0.1) {
                throw new RuntimeException("Payment failed for Order #" + order.getId());
            }
            System.out.println("[Payment] Payment processed for Order #" + order.getId());
            return order;
        }, executor);
    }

    // Stage 4: Confirm order
    private CompletableFuture<Order> confirmOrder(Order order) {
        return CompletableFuture.supplyAsync(() -> {
            simulateDelay(200);
            order.transitionTo(OrderStatus.CONFIRMED);
            System.out.println("[Confirm] Order #" + order.getId() + " confirmed");
            return order;
        }, executor);
    }

    // Stage 5: Send confirmation (synchronous transform — thenApply)
    private Order sendConfirmation(Order order) {
        System.out.println("[Notify] Confirmation sent for Order #" + order.getId());
        orderCounter.increment();
        return order;
    }

    // Error handler — compensation: release stock, cancel order
    private Order handleFailure(Order order, Throwable ex) {
        System.out.println("[FAILED] Order #" + order.getId() + " — " + ex.getMessage());
        // Compensation: release reserved stock
        try {
            for (CartItem item : order.getItems()) {
                inventoryManager.releaseStock(item.getProduct().getId(), item.getQuantity());
            }
            order.transitionTo(OrderStatus.CANCELLED);
            System.out.println("[Compensate] Stock released, Order #" + order.getId() + " cancelled");
        } catch (Exception e) {
            System.out.println("[Compensate] Failed to compensate Order #" + order.getId());
        }
        return order;
    }

    // Query multiple payment providers — use first response (anyOf)
    public CompletableFuture<String> queryPaymentProviders(Order order) {
        CompletableFuture<String> provider1 = CompletableFuture.supplyAsync(() -> {
            simulateDelay(800);
            System.out.println("[PayPal] Responded for Order #" + order.getId());
            return "PayPal";
        }, executor);

        CompletableFuture<String> provider2 = CompletableFuture.supplyAsync(() -> {
            simulateDelay(500);
            System.out.println("[Stripe] Responded for Order #" + order.getId());
            return "Stripe";
        }, executor);

        CompletableFuture<String> provider3 = CompletableFuture.supplyAsync(() -> {
            simulateDelay(1200);
            System.out.println("[RazorPay] Responded for Order #" + order.getId());
            return "RazorPay";
        }, executor);

        // anyOf — returns as soon as the FIRST one completes
        return CompletableFuture.anyOf(provider1, provider2, provider3)
                .thenApply(result -> {
                    String winner = (String) result;
                    System.out.println("[Payment] Using " + winner + " (fastest) for Order #" + order.getId());
                    return winner;
                });
    }

    private void simulateDelay(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
        }
    }
}
