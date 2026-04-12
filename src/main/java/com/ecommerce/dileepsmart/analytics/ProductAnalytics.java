package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;

public class ProductAnalytics {
    // private List<Product> products;
    // private List<Order> orders;

    // ProductAnalytics(List<Product> products, List<Order> orders) {
    // this.products = products;
    // this.orders = orders;
    // }

    public Map<Long, Integer> topNProductsBySales(List<Order> orders, int n) {
        return orders.stream().flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(cartItem -> cartItem.getProduct().getId(),
                        Collectors.summingInt(cartItem -> cartItem.getQuantity())))
                .entrySet().stream().sorted(Map.Entry.<Long, Integer>comparingByValue().reversed()).limit(n)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1,
                        () -> new java.util.LinkedHashMap<>()));
    }

    public List<Product> productsNeverOrdered(List<Product> products, List<Order> orders) {
        Set<Long> orderProductIds = orders.stream().flatMap(order -> order.getItems().stream())
                .map(cartItem -> cartItem.getProduct().getId()).collect(Collectors.toSet());
        return products.stream().filter(prouct -> !orderProductIds.contains(prouct.getId()))
                .collect(Collectors.toList());
    }

    public Map<Category, Long> categoryDistribution(List<Product> products) {
        return products.stream()
                .collect(Collectors.groupingBy(product -> product.getCategory(), Collectors.counting()));
    }

    public Map<String, Long> priceHistogram(List<Product> products) {
        return products.stream().collect(Collectors.groupingBy(
                product -> {
                    BigDecimal price = product.getPrice();
                    if (price.compareTo(new BigDecimal("50")) <= 0)
                        return "$0-50";
                    if (price.compareTo(new BigDecimal("100")) <= 0)
                        return "$50-100";
                    if (price.compareTo(new BigDecimal("500")) <= 0)
                        return "$100-500";
                    return "$500+";
                },
                Collectors.counting()));
    }
}
