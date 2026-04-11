package com.ecommerce.dileepsmart.repositories;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.stream.Collectors;

import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.models.Order;

public class OrderRepository extends InMemoryRepository<Order, Long> {

    private final PriorityQueue<Order> processingQueue;

    public OrderRepository() {
        // LinkedHashMap preserves insertion order — chronological results
        this.store = new LinkedHashMap<>();
        // PriorityQueue — premium users (lower Role ordinal) processed first
        this.processingQueue = new PriorityQueue<>(
            Comparator.comparingInt(order -> order.getUserRole().ordinal())
        );
    }

    @Override
    public Order save(Order entity) {
        super.save(entity);
        processingQueue.add(entity);
        return entity;
    }

    public List<Order> findByUserId(Long userId) {
        return store.values().stream()
                .filter(order -> order.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Order> findByStatus(OrderStatus status) {
        return store.values().stream()
                .filter(order -> order.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    public void addToProcessingQueue(Order order) {
        processingQueue.add(order);
    }

    public Optional<Order> processNext() {
        return Optional.ofNullable(processingQueue.poll());
    }
}
