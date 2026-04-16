package com.ecommerce.dileepsmart.concurrency;

import java.util.List;

import com.ecommerce.dileepsmart.models.Order;

public class OrderProducer implements Runnable {
    private OrderQueue orderQueue;
    private String name;
    private List<Order> produceOrders;

    public OrderProducer(OrderQueue orderQueue, String name, List<Order> produceOrders) {
        this.orderQueue = orderQueue;
        this.name = name;
        this.produceOrders = produceOrders;
    }

    @Override
    public void run() {
        for (Order order : produceOrders) {
            try {
                orderQueue.addOrder(order);
                System.out.println(name + " produced order: " + order.getId());
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
