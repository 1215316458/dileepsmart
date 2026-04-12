package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;

public class OrderAnalytics {

    // 1. Revenue per category
    public Map<Category, BigDecimal> revenuePerCategory(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.getItems().stream())
                .collect(Collectors.groupingBy(
                        cartItem -> cartItem.getProduct().getCategory(),
                        Collectors.reducing(BigDecimal.ZERO, CartItem::getSubtotal, BigDecimal::add)
                ));
    }

    // 2. Monthly revenue trend
    public Map<YearMonth, BigDecimal> monthlyRevenueTrend(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        order -> YearMonth.from(order.getCreatedAt()),
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)
                ));
    }

    // 3. Average order value per user
    public Map<Long, Double> averageOrderValuePerUser(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getUserId,
                        Collectors.averagingDouble(order -> order.getTotalAmount().doubleValue())
                ));
    }

    // 4. Full report — nested groupingBy: Category → YearMonth → total revenue
    public Map<Category, Map<YearMonth, BigDecimal>> fullReport(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.getItems().stream()
                        .map(item -> new Object[]{
                                item.getProduct().getCategory(),
                                YearMonth.from(order.getCreatedAt()),
                                item.getSubtotal()
                        }))
                .collect(Collectors.groupingBy(
                        arr -> (Category) arr[0],
                        Collectors.groupingBy(
                                arr -> (YearMonth) arr[1],
                                Collectors.reducing(BigDecimal.ZERO, arr -> (BigDecimal) arr[2], BigDecimal::add)
                        )
                ));
    }

    // 5. High-value customers — users with total spend > threshold
    public List<Long> highValueCustomers(List<Order> orders, BigDecimal threshold) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        Order::getUserId,
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)
                ))
                .entrySet().stream()
                .filter(entry -> entry.getValue().compareTo(threshold) > 0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // 6. Order status distribution — partitioningBy completed vs not, then groupingBy status
    public Map<Boolean, Map<OrderStatus, Long>> orderStatusDistribution(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.partitioningBy(
                        order -> order.getStatus() == OrderStatus.DELIVERED,
                        Collectors.groupingBy(Order::getStatus, Collectors.counting())
                ));
    }
}
