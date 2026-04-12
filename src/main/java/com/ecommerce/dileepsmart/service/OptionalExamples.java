package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.exceptions.ProductNotFoundException;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;

public class OptionalExamples {

    // Find cheapest product in a category using Stream.min
    public Optional<Product> findCheapestInCategory(List<Product> products, Category category) {
        return products.stream()
                .filter(product -> product.getCategory() == category)
                .min(Product.BY_PRICE);
    }

    // Find order with highest total for a specific user using Stream.max
    public Optional<Order> getOrderWithHighestValue(List<Order> orders, Long userId) {
        return orders.stream()
                .filter(order -> order.getUserId().equals(userId))
                .max((o1, o2) -> o1.getTotalAmount().compareTo(o2.getTotalAmount()));
    }

    // Chain: findById → map to price → filter under limit → orElseThrow
    public BigDecimal getProductPriceIfUnderLimit(List<Product> products, Long id, BigDecimal limit) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst()
                .map(Product::getPrice)
                .filter(price -> price.compareTo(limit) < 0)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product " + id + " not found or price exceeds limit " + limit
                ));
    }

    // Get product name or default if not found
    public String getProductNameOrDefault(List<Product> products, Long id, String defaultName) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst()
                .map(Product::getName)
                .orElse(defaultName);
    }

    // Execute action only if product exists
    public void logProductIfExists(List<Product> products, Long id) {
        products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst()
                .ifPresent(product -> System.out.println(
                        "Found: " + product.getName() + " at $" + product.getPrice()
                ));
    }

    // flatMap — when inner method also returns Optional
    public Optional<BigDecimal> getCheapestPriceInCategory(List<Product> products, Category category) {
        return findCheapestInCategory(products, category)
                .flatMap(product -> Optional.ofNullable(product.getPrice()));
    }
}
