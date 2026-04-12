package com.ecommerce.dileepsmart.analytics;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Order;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProductAnalyticsTest {

    private ProductAnalytics analytics;
    private List<Product> products;
    private List<Order> orders;
    private Product laptop, book, shirt;

    @Before
    public void setUp() {
        analytics = new ProductAnalytics();
        laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 10, Category.ELECTRONICS);
        book = new Product("Book", "Java", new BigDecimal("50"), 100, Category.BOOKS);
        shirt = new Product("Shirt", "Cotton", new BigDecimal("25"), 50, Category.CLOTHING);
        products = Arrays.asList(laptop, book, shirt);

        Order order1 = new Order.Builder(1L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 2), new CartItem(book, 1))).build();
        Order order2 = new Order.Builder(2L).userRole(Role.CUSTOMER)
                .items(Arrays.asList(new CartItem(laptop, 1))).build();
        orders = Arrays.asList(order1, order2);
    }

    @Test
    public void testTopNProductsBySales() {
        Map<Long, Integer> top = analytics.topNProductsBySales(orders, 2);
        assertEquals(2, top.size());
        assertEquals(Integer.valueOf(3), top.get(laptop.getId()));
    }

    @Test
    public void testProductsNeverOrdered() {
        List<Product> never = analytics.productsNeverOrdered(products, orders);
        assertEquals(1, never.size());
        assertEquals("Shirt", never.get(0).getName());
    }

    @Test
    public void testCategoryDistribution() {
        Map<Category, Long> dist = analytics.categoryDistribution(products);
        assertEquals(Long.valueOf(1), dist.get(Category.ELECTRONICS));
        assertEquals(Long.valueOf(1), dist.get(Category.BOOKS));
        assertEquals(Long.valueOf(1), dist.get(Category.CLOTHING));
    }

    @Test
    public void testPriceHistogram() {
        Map<String, Long> hist = analytics.priceHistogram(products);
        assertEquals(Long.valueOf(2), hist.get("$0-50"));
        assertEquals(Long.valueOf(1), hist.get("$500+"));
    }
}
