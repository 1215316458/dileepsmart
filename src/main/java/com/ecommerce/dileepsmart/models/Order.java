package com.ecommerce.dileepsmart.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import com.ecommerce.dileepsmart.enums.OrderStatus;
import com.ecommerce.dileepsmart.enums.Role;
import com.ecommerce.dileepsmart.exceptions.InvalidOrderStateException;
import com.ecommerce.dileepsmart.util.IdGenerator;

public class Order extends BaseEntity<Long> {
    private Long userId;
    private Role userRole;
    private List<CartItem> items;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String shippingAddress;

    private Order(Builder builder) {
        this.setId(IdGenerator.getInstance().nextId());
        this.userId = builder.userId;
        this.userRole = builder.userRole;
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
    public Role getUserRole() { return userRole; }
    public List<CartItem> getItems() { return items; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public OrderStatus getStatus() { return status; }
    public String getShippingAddress() { return shippingAddress; }

    public static class Builder {
        private Long userId;
        private Role userRole = Role.CUSTOMER;
        private List<CartItem> items = new ArrayList<>();
        private String shippingAddress;

        public Builder(Long userId) {
            this.userId = userId;
        }

        public Builder userRole(Role userRole) {
            this.userRole = userRole;
            return this;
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
