package com.ecommerce.dileepsmart.concurrency;

import java.math.BigDecimal;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.repositories.ProductRepository;

public class InventoryManagerDemo {

    public static void main(String[] args) throws InterruptedException {
        // Setup
        ProductRepository repo = new ProductRepository();
        Product laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 1000, Category.ELECTRONICS);
        repo.save(laptop);
        Long productId = laptop.getId();

        InventoryManager manager = new InventoryManager(repo);

        // 100 reader threads — read stock concurrently
        Thread[] readers = new Thread[100];
        for (int i = 0; i < 100; i++) {
            final int threadNum = i;
            readers[i] = new Thread(() -> {
                for (int j = 0; j < 10; j++) {
                    int stock = manager.getStock(productId);
                    System.out.println("Reader-" + threadNum + " sees stock: " + stock);
                }
            });
        }

        // 1 writer thread — reserves stock 100 times (1 unit each)
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                manager.reserveStock(productId, 1);
                System.out.println("Writer reserved 1 unit. Stock now: " + manager.getStock(productId));
            }
        });

        // Start all threads
        for (Thread reader : readers) {
            reader.start();
        }
        writer.start();

        // Wait for all to finish
        for (Thread reader : readers) {
            reader.join();
        }
        writer.join();

        // Final stock should be exactly 900 (1000 - 100)
        System.out.println("\n=== FINAL STOCK: " + manager.getStock(productId) + " ===");
        System.out.println("Expected: 900");
        System.out.println("Match: " + (manager.getStock(productId) == 900));
    }
}
