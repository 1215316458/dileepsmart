package com.ecommerce.dileepsmart.patterns;

import com.ecommerce.dileepsmart.models.Product;

import java.math.BigDecimal;

public class PricingContext {
    private PricingStrategy pricingStrategy;

    public PricingContext(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public BigDecimal calculatePrice(Product product, int quantity) {
        return pricingStrategy.calculatePrice(product, quantity);
    }

}
