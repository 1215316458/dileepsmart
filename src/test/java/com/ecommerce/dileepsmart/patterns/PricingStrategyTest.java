package com.ecommerce.dileepsmart.patterns;

import java.math.BigDecimal;
import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;
import org.junit.Test;
import static org.junit.Assert.*;

public class PricingStrategyTest {

    private Product createProduct(String price) {
        return new Product("Item", "desc", new BigDecimal(price), 10, Category.ELECTRONICS);
    }

    // RegularPricing tests
    @Test
    public void testRegularPricing() {
        PricingStrategy strategy = new RegularPricing();
        Product product = createProduct("100");
        BigDecimal result = strategy.calculatePrice(product, 5);
        assertEquals(new BigDecimal("500"), result);
    }

    @Test
    public void testRegularPricingSingleItem() {
        PricingStrategy strategy = new RegularPricing();
        Product product = createProduct("49.99");
        BigDecimal result = strategy.calculatePrice(product, 1);
        assertEquals(new BigDecimal("49.99"), result);
    }

    // BulkPricing tests
    @Test
    public void testBulkPricingAboveThreshold() {
        PricingStrategy strategy = new BulkPricing();
        Product product = createProduct("100");
        BigDecimal result = strategy.calculatePrice(product, 15);
        // 15 * 0.9 = 13.5, 100 * 13.5 = 1350
        assertEquals(new BigDecimal("1350.0"), result);
    }

    @Test
    public void testBulkPricingAtThreshold() {
        PricingStrategy strategy = new BulkPricing();
        Product product = createProduct("100");
        BigDecimal result = strategy.calculatePrice(product, 10);
        // 10 is not > 10, so no discount
        assertEquals(new BigDecimal("1000"), result);
    }

    @Test
    public void testBulkPricingBelowThreshold() {
        PricingStrategy strategy = new BulkPricing();
        Product product = createProduct("100");
        BigDecimal result = strategy.calculatePrice(product, 5);
        assertEquals(new BigDecimal("500"), result);
    }

    // PremiumUserPricing tests
    @Test
    public void testPremiumUserPricing() {
        PricingStrategy strategy = new PremiumUserPricing();
        Product product = createProduct("100");
        BigDecimal result = strategy.calculatePrice(product, 5);
        // 5 * 0.95 = 4.75, 100 * 4.75 = 475
        assertEquals(new BigDecimal("475.00"), result);
    }

    @Test
    public void testPremiumUserPricingSingleItem() {
        PricingStrategy strategy = new PremiumUserPricing();
        Product product = createProduct("200");
        BigDecimal result = strategy.calculatePrice(product, 1);
        // 1 * 0.95 = 0.95, 200 * 0.95 = 190
        assertEquals(new BigDecimal("190.00"), result);
    }

    // PricingContext tests
    @Test
    public void testPricingContextWithRegular() {
        PricingContext context = new PricingContext(new RegularPricing());
        Product product = createProduct("100");
        assertEquals(new BigDecimal("500"), context.calculatePrice(product, 5));
    }

    @Test
    public void testPricingContextSwapStrategy() {
        PricingContext context = new PricingContext(new RegularPricing());
        Product product = createProduct("100");
        assertEquals(new BigDecimal("500"), context.calculatePrice(product, 5));

        context.setPricingStrategy(new PremiumUserPricing());
        assertEquals(new BigDecimal("475.00"), context.calculatePrice(product, 5));
    }
}
