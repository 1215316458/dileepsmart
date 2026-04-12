package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.exceptions.ProductNotFoundException;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionalExamplesTest {

    private OptionalExamples examples;
    private List<Product> products;
    private List<Order> orders;
    private Product laptop, book, shirt;

    @Before
    public void setUp() {
        examples = new OptionalExamples();
        laptop = new Product("Laptop", "Gaming", new BigDecimal("999"), 10, Category.ELECTRONICS);
        book = new Product("Book", "Java", new BigDecimal("49"), 100, Category.BOOKS);
        shirt = new Product("Shirt", "Cotton", new BigDecimal("25"), 50, Category.CLOTHING);
        products = Arrays.asList(laptop, book, shirt);

        Order order1 = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 2))).build();
        Order order2 = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(book, 1))).build();
        orders = Arrays.asList(order1, order2);
    }

    @Test
    public void testFindCheapestInCategory() {
        Optional<Product> cheapest = examples.findCheapestInCategory(products, Category.ELECTRONICS);
        assertTrue(cheapest.isPresent());
        assertEquals("Laptop", cheapest.get().getName());
    }

    @Test
    public void testFindCheapestInCategoryEmpty() {
        Optional<Product> cheapest = examples.findCheapestInCategory(products, Category.FOOD);
        assertFalse(cheapest.isPresent());
    }

    @Test
    public void testGetOrderWithHighestValue() {
        Optional<Order> highest = examples.getOrderWithHighestValue(orders, 1L);
        assertTrue(highest.isPresent());
        assertEquals(new BigDecimal("1998"), highest.get().getTotalAmount());
    }

    @Test
    public void testGetOrderWithHighestValueNoOrders() {
        Optional<Order> highest = examples.getOrderWithHighestValue(orders, 999L);
        assertFalse(highest.isPresent());
    }

    @Test
    public void testGetProductPriceIfUnderLimit() {
        BigDecimal price = examples.getProductPriceIfUnderLimit(products, book.getId(), new BigDecimal("100"));
        assertEquals(new BigDecimal("49"), price);
    }

    @Test(expected = ProductNotFoundException.class)
    public void testGetProductPriceIfOverLimit() {
        examples.getProductPriceIfUnderLimit(products, laptop.getId(), new BigDecimal("500"));
    }

    @Test(expected = ProductNotFoundException.class)
    public void testGetProductPriceIfNotFound() {
        examples.getProductPriceIfUnderLimit(products, 999L, new BigDecimal("1000"));
    }

    @Test
    public void testGetProductNameOrDefault() {
        String name = examples.getProductNameOrDefault(products, laptop.getId(), "Unknown");
        assertEquals("Laptop", name);
    }

    @Test
    public void testGetProductNameOrDefaultNotFound() {
        String name = examples.getProductNameOrDefault(products, 999L, "Unknown");
        assertEquals("Unknown", name);
    }

    @Test
    public void testGetCheapestPriceInCategory() {
        Optional<BigDecimal> price = examples.getCheapestPriceInCategory(products, Category.BOOKS);
        assertTrue(price.isPresent());
        assertEquals(new BigDecimal("49"), price.get());
    }
}
