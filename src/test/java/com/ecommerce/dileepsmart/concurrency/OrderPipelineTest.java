package com.ecommerce.dileepsmart.concurrency;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Test;
import static org.junit.Assert.*;

public class OrderPipelineTest {

    private Product createProduct() {
        return new Product("Item", "desc", new BigDecimal("100"), 100, Category.ELECTRONICS);
    }

    private Order createOrder(Long userId) {
        return new Order.Builder(userId)
                .userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(createProduct(), 1)))
                .build();
    }

    @Test
    public void testOrderQueuePutAndTake() throws InterruptedException {
        OrderQueue queue = new OrderQueue();
        Order order = createOrder(1L);
        queue.addOrder(order);
        assertEquals(1, queue.getCurrentSize());
        Order taken = queue.takeOrder();
        assertEquals(order.getId(), taken.getId());
        assertEquals(0, queue.getCurrentSize());
    }

    @Test
    public void testProducerConsumerPipeline() throws InterruptedException {
        OrderQueue queue = new OrderQueue();

        List<Order> orders = Arrays.asList(
                createOrder(1L), createOrder(2L), createOrder(3L)
        );

        // Poison pill order (userId = -1)
        Order poisonPill = new Order.Builder(-1L)
                .userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(createProduct(), 1)))
                .build();

        // Producer
        Thread producer = new Thread(new OrderProducer(queue, "Producer-1", orders));
        producer.start();
        producer.join();

        // Add poison pill
        queue.addOrder(poisonPill);

        // Consumer
        OrderConsumer consumer = new OrderConsumer(queue, "Consumer-1");
        Thread consumerThread = new Thread(consumer);
        consumerThread.start();
        consumerThread.join(5000);

        assertFalse(consumerThread.isAlive());
    }

    @Test
    public void testMultipleProducers() throws InterruptedException {
        OrderQueue queue = new OrderQueue();

        List<Order> batch1 = Arrays.asList(createOrder(1L), createOrder(2L));
        List<Order> batch2 = Arrays.asList(createOrder(3L), createOrder(4L));

        Thread producer1 = new Thread(new OrderProducer(queue, "Producer-1", batch1));
        Thread producer2 = new Thread(new OrderProducer(queue, "Producer-2", batch2));

        producer1.start();
        producer2.start();
        producer1.join();
        producer2.join();

        assertEquals(4, queue.getCurrentSize());
    }
}
