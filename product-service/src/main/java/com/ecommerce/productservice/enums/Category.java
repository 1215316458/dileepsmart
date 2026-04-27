package com.ecommerce.productservice.enums;

public enum Category {
    ELECTRONICS("Electronics", 0.18),
    CLOTHING("Clothing", 0.12),
    BOOKS("Books", 0.05),
    HOME("Home & Kitchen", 0.12),
    SPORTS("Sports", 0.18);

    private final String displayName;
    private final double taxRate;

    Category(String displayName, double taxRate) {
        this.displayName = displayName;
        this.taxRate = taxRate;
    }

    public String getDisplayName() { return displayName; }
    public double getTaxRate() { return taxRate; }
}
