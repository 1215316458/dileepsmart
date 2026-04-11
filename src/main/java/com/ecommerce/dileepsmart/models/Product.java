package com.ecommerce.dileepsmart.models;

import java.math.BigDecimal;
import java.util.Comparator;
import com.ecommerce.dileepsmart.enums.Category;
import com.ecommerce.dileepsmart.util.IdGenerator;

public class Product extends BaseEntity<Long> implements Comparable<Product> {
    private String name;
    private String description;
    private BigDecimal price;
    private int stock;
    private Category category;

    // Static Comparators — external orderings for different sort needs
    public static final Comparator<Product> BY_PRICE = Comparator.comparing(Product::getPrice);
    public static final Comparator<Product> BY_STOCK = Comparator.comparingInt(Product::getStock);
    public static final Comparator<Product> BY_CREATED_DATE = Comparator.comparing(Product::getCreatedAt);

    public Product(String name, String description, BigDecimal price, int stock, Category category) {
        this.setId(IdGenerator.getInstance().nextId());
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    // Natural ordering — by name alphabetically
    @Override
    public int compareTo(Product other) {
        return this.name.compareTo(other.name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }
}
