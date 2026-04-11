package com.ecommerce.dileepsmart.patterns;

import java.math.BigDecimal;

import com.ecommerce.dileepsmart.models.Product;

public interface PricingStrategy {
    BigDecimal calculatePrice(Product product, int quantity);
}
