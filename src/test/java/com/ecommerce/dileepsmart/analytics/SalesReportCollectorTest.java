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
import org.junit.Test;
import static org.junit.Assert.*;

public class SalesReportCollectorTest {

    @Test
    public void testCollectOrders() {
        Product laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 10, Category.ELECTRONICS);
        Product book = new Product("Book", "Java", new BigDecimal("50"), 100, Category.BOOKS);

        Order order1 = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 2), new CartItem(book, 1))).build();
        Order order2 = new Order.Builder(2L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(book, 3))).build();

        SalesReport report = Arrays.asList(order1, order2).stream()
                .collect(new SalesReportCollector());

        assertEquals(2, report.getOrderCount());
        assertEquals(new BigDecimal("2200"), report.getTotalRevenue());
        assertEquals(new BigDecimal("1100.00"), report.getAverageOrderValue());
        assertEquals(Integer.valueOf(2), report.getTopProducts().get(laptop.getId()));
        assertEquals(Integer.valueOf(4), report.getTopProducts().get(book.getId()));
    }

    @Test
    public void testCollectEmptyOrders() {
        SalesReport report = Collections.<Order>emptyList().stream()
                .collect(new SalesReportCollector());

        assertEquals(0, report.getOrderCount());
        assertEquals(BigDecimal.ZERO, report.getTotalRevenue());
        assertEquals(BigDecimal.ZERO, report.getAverageOrderValue());
        assertTrue(report.getTopProducts().isEmpty());
    }

    @Test
    public void testCollectSingleOrder() {
        Product laptop = new Product("Laptop", "Gaming", new BigDecimal("500"), 10, Category.ELECTRONICS);
        Order order = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 3))).build();

        SalesReport report = Arrays.asList(order).stream()
                .collect(new SalesReportCollector());

        assertEquals(1, report.getOrderCount());
        assertEquals(new BigDecimal("1500"), report.getTotalRevenue());
        assertEquals(new BigDecimal("1500.00"), report.getAverageOrderValue());
    }
}
