package com.ecommerce.dileepsmart.service;

import java.util.function.Consumer;

import com.ecommerce.dileepsmart.models.Order;

public class OrderLogger {
    public static Consumer<Order> logger() {
        return order -> System.out.println(
                "Order #" + order.getId() + " | Status: " + order.getStatus()
                 + " | Total: " + order.getTotalAmount());
    }

}
