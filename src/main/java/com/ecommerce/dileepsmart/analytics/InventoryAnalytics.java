package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;

public class InventoryAnalytics {

    // 1. Products with stock below threshold, sorted lowest first
    public List<Product> lowStockAlerts(List<Product> products, int threshold) {
        return products.stream()
                .filter(product -> product.getStock() < threshold)
                .sorted(Product.BY_STOCK)
                .collect(Collectors.toList());
    }

    // 2. Sum of (price × stock) across all products
    public BigDecimal totalInventoryValue(List<Product> products) {
        return products.stream()
                .map(product -> product.getPrice().multiply(BigDecimal.valueOf(product.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 3. Products with zero orders in last 30 days
    public List<Product> deadStock(List<Product> products, List<Order> orders) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        Set<Long> recentlyOrderedIds = orders.stream()
                .filter(order -> order.getCreatedAt().isAfter(thirtyDaysAgo))
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getId())
                .collect(Collectors.toSet());

        return products.stream()
                .filter(product -> !recentlyOrderedIds.contains(product.getId()))
                .collect(Collectors.toList());
    }

    // 4. Products where estimated monthly demand (orders per week × 4) > current stock
    public List<Product> restockSuggestions(List<Product> products, List<Order> orders) {
        // Calculate total quantity ordered per product
        Map<Long, Integer> totalOrdered = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item.getProduct().getId(),
                        Collectors.summingInt(item -> item.getQuantity())
                ));

        // Calculate weeks spanned by orders
        long weeks = 1;
        if (!orders.isEmpty()) {
            LocalDateTime earliest = orders.stream()
                    .map(Order::getCreatedAt)
                    .min(LocalDateTime::compareTo)
                    .get();
            long days = java.time.Duration.between(earliest, LocalDateTime.now()).toDays();
            weeks = Math.max(1, days / 7);
        }

        long finalWeeks = weeks;
        return products.stream()
                .filter(product -> {
                    int ordered = totalOrdered.getOrDefault(product.getId(), 0);
                    long weeklyDemand = ordered / finalWeeks;
                    long monthlyDemand = weeklyDemand * 4;
                    return monthlyDemand > product.getStock();
                })
                .collect(Collectors.toList());
    }
}
