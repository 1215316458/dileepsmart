package com.ecommerce.dileepsmart.service;

import java.util.function.Function;

import com.ecommerce.dileepsmart.dto.ProductDTO;
import com.ecommerce.dileepsmart.models.Product;

public class ProductTransformer {

    public static Function<Product, ProductDTO> toSummary() {
        return product -> new ProductDTO(
           product.getId(),
           product.getName(),
           null,
           product.getPrice(),
           0,
           null
        );
    }

    public static Function<Product, ProductDTO> toDetailed() {
        return product -> new ProductDTO(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getStock(),
            product.getCategory().name()
        );
    }

    public static Function<Product, ProductDTO> toCatalogEntry() {
        return product -> new ProductDTO(
            null,
            product.getName(),
            null,
            product.getPrice(),
            0,
            product.getCategory().name()
        );
    }
}
