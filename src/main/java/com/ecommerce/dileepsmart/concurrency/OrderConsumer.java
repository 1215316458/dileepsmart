package com.ecommerce.dileepsmart.concurrency;

import com.ecommerce.dileepsmart.models.Order;

public class OrderConsumer implements Runnable{
    private OrderQueue orderQueue;
    private String name;
    private volatile boolean running = true;
    private OrderCounter orderCounter;
    private static final long poisonPill = -1;

    
    public OrderConsumer(OrderQueue orderQueue, String name) {
        this.orderQueue = orderQueue;
        this.name = name;
        this.orderCounter = new OrderCounter();
    }

    @Override
    public void run() {
        while(running) {
            try {
                Order order = orderQueue.takeOrder();
                if (order.getUserId() == poisonPill){
                    stop();
                    break;
                }
                System.out.println(name + " consumed order: " + order.getId());
                orderCounter.increment();
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void stop() {
        running = false;
    }

}
