package com.ecommerce.dileepsmart.models;

import java.math.BigDecimal;
import java.util.Arrays;
import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.exceptions.InvalidOrderStateException;
import org.junit.Test;
import static org.junit.Assert.*;

public class OrderTest {

    private Product createProduct(String name, String price) {
        return new Product(name, "desc", new BigDecimal(price), 10, Category.ELECTRONICS);
    }

    @Test
    public void testOrderBuilderCreation() {
        Product p = createProduct("Laptop", "1000");
        CartItem item = new CartItem(p, 1);
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(item))
                .shippingAddress("123 Main St")
                .build();

        assertNotNull(order.getId());
        assertEquals(Long.valueOf(1L), order.getUserId());
        assertEquals("123 Main St", order.getShippingAddress());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    public void testOrderTotalCalculation() {
        Product p1 = createProduct("Item1", "100");
        Product p2 = createProduct("Item2", "200");
        CartItem item1 = new CartItem(p1, 2);
        CartItem item2 = new CartItem(p2, 1);

        Order order = new Order.Builder(1L)
                .items(Arrays.asList(item1, item2))
                .build();

        assertEquals(new BigDecimal("400"), order.getTotalAmount());
    }

    @Test
    public void testValidTransition() {
        Product p = createProduct("Item", "50");
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(new CartItem(p, 1)))
                .build();

        order.transitionTo(OrderStatus.CONFIRMED);
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    public void testFullValidTransitionChain() {
        Product p = createProduct("Item", "50");
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(new CartItem(p, 1)))
                .build();

        order.transitionTo(OrderStatus.CONFIRMED);
        order.transitionTo(OrderStatus.PROCESSING);
        order.transitionTo(OrderStatus.SHIPPED);
        order.transitionTo(OrderStatus.DELIVERED);
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test(expected = InvalidOrderStateException.class)
    public void testInvalidTransitionThrowsException() {
        Product p = createProduct("Item", "50");
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(new CartItem(p, 1)))
                .build();

        order.transitionTo(OrderStatus.SHIPPED); // PENDING -> SHIPPED is invalid
    }

    @Test
    public void testCancelFromPending() {
        Product p = createProduct("Item", "50");
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(new CartItem(p, 1)))
                .build();

        order.transitionTo(OrderStatus.CANCELLED);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test(expected = InvalidOrderStateException.class)
    public void testCannotTransitionFromDelivered() {
        Product p = createProduct("Item", "50");
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(new CartItem(p, 1)))
                .build();

        order.transitionTo(OrderStatus.CONFIRMED);
        order.transitionTo(OrderStatus.PROCESSING);
        order.transitionTo(OrderStatus.SHIPPED);
        order.transitionTo(OrderStatus.DELIVERED);
        order.transitionTo(OrderStatus.CANCELLED); // DELIVERED is terminal
    }

    @Test
    public void testTransitionUpdatesUpdatedAt() {
        Product p = createProduct("Item", "50");
        Order order = new Order.Builder(1L)
                .items(Arrays.asList(new CartItem(p, 1)))
                .build();

        order.transitionTo(OrderStatus.CONFIRMED);
        assertNotNull(order.getUpdatedAt());
    }
}
