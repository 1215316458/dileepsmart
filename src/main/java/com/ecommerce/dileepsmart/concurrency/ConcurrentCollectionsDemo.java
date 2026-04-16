package com.ecommerce.dileepsmart.concurrency;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

import com.ecommerce.dileepsmart.models.Product;

public class ConcurrentCollectionsDemo {

    // 1. ConcurrentHashMap — live product view counts
    // Multiple threads can increment simultaneously without corruption
    private final ConcurrentHashMap<Long, Integer> productViewCounts = new ConcurrentHashMap<>();

    public void recordView(Long productId) {
        // merge is atomic — no race condition
        productViewCounts.merge(productId, 1, Integer::sum);
    }

    public int getViewCount(Long productId) {
        return productViewCounts.getOrDefault(productId, 0);
    }

    public Map<Long, Integer> getAllViewCounts() {
        return productViewCounts;
    }

    // 2. CopyOnWriteArrayList — active user sessions
    // Every write creates a new copy — reads never block, never see inconsistent state
    // Good for: frequent reads, rare writes
    private final CopyOnWriteArrayList<Long> activeSessions = new CopyOnWriteArrayList<>();

    public void userLogin(Long userId) {
        if (!activeSessions.contains(userId)) {
            activeSessions.add(userId);
        }
    }

    public void userLogout(Long userId) {
        activeSessions.remove(userId);
    }

    public boolean isUserActive(Long userId) {
        return activeSessions.contains(userId);
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }

    // 3. ConcurrentLinkedQueue — error collection during bulk processing
    // Non-blocking, lock-free — multiple threads can add errors simultaneously
    private final ConcurrentLinkedQueue<String> errorQueue = new ConcurrentLinkedQueue<>();

    public void bulkProcessProducts(List<Product> products) {
        products.parallelStream().forEach(product -> {
            try {
                if (product.getStock() <= 0) {
                    throw new RuntimeException("Out of stock: " + product.getName());
                }
                // simulate processing
            } catch (Exception e) {
                errorQueue.offer(e.getMessage()); // thread-safe, non-blocking
            }
        });
    }

    public ConcurrentLinkedQueue<String> getErrors() {
        return errorQueue;
    }

    public void clearErrors() {
        errorQueue.clear();
    }

    // 4. ForkJoinPool — recursive inventory value calculation
    // Splits list into halves, calculates each half in parallel, combines results
    public BigDecimal calculateTotalInventoryValue(List<Product> products) {
        ForkJoinPool pool = new ForkJoinPool();
        try {
            return pool.invoke(new InventoryValueTask(products, 0, products.size()));
        } finally {
            pool.shutdown();
        }
    }

    // RecursiveTask — the "divide and conquer" unit
    static class InventoryValueTask extends RecursiveTask<BigDecimal> {
        private static final int THRESHOLD = 10; // split until chunk <= 10 products
        private final List<Product> products;
        private final int start;
        private final int end;

        InventoryValueTask(List<Product> products, int start, int end) {
            this.products = products;
            this.start = start;
            this.end = end;
        }

        @Override
        protected BigDecimal compute() {
            int size = end - start;

            // Base case: small enough, compute directly
            if (size <= THRESHOLD) {
                BigDecimal total = BigDecimal.ZERO;
                for (int i = start; i < end; i++) {
                    Product p = products.get(i);
                    total = total.add(p.getPrice().multiply(BigDecimal.valueOf(p.getStock())));
                }
                return total;
            }

            // Recursive case: split into two halves
            int mid = start + size / 2;
            InventoryValueTask leftTask = new InventoryValueTask(products, start, mid);
            InventoryValueTask rightTask = new InventoryValueTask(products, mid, end);

            // Fork left task (runs in another thread)
            leftTask.fork();

            // Compute right task in current thread
            BigDecimal rightResult = rightTask.compute();

            // Join left task (wait for result)
            BigDecimal leftResult = leftTask.join();

            // Combine results
            return leftResult.add(rightResult);
        }
    }
}
