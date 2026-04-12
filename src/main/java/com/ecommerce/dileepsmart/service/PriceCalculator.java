package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;
import java.util.function.BiFunction;

import com.ecommerce.dileepsmart.models.Product;

public class PriceCalculator {
    public static BiFunction<Product, Integer, BigDecimal> calculator() {
        return (product, quantity) -> product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
