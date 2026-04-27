package patternexamples.behavioral.chain_of_responsibility;

/**
 * CHAIN OF RESPONSIBILITY PATTERN (GoF)
 * 
 * Intent: Pass a request along a CHAIN of handlers. Each handler decides to process
 *         the request OR pass it to the next handler in the chain.
 * 
 * When to use:
 * - Multiple handlers can process a request, and the handler isn't known in advance
 * - Request must go through a series of checks/validations
 * - You want to decouple sender from receiver
 * 
 * JDK examples:
 * - javax.servlet.Filter chain (doFilter → next.doFilter)
 * - java.util.logging.Logger (parent chain)
 * 
 * Spring:
 * - Spring Security FilterChain (authentication → authorization → CSRF → etc.)
 * - HandlerInterceptor chain (preHandle → controller → postHandle → afterCompletion)
 * - Spring Cloud Gateway filters
 */

// ========== REQUEST ==========
class OrderRequest {
    private final String orderId;
    private final double amount;
    private final String userId;
    private final boolean hasValidPayment;
    private final int itemCount;

    public OrderRequest(String orderId, double amount, String userId, boolean hasValidPayment, int itemCount) {
        this.orderId = orderId;
        this.amount = amount;
        this.userId = userId;
        this.hasValidPayment = hasValidPayment;
        this.itemCount = itemCount;
    }

    public String getOrderId() { return orderId; }
    public double getAmount() { return amount; }
    public String getUserId() { return userId; }
    public boolean hasValidPayment() { return hasValidPayment; }
    public int getItemCount() { return itemCount; }
}

// ========== ABSTRACT HANDLER ==========
abstract class OrderValidationHandler {
    private OrderValidationHandler next;

    public OrderValidationHandler setNext(OrderValidationHandler next) {
        this.next = next;
        return next; // Return next for fluent chaining
    }

    public boolean handle(OrderRequest request) {
        if (!validate(request)) {
            return false; // Validation failed — stop chain
        }
        if (next != null) {
            return next.handle(request); // Pass to next handler
        }
        return true; // End of chain — all passed
    }

    protected abstract boolean validate(OrderRequest request);
}

// ========== CONCRETE HANDLERS ==========
class AuthenticationHandler extends OrderValidationHandler {
    @Override
    protected boolean validate(OrderRequest request) {
        System.out.print("  [Auth] Checking user " + request.getUserId() + "... ");
        if (request.getUserId() == null || request.getUserId().isEmpty()) {
            System.out.println("❌ FAILED — no user ID");
            return false;
        }
        System.out.println("✓");
        return true;
    }
}

class StockValidationHandler extends OrderValidationHandler {
    @Override
    protected boolean validate(OrderRequest request) {
        System.out.print("  [Stock] Checking " + request.getItemCount() + " items... ");
        if (request.getItemCount() <= 0) {
            System.out.println("❌ FAILED — empty cart");
            return false;
        }
        System.out.println("✓");
        return true;
    }
}

class PaymentValidationHandler extends OrderValidationHandler {
    @Override
    protected boolean validate(OrderRequest request) {
        System.out.print("  [Payment] Validating payment... ");
        if (!request.hasValidPayment()) {
            System.out.println("❌ FAILED — invalid payment");
            return false;
        }
        System.out.println("✓");
        return true;
    }
}

class FraudCheckHandler extends OrderValidationHandler {
    @Override
    protected boolean validate(OrderRequest request) {
        System.out.print("  [Fraud] Checking amount ₹" + request.getAmount() + "... ");
        if (request.getAmount() > 100000) {
            System.out.println("⚠️ FLAGGED — high value order, manual review needed");
            return false;
        }
        System.out.println("✓");
        return true;
    }
}

class RateLimitHandler extends OrderValidationHandler {
    @Override
    protected boolean validate(OrderRequest request) {
        System.out.print("  [RateLimit] Checking request rate... ");
        System.out.println("✓");
        return true;
    }
}

// ========== WHAT BREAKS ==========
// 1. No handler in chain can process request → request falls through silently
//    Fix: add a default/fallback handler at the end
// 2. Circular chain → infinite loop. Ensure chain is linear
// 3. Order of handlers matters: Auth before Fraud, not after
// 4. Long chains → hard to debug which handler rejected. Add logging at each step
// 5. Performance: every request goes through ALL handlers even if first one could decide

public class ChainOfResponsibilityDemo {
    public static void main(String[] args) {
        // Build the chain: Auth → Stock → Payment → Fraud → RateLimit
        AuthenticationHandler auth = new AuthenticationHandler();
        auth.setNext(new StockValidationHandler())
            .setNext(new PaymentValidationHandler())
            .setNext(new FraudCheckHandler())
            .setNext(new RateLimitHandler());

        // Test 1: Valid order — passes all checks
        System.out.println("=== Order 1: Valid ===");
        OrderRequest valid = new OrderRequest("ORD-001", 5999, "USER_001", true, 3);
        System.out.println("Result: " + (auth.handle(valid) ? "✅ APPROVED" : "❌ REJECTED"));

        // Test 2: No user — fails at Auth
        System.out.println("\n=== Order 2: No User ===");
        OrderRequest noUser = new OrderRequest("ORD-002", 1000, "", true, 1);
        System.out.println("Result: " + (auth.handle(noUser) ? "✅ APPROVED" : "❌ REJECTED"));

        // Test 3: Invalid payment — fails at Payment
        System.out.println("\n=== Order 3: Bad Payment ===");
        OrderRequest badPayment = new OrderRequest("ORD-003", 2000, "USER_002", false, 2);
        System.out.println("Result: " + (auth.handle(badPayment) ? "✅ APPROVED" : "❌ REJECTED"));

        // Test 4: High value — flagged by Fraud
        System.out.println("\n=== Order 4: High Value ===");
        OrderRequest highValue = new OrderRequest("ORD-004", 150000, "USER_003", true, 1);
        System.out.println("Result: " + (auth.handle(highValue) ? "✅ APPROVED" : "❌ REJECTED"));
    }
}
