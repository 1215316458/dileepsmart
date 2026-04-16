package com.ecommerce.dileepsmart.concurrency;

import java.util.concurrent.LinkedBlockingQueue;

import com.ecommerce.dileepsmart.models.Order;

public class OrderQueue {
    private LinkedBlockingQueue<Order> orderQueue = new LinkedBlockingQueue<>(50);

    public void addOrder(Order order) throws InterruptedException {
        orderQueue.put(order);
    }

    public Order takeOrder() throws InterruptedException {
        return orderQueue.take();
    }

    public int getCurrentSize() {
        return orderQueue.size();
    }


}
