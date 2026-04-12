package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class OrderAnalyticsTest {

    private OrderAnalytics analytics;
    private List<Order> orders;
    private Product laptop, book;

    @Before
    public void setUp() {
        analytics = new OrderAnalytics();
        laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 10, Category.ELECTRONICS);
        book = new Product("Book", "Java", new BigDecimal("50"), 100, Category.BOOKS);

        Order order1 = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 2), new CartItem(book, 1))).build();
        Order order2 = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(book, 3))).build();
        Order order3 = new Order.Builder(2L).userRole(Role.ADMIN)
                .items(Arrays.asList(new CartItem(laptop, 1))).build();
        orders = Arrays.asList(order1, order2, order3);
    }

    @Test
    public void testRevenuePerCategory() {
        Map<Category, BigDecimal> revenue = analytics.revenuePerCategory(orders);
        assertEquals(new BigDecimal("3000"), revenue.get(Category.ELECTRONICS));
        assertEquals(new BigDecimal("200"), revenue.get(Category.BOOKS));
    }

    @Test
    public void testAverageOrderValuePerUser() {
        Map<Long, Double> avg = analytics.averageOrderValuePerUser(orders);
        assertNotNull(avg.get(1L));
        assertNotNull(avg.get(2L));
    }

    @Test
    public void testOrderStatusDistribution() {
        Map<Boolean, Map<OrderStatus, Long>> dist = analytics.orderStatusDistribution(orders);
        assertEquals(Long.valueOf(3), dist.get(false).get(OrderStatus.PENDING));
        assertNull(dist.get(true).get(OrderStatus.DELIVERED));
    }

    @Test
    public void testHighValueCustomers() {
        List<Long> highValue = analytics.highValueCustomers(orders, new BigDecimal("500"));
        assertTrue(highValue.contains(1L));
        assertTrue(highValue.contains(2L));
    }

    @Test
    public void testHighValueCustomersWithHighThreshold() {
        List<Long> highValue = analytics.highValueCustomers(orders, new BigDecimal("5000"));
        assertTrue(highValue.isEmpty());
    }
}
