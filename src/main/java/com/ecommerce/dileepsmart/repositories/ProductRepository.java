package com.ecommerce.dileepsmart.repositories;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ProductRepository extends InMemoryRepository<Product, Long> {

    // TreeMap keeps prices sorted — enables efficient range queries via subMap()
    private final TreeMap<BigDecimal, List<Product>> priceIndex = new TreeMap<>();

    public ProductRepository() {
        this.store = new ConcurrentHashMap<>();
    }

    @Override
    public Product save(Product entity) {
        super.save(entity);
        // Maintain the price index whenever a product is saved
        priceIndex.computeIfAbsent(entity.getPrice(), k -> new ArrayList<>()).add(entity);
        return entity;
    }

    public List<Product> findByCategory(Category category) {
        return store.values().stream()
                .filter(p -> p.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    public List<Product> findByNameContaining(String keyword) {
        return store.values().stream()
                .filter(p -> p.getName().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Product> findByPriceRange(BigDecimal min, BigDecimal max) {
        // subMap(fromKey, inclusive, toKey, inclusive) returns sorted entries in range
        return priceIndex.subMap(min, true, max, true)
                .values().stream()
                .flatMap(List::stream)    // flatten List<List<Product>> into List<Product>
                .collect(Collectors.toList());
    }
}
