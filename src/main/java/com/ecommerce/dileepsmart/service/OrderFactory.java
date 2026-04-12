package com.ecommerce.dileepsmart.service;

import java.util.function.Supplier;

import com.ecommerce.dileepsmart.models.Order;

public class OrderFactory {

    public static Supplier<Order> createOrder() {
        return () -> new Order.Builder(1L).shippingAddress("Gachibowli").build();
    }

}
