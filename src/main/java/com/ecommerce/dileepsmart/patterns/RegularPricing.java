package com.ecommerce.dileepsmart.patterns;

import com.ecommerce.dileepsmart.models.Product;
import java.math.BigDecimal;

public class RegularPricing implements PricingStrategy {

    @Override
    public BigDecimal calculatePrice(Product product, int quantity) {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
