package com.ecommerce.dileepsmart.patterns;

import java.math.BigDecimal;

import com.ecommerce.dileepsmart.models.Product;

public class BulkPricing implements PricingStrategy {

    @Override
    public BigDecimal calculatePrice(Product product, int quantity) {
        if (quantity > 10) {
            return product.getPrice().multiply(BigDecimal.valueOf(quantity * 0.9));
        }
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
