package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.models.Product;

public class ParallelStreamExamples {

    // 1. Bulk price update using parallel stream
    public void bulkPriceUpdate(List<Product> products, BigDecimal percentage) {
        BigDecimal multiplier = BigDecimal.ONE.add(percentage.divide(new BigDecimal("100")));
        products.parallelStream()
                .forEach(product -> product.setPrice(
                        product.getPrice().multiply(multiplier).setScale(2, RoundingMode.HALF_UP)
                ));
    }

    // 2. Demonstrate when parallel is slower — small collections
    public void demonstrateWhenParallelIsSlower(List<Product> products) {
        // Sequential
        long start = System.nanoTime();
        long seqCount = products.stream()
                .filter(p -> p.getStock() > 0)
                .count();
        long seqTime = System.nanoTime() - start;

        // Parallel
        start = System.nanoTime();
        long parCount = products.parallelStream()
                .filter(p -> p.getStock() > 0)
                .count();
        long parTime = System.nanoTime() - start;

        System.out.println("Sequential: " + seqTime + " ns, count: " + seqCount);
        System.out.println("Parallel:   " + parTime + " ns, count: " + parCount);
        System.out.println("Parallel " + (parTime > seqTime ? "SLOWER" : "FASTER"));
    }

    // 3. UNSAFE — parallel stream writing to ArrayList (not thread-safe)
    // Elements can be lost, duplicated, or throw ArrayIndexOutOfBoundsException
    public List<String> unsafeParallelCollection(List<Product> products) {
        List<String> names = new ArrayList<>();
        products.parallelStream()
                .forEach(p -> names.add(p.getName())); // BROKEN — ArrayList is not thread-safe
        return names;
    }

    // 4a. SAFE — using ConcurrentLinkedQueue
    public List<String> safeParallelWithConcurrentQueue(List<Product> products) {
        ConcurrentLinkedQueue<String> names = new ConcurrentLinkedQueue<>();
        products.parallelStream()
                .forEach(p -> names.add(p.getName()));
        return new ArrayList<>(names);
    }

    // 4b. SAFE — using Collectors.toList() (best approach)
    public List<String> safeParallelWithCollector(List<Product> products) {
        return products.parallelStream()
                .map(Product::getName)
                .collect(Collectors.toList());
    }
}
