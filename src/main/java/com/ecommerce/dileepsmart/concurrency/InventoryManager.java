package com.ecommerce.dileepsmart.concurrency;

import java.util.concurrent.locks.ReentrantReadWriteLock;

import com.ecommerce.dileepsmart.exceptions.InsufficientStockException;
import com.ecommerce.dileepsmart.exceptions.ProductNotFoundException;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.repositories.ProductRepository;

public class InventoryManager {

    private ProductRepository productRepository;
    private ReentrantReadWriteLock readWriteLock;

    public InventoryManager(ProductRepository productRepository) {
        this.productRepository = productRepository;
        this.readWriteLock = new ReentrantReadWriteLock();
    }

    public int getStock(Long productId) {
        readWriteLock.readLock().lock();
        try {
            return productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product " + productId + " not found"))
                    .getStock();
        } finally {
            readWriteLock.readLock().unlock();
        }
    }

    public boolean checkAvailability(Long productId, int quantity) {
        readWriteLock.readLock().lock();
        try {
            return productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product " + productId + " not found"))
                    .getStock() >= quantity;
        } finally {
            readWriteLock.readLock().unlock();
        }
    }

    public void reserveStock(Long productId, int quantity) {
        readWriteLock.writeLock().lock();
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product " + productId + " not found"));
            if (product.getStock() < quantity) {
                throw new InsufficientStockException("Insufficient stock for product " + productId);
            }
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        } finally {
            readWriteLock.writeLock().unlock();
        }
    }

    public void releaseStock(Long productId, int quantity) {
        readWriteLock.writeLock().lock();
        try {
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new ProductNotFoundException("Product " + productId + " not found"));
            product.setStock(product.getStock() + quantity);
            productRepository.save(product);
        } finally {
            readWriteLock.writeLock().unlock();
        }
    }
}
