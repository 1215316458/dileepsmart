package com.ecommerce.dileepsmart.patterns;

import java.math.BigDecimal;

import com.ecommerce.dileepsmart.models.Product;

public class PremiumUserPricing implements PricingStrategy{

	@Override
	public BigDecimal calculatePrice(Product product, int quantity) {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity * 0.95));
	}

}
