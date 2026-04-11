package com.ecommerce.dileepsmart.cart;

import java.util.Optional;
import java.util.WeakHashMap;

import com.ecommerce.dileepsmart.models.Product;

public class ProductCache {
    // WeakHashMap — entries are automatically removed when keys have no strong references
    // This simulates cache eviction: when nobody holds a reference to the key, GC cleans it up
    private final WeakHashMap<Long, Product> cache = new WeakHashMap<>();

    public void put(Long id, Product product) {
        cache.put(id, product);
    }

    public Optional<Product> get(Long id) {
        return Optional.ofNullable(cache.get(id));
    }

    public int size() {
        return cache.size();
    }

    public void clear() {
        cache.clear();
    }
}
