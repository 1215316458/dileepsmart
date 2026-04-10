package com.ecommerce.dileepsmart.models.enums;

import java.util.EnumSet;
import java.util.Set;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    private Set<OrderStatus> allowedTransitions;

    // Static block because enum constants are created before you can reference them
    // e.g., PENDING can't reference CONFIRMED in its constructor since CONFIRMED doesn't exist yet
    static {
        PENDING.allowedTransitions = EnumSet.of(CONFIRMED, CANCELLED);
        CONFIRMED.allowedTransitions = EnumSet.of(PROCESSING, CANCELLED);
        PROCESSING.allowedTransitions = EnumSet.of(SHIPPED, CANCELLED);
        SHIPPED.allowedTransitions = EnumSet.of(DELIVERED);
        DELIVERED.allowedTransitions = EnumSet.noneOf(OrderStatus.class);
        CANCELLED.allowedTransitions = EnumSet.noneOf(OrderStatus.class);
    }

    public boolean canTransitionTo(OrderStatus next) {
        return allowedTransitions.contains(next);
    }
}
