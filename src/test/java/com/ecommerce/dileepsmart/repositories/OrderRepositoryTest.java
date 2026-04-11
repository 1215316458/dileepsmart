package com.ecommerce.dileepsmart.repositories;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class OrderRepositoryTest {

    private OrderRepository repo;
    private Product product;

    @Before
    public void setUp() {
        repo = new OrderRepository();
        product = new Product("Item", "desc", new BigDecimal("100"), 10, Category.ELECTRONICS);
    }

    private Order createOrder(Long userId, Role role) {
        return new Order.Builder(userId)
                .userRole(role)
                .items(Arrays.asList(new CartItem(product, 1)))
                .shippingAddress("123 Main St")
                .build();
    }

    @Test
    public void testSaveAndFind() {
        Order order = createOrder(1L, Role.CUSTOMER);
        repo.save(order);
        Optional<Order> found = repo.findById(order.getId());
        assertTrue(found.isPresent());
    }

    @Test
    public void testFindByUserId() {
        repo.save(createOrder(1L, Role.CUSTOMER));
        repo.save(createOrder(1L, Role.CUSTOMER));
        repo.save(createOrder(2L, Role.ADMIN));

        List<Order> user1Orders = repo.findByUserId(1L);
        assertEquals(2, user1Orders.size());

        List<Order> user2Orders = repo.findByUserId(2L);
        assertEquals(1, user2Orders.size());
    }

    @Test
    public void testFindByUserIdPreservesInsertionOrder() {
        Order first = createOrder(1L, Role.CUSTOMER);
        Order second = createOrder(1L, Role.CUSTOMER);
        repo.save(first);
        repo.save(second);

        List<Order> orders = repo.findByUserId(1L);
        assertEquals(first.getId(), orders.get(0).getId());
        assertEquals(second.getId(), orders.get(1).getId());
    }

    @Test
    public void testFindByStatus() {
        Order order1 = createOrder(1L, Role.CUSTOMER);
        Order order2 = createOrder(2L, Role.CUSTOMER);
        repo.save(order1);
        repo.save(order2);
        order1.transitionTo(OrderStatus.CONFIRMED);

        List<Order> pending = repo.findByStatus(OrderStatus.PENDING);
        assertEquals(1, pending.size());

        List<Order> confirmed = repo.findByStatus(OrderStatus.CONFIRMED);
        assertEquals(1, confirmed.size());
    }

    @Test
    public void testSaveAutoAddsToProcessingQueue() {
        repo.save(createOrder(1L, Role.CUSTOMER));
        Optional<Order> next = repo.processNext();
        assertTrue(next.isPresent());
    }

    @Test
    public void testProcessingQueuePriorityAdminFirst() {
        Order customerOrder = createOrder(1L, Role.CUSTOMER);
        Order adminOrder = createOrder(2L, Role.ADMIN);

        repo.save(customerOrder);
        repo.save(adminOrder);

        // ADMIN should be processed first (lower ordinal)
        Optional<Order> first = repo.processNext();
        assertTrue(first.isPresent());
        assertEquals(Role.ADMIN, first.get().getUserRole());

        Optional<Order> second = repo.processNext();
        assertTrue(second.isPresent());
        assertEquals(Role.CUSTOMER, second.get().getUserRole());
    }

    @Test
    public void testProcessingQueuePriorityOrder() {
        Order customerOrder = createOrder(1L, Role.CUSTOMER);
        Order sellerOrder = createOrder(2L, Role.SELLER);
        Order adminOrder = createOrder(3L, Role.ADMIN);

        repo.save(customerOrder);
        repo.save(sellerOrder);
        repo.save(adminOrder);

        assertEquals(Role.ADMIN, repo.processNext().get().getUserRole());
        assertEquals(Role.SELLER, repo.processNext().get().getUserRole());
        assertEquals(Role.CUSTOMER, repo.processNext().get().getUserRole());
    }

    @Test
    public void testProcessNextEmptyQueue() {
        Optional<Order> next = repo.processNext();
        assertFalse(next.isPresent());
    }

    @Test
    public void testFindByUserIdNoResults() {
        List<Order> orders = repo.findByUserId(999L);
        assertEquals(0, orders.size());
    }
}
