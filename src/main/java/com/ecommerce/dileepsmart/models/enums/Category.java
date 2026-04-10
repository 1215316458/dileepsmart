package com.ecommerce.dileepsmart.models.enums;

import java.util.Optional;

public enum Category {
    ELECTRONICS("electronics category", 10.2),
    CLOTHING("fashion category", 15.6),
    BOOKS("kindle category", 5.4),
    FOOD("Eat and dine category", 18.2);

    private final String displayName;
    private final double taxRate;

    Category(String displayName, double taxRate) {
        this.displayName = displayName;
        this.taxRate = taxRate;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public double getTaxRate() {
        return this.taxRate;
    }

    public static Optional<Category> fromString(String name) {
        for (Category category : values()) {
            if (category.name().equalsIgnoreCase(name)) {
                return Optional.of(category);
            }
        }
        return Optional.empty();
    }
}
