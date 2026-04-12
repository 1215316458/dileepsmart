package com.ecommerce.dileepsmart.service;

import java.math.BigDecimal;
import java.util.function.Predicate;

import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.models.Product;

public class ProductFilter {
    public static Predicate<Product> byCategory(Category category) {
        return product -> product.getCategory().equals(category);
    }

    public static Predicate<Product> byPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return product -> product.getPrice().compareTo(minPrice) >= 0 &&
                product.getPrice().compareTo(maxPrice) <= 0;
    } 

    public static Predicate<Product> byInStock() {
        return product -> product.getStock() > 0;
    }

    public static Predicate<Product> byNameContains(String keyword) {
        return product -> product.getName().toLowerCase().contains(keyword.toLowerCase());
    }

}
