package com.ecommerce.dileepsmart.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.exceptions.InvalidOrderStateException;
import com.ecommerce.dileepsmart.util.IdGenerator;

public class Order extends BaseEntity<Long> {
    private Long userId;
    private List<CartItem> items;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String shippingAddress;

    // Private constructor — forces usage of Builder
    private Order(Builder builder) {
        this.setId(IdGenerator.getInstance().nextId());
        this.userId = builder.userId;
        this.items = builder.items;
        this.shippingAddress = builder.shippingAddress;
        this.status = OrderStatus.PENDING;
        this.totalAmount = calculateTotal();
    }

    private BigDecimal calculateTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public void transitionTo(OrderStatus next) {
        if (!this.status.canTransitionTo(next)) {
            throw new InvalidOrderStateException(
                "Cannot transition from " + this.status + " to " + next
            );
        }
        this.status = next;
        this.setUpdatedAt(java.time.LocalDateTime.now());
    }

    public Long getUserId() { return userId; }
    public List<CartItem> getItems() { return items; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public String getShippingAddress() { return shippingAddress; }

    // Builder — inner static class
    public static class Builder {
        private Long userId;
        private List<CartItem> items = new ArrayList<>();
        private String shippingAddress;

        // userId is required, so it goes in the constructor
        public Builder(Long userId) {
            this.userId = userId;
        }

        public Builder items(List<CartItem> items) {
            this.items = items;
            return this;
        }

        public Builder shippingAddress(String shippingAddress) {
            this.shippingAddress = shippingAddress;
            return this;
        }

        public Order build() {
            return new Order(this);
        }
    }
}
