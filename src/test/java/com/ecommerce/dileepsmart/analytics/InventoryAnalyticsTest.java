package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class InventoryAnalyticsTest {

    private InventoryAnalytics analytics;
    private List<Product> products;
    private Product laptop, book, shirt;

    @Before
    public void setUp() {
        analytics = new InventoryAnalytics();
        laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 5, Category.ELECTRONICS);
        book = new Product("Book", "Java", new BigDecimal("50"), 100, Category.BOOKS);
        shirt = new Product("Shirt", "Cotton", new BigDecimal("25"), 3, Category.CLOTHING);
        products = Arrays.asList(laptop, book, shirt);
    }

    @Test
    public void testLowStockAlerts() {
        List<Product> alerts = analytics.lowStockAlerts(products, 10);
        assertEquals(2, alerts.size());
        assertEquals("Shirt", alerts.get(0).getName());
        assertEquals("Laptop", alerts.get(1).getName());
    }

    @Test
    public void testLowStockAlertsNone() {
        List<Product> alerts = analytics.lowStockAlerts(products, 1);
        assertEquals(0, alerts.size());
    }

    @Test
    public void testTotalInventoryValue() {
        BigDecimal total = analytics.totalInventoryValue(products);
        // Laptop: 1000*5=5000, Book: 50*100=5000, Shirt: 25*3=75
        assertEquals(new BigDecimal("10075"), total);
    }

    @Test
    public void testDeadStock() {
        Order order = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 1))).build();
        List<Order> orders = Arrays.asList(order);

        List<Product> dead = analytics.deadStock(products, orders);
        assertEquals(2, dead.size());
    }

    @Test
    public void testDeadStockNoOrders() {
        List<Product> dead = analytics.deadStock(products, Collections.emptyList());
        assertEquals(3, dead.size());
    }
}
