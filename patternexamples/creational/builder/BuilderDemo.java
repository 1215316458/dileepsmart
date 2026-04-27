package patternexamples.creational.builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BUILDER PATTERN (GoF)
 * 
 * Intent: Separate construction of a complex object from its representation,
 *         allowing the same construction process to create different representations.
 * 
 * When to use:
 * - Object has many optional parameters (telescoping constructor anti-pattern)
 * - Object must be immutable after creation
 * - Construction involves multiple steps
 * 
 * Your project: Order.java uses static inner Builder with private constructor
 * 
 * JDK examples:
 * - StringBuilder (append chain)
 * - Stream.builder()
 * - Locale.Builder, ProcessBuilder
 * - HttpClient.newBuilder() (Java 11+)
 * 
 * Spring/Production:
 * - Lombok @Builder annotation generates this pattern
 * - AWS SDK: S3Client.builder().region(...).build()
 * - Spring Security: HttpSecurity builder chain
 */

// ========== PRODUCT (immutable after construction) ==========
class Order {
    private final Long id;
    private final Long userId;
    private final List<String> items;
    private final BigDecimal totalAmount;
    private final String shippingAddress;
    private final String paymentMethod;
    private final boolean giftWrap;
    private final String couponCode;
    private final LocalDateTime createdAt;

    // PRIVATE constructor — only Builder can create Order
    private Order(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.items = Collections.unmodifiableList(builder.items); // Defensive copy
        this.totalAmount = builder.totalAmount;
        this.shippingAddress = builder.shippingAddress;
        this.paymentMethod = builder.paymentMethod;
        this.giftWrap = builder.giftWrap;
        this.couponCode = builder.couponCode;
        this.createdAt = LocalDateTime.now();
    }

    // Getters only — no setters (immutable)
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public List<String> getItems() { return items; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public String getPaymentMethod() { return paymentMethod; }
    public boolean isGiftWrap() { return giftWrap; }
    public String getCouponCode() { return couponCode; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    @Override
    public String toString() {
        return "Order{id=" + id + ", userId=" + userId + ", items=" + items +
               ", total=" + totalAmount + ", address=" + shippingAddress +
               ", payment=" + paymentMethod + ", gift=" + giftWrap +
               ", coupon=" + couponCode + ", created=" + createdAt + "}";
    }

    // ========== STATIC INNER BUILDER ==========
    public static class Builder {
        // Required fields
        private final Long id;
        private final Long userId;

        // Optional fields with defaults
        private List<String> items = new ArrayList<>();
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private String shippingAddress = "";
        private String paymentMethod = "COD";
        private boolean giftWrap = false;
        private String couponCode = null;

        // Builder constructor takes REQUIRED fields only
        public Builder(Long id, Long userId) {
            this.id = id;
            this.userId = userId;
        }

        // Fluent setters — each returns 'this' for chaining
        public Builder items(List<String> items) {
            this.items = new ArrayList<>(items);
            return this;
        }

        public Builder addItem(String item) {
            this.items.add(item);
            return this;
        }

        public Builder totalAmount(BigDecimal amount) {
            this.totalAmount = amount;
            return this;
        }

        public Builder shippingAddress(String address) {
            this.shippingAddress = address;
            return this;
        }

        public Builder paymentMethod(String method) {
            this.paymentMethod = method;
            return this;
        }

        public Builder giftWrap(boolean wrap) {
            this.giftWrap = wrap;
            return this;
        }

        public Builder couponCode(String code) {
            this.couponCode = code;
            return this;
        }

        // VALIDATION happens here — before object is created
        public Order build() {
            if (items.isEmpty()) {
                throw new IllegalStateException("Order must have at least one item");
            }
            if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalStateException("Total amount must be positive");
            }
            return new Order(this);
        }
    }
}

// ========== WHAT BREAKS ==========
// 1. Without Builder: new Order(1L, 2L, items, amount, "addr", "UPI", true, "SAVE10", now)
//    → Which boolean is giftWrap? Which string is address vs payment? → Telescoping constructor hell
// 2. Making Order mutable (public setters) → thread-safety issues, inconsistent state
// 3. Not validating in build() → invalid objects created (empty items, negative amount)
// 4. Forgetting to copy mutable fields → caller modifies list after build → breaks immutability

public class BuilderDemo {
    public static void main(String[] args) {
        // Fluent, readable construction
        Order order1 = new Order.Builder(1L, 100L)
                .addItem("Laptop")
                .addItem("Mouse")
                .totalAmount(new BigDecimal("75999.00"))
                .shippingAddress("123 Main St, Bangalore")
                .paymentMethod("UPI")
                .giftWrap(true)
                .couponCode("SAVE10")
                .build();

        System.out.println("Order 1: " + order1);

        // Minimal order — only required + minimum optional
        Order order2 = new Order.Builder(2L, 200L)
                .addItem("Book")
                .totalAmount(new BigDecimal("499.00"))
                .build();

        System.out.println("Order 2: " + order2);

        // Validation — this will throw
        try {
            Order bad = new Order.Builder(3L, 300L)
                    .totalAmount(new BigDecimal("100.00"))
                    .build(); // No items → IllegalStateException
        } catch (IllegalStateException e) {
            System.out.println("Validation caught: " + e.getMessage());
        }
    }
}
