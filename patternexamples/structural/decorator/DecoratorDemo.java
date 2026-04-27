package patternexamples.structural.decorator;

import java.math.BigDecimal;

/**
 * DECORATOR PATTERN (GoF)
 * 
 * Intent: Attach additional responsibilities to an object DYNAMICALLY.
 *         Wraps the original object, delegates to it, and adds behavior before/after.
 *         Alternative to subclassing for extending functionality.
 * 
 * When to use:
 * - Adding features without modifying existing class (logging, caching, validation)
 * - Combining behaviors dynamically (gift wrap + express shipping + insurance)
 * - Java I/O streams are the classic example
 * 
 * JDK examples:
 * - BufferedInputStream(new FileInputStream("file")) — adds buffering
 * - Collections.unmodifiableList(list) — adds immutability
 * - Collections.synchronizedList(list) — adds thread safety
 * 
 * Spring:
 * - HandlerInterceptor decorates controller handling
 * - @Transactional proxy decorates bean methods
 * - BeanPostProcessor can decorate beans
 */

// ========== COMPONENT INTERFACE ==========
interface OrderPricing {
    BigDecimal calculateTotal();
    String getDescription();
}

// ========== CONCRETE COMPONENT (base) ==========
class BasicOrder implements OrderPricing {
    private final BigDecimal basePrice;

    public BasicOrder(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    @Override
    public BigDecimal calculateTotal() { return basePrice; }

    @Override
    public String getDescription() { return "Base order ₹" + basePrice; }
}

// ========== ABSTRACT DECORATOR ==========
abstract class OrderDecorator implements OrderPricing {
    protected final OrderPricing wrapped; // Holds reference to wrapped component

    public OrderDecorator(OrderPricing wrapped) {
        this.wrapped = wrapped;
    }
}

// ========== CONCRETE DECORATORS ==========
class GiftWrapDecorator extends OrderDecorator {
    private static final BigDecimal GIFT_WRAP_COST = new BigDecimal("49.00");

    public GiftWrapDecorator(OrderPricing wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal calculateTotal() {
        return wrapped.calculateTotal().add(GIFT_WRAP_COST);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Gift Wrap ₹" + GIFT_WRAP_COST;
    }
}

class ExpressShippingDecorator extends OrderDecorator {
    private static final BigDecimal EXPRESS_COST = new BigDecimal("199.00");

    public ExpressShippingDecorator(OrderPricing wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal calculateTotal() {
        return wrapped.calculateTotal().add(EXPRESS_COST);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Express Shipping ₹" + EXPRESS_COST;
    }
}

class InsuranceDecorator extends OrderDecorator {
    // Insurance = 2% of current total
    @Override
    public BigDecimal calculateTotal() {
        BigDecimal subtotal = wrapped.calculateTotal();
        BigDecimal insurance = subtotal.multiply(new BigDecimal("0.02"));
        return subtotal.add(insurance);
    }

    public InsuranceDecorator(OrderPricing wrapped) {
        super(wrapped);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " + Insurance (2%)";
    }
}

class DiscountDecorator extends OrderDecorator {
    private final int discountPercent;

    public DiscountDecorator(OrderPricing wrapped, int discountPercent) {
        super(wrapped);
        this.discountPercent = discountPercent;
    }

    @Override
    public BigDecimal calculateTotal() {
        BigDecimal subtotal = wrapped.calculateTotal();
        BigDecimal discount = subtotal.multiply(new BigDecimal(discountPercent)).divide(new BigDecimal("100"));
        return subtotal.subtract(discount);
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + " - Discount " + discountPercent + "%";
    }
}

// ========== WHAT BREAKS ==========
// 1. Order of decoration matters! Discount THEN insurance ≠ Insurance THEN discount
// 2. Without decorator: GiftWrapExpressInsuranceOrder, GiftWrapExpressOrder, GiftWrapInsuranceOrder...
//    2^N combinations → class explosion
// 3. Decorator must implement SAME interface as component — if interface is large, lots of delegation boilerplate
// 4. Identity check fails: decorated != original (different objects). Use equals() not ==

public class DecoratorDemo {
    public static void main(String[] args) {
        // Base order
        OrderPricing order = new BasicOrder(new BigDecimal("5000.00"));
        System.out.println(order.getDescription());
        System.out.println("Total: ₹" + order.calculateTotal());

        // Add gift wrap
        order = new GiftWrapDecorator(order);
        System.out.println("\n" + order.getDescription());
        System.out.println("Total: ₹" + order.calculateTotal());

        // Add express shipping
        order = new ExpressShippingDecorator(order);
        System.out.println("\n" + order.getDescription());
        System.out.println("Total: ₹" + order.calculateTotal());

        // Add insurance (2% of current total)
        order = new InsuranceDecorator(order);
        System.out.println("\n" + order.getDescription());
        System.out.println("Total: ₹" + order.calculateTotal());

        // Apply 10% discount on everything
        order = new DiscountDecorator(order, 10);
        System.out.println("\n" + order.getDescription());
        System.out.println("Total: ₹" + order.calculateTotal());

        // Java I/O equivalent:
        // new BufferedReader(new InputStreamReader(new FileInputStream("file.txt")))
        // Each layer decorates the previous one
    }
}
