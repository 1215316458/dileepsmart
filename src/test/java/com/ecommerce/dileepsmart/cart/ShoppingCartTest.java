package com.ecommerce.dileepsmart.cart;

import java.math.BigDecimal;
import java.util.List;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.CartItem;
import com.ecommerce.dileepsmart.models.Product;
import com.ecommerce.dileepsmart.patterns.BulkPricing;
import com.ecommerce.dileepsmart.patterns.PremiumUserPricing;
import com.ecommerce.dileepsmart.patterns.RegularPricing;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShoppingCartTest {

    private ShoppingCart cart;
    private Product laptop;
    private Product book;

    @Before
    public void setUp() {
        cart = new ShoppingCart();
        laptop = new Product("Laptop", "Gaming", new BigDecimal("1000"), 10, Category.ELECTRONICS);
        book = new Product("Book", "Java", new BigDecimal("50"), 100, Category.BOOKS);
    }

    @Test
    public void testAddItem() {
        cart.addItem(laptop, 1);
        assertEquals(1, cart.getItems().size());
    }

    @Test
    public void testAddSameItemMergesQuantity() {
        cart.addItem(laptop, 2);
        cart.addItem(laptop, 3);
        List<CartItem> items = cart.getItems();
        assertEquals(1, items.size());
        assertEquals(5, items.get(0).getQuantity());
    }

    @Test
    public void testAddMultipleProducts() {
        cart.addItem(laptop, 1);
        cart.addItem(book, 2);
        assertEquals(2, cart.getItems().size());
    }

    @Test
    public void testRemoveItem() {
        cart.addItem(laptop, 1);
        cart.removeItem(laptop.getId());
        assertEquals(0, cart.getItems().size());
    }

    @Test
    public void testRemoveNonExistentItem() {
        cart.removeItem(999L);
        assertEquals(0, cart.getItems().size());
    }

    @Test
    public void testUpdateQuantity() {
        cart.addItem(laptop, 2);
        cart.updateQuantity(laptop.getId(), 5);
        assertEquals(5, cart.getItems().get(0).getQuantity());
    }

    @Test
    public void testUpdateQuantityToZeroRemovesItem() {
        cart.addItem(laptop, 2);
        cart.updateQuantity(laptop.getId(), 0);
        assertEquals(0, cart.getItems().size());
    }

    @Test
    public void testUpdateQuantityNegativeRemovesItem() {
        cart.addItem(laptop, 2);
        cart.updateQuantity(laptop.getId(), -1);
        assertEquals(0, cart.getItems().size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testGetItemsReturnsUnmodifiableList() {
        cart.addItem(laptop, 1);
        cart.getItems().add(new CartItem(book, 1));
    }

    @Test
    public void testClear() {
        cart.addItem(laptop, 1);
        cart.addItem(book, 2);
        cart.clear();
        assertEquals(0, cart.getItems().size());
    }

    @Test
    public void testGetTotalAmountRegularPricing() {
        cart.addItem(laptop, 2);
        cart.addItem(book, 3);
        // Laptop: 1000 * 2 = 2000, Book: 50 * 3 = 150, Total = 2150
        BigDecimal total = cart.getTotalAmount(new RegularPricing());
        assertEquals(new BigDecimal("2150"), total);
    }

    @Test
    public void testGetTotalAmountBulkPricing() {
        cart.addItem(laptop, 15);
        // 15 > 10, so 10% off: 1000 * (15 * 0.9) = 1000 * 13.5 = 13500
        BigDecimal total = cart.getTotalAmount(new BulkPricing());
        assertEquals(new BigDecimal("13500.0"), total);
    }

    @Test
    public void testGetTotalAmountPremiumPricing() {
        cart.addItem(laptop, 2);
        // 5% off: 1000 * (2 * 0.95) = 1000 * 1.9 = 1900
        BigDecimal total = cart.getTotalAmount(new PremiumUserPricing());
        assertEquals(new BigDecimal("1900.0"), total);
    }

    @Test
    public void testGetTotalAmountEmptyCart() {
        BigDecimal total = cart.getTotalAmount(new RegularPricing());
        assertEquals(BigDecimal.ZERO, total);
    }
}
