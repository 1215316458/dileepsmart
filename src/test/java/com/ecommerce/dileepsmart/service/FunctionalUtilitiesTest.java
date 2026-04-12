package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Test;
import static org.junit.Assert.*;

public class FunctionalUtilitiesTest {

    @Test
    public void testOrderFactoryCreatesOrder() {
        Order order = OrderFactory.createOrder().get();
        assertNotNull(order);
        assertNotNull(order.getId());
    }

    @Test
    public void testOrderFactoryCreatesDifferentOrders() {
        Order o1 = OrderFactory.createOrder().get();
        Order o2 = OrderFactory.createOrder().get();
        assertNotEquals(o1.getId(), o2.getId());
    }

    @Test
    public void testPriceCalculator() {
        Product product = new Product("Laptop", "Gaming", new BigDecimal("100"), 10, Category.ELECTRONICS);
        BigDecimal result = PriceCalculator.calculator().apply(product, 5);
        assertEquals(new BigDecimal("500"), result);
    }

    @Test
    public void testPriceCalculatorSingleItem() {
        Product product = new Product("Book", "Java", new BigDecimal("49.99"), 100, Category.BOOKS);
        BigDecimal result = PriceCalculator.calculator().apply(product, 1);
        assertEquals(new BigDecimal("49.99"), result);
    }
}
