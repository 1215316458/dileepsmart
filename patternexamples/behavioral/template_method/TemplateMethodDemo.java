package patternexamples.behavioral.template_method;

/**
 * TEMPLATE METHOD PATTERN (GoF)
 * 
 * Intent: Define the SKELETON of an algorithm in a parent class, letting subclasses
 *         override specific STEPS without changing the algorithm's structure.
 *         Parent controls the "what" and "when", subclass controls the "how".
 * 
 * Your project: InMemoryRepository (abstract class with concrete findById, save + abstract methods)
 * 
 * When to use:
 * - Multiple classes share the same algorithm structure but differ in specific steps
 * - You want to enforce a sequence of steps (validation → process → notify)
 * - "Don't call us, we'll call you" — Hollywood Principle
 * 
 * JDK examples:
 * - java.util.AbstractList — subclass implements get(index) and size()
 * - java.io.InputStream — read(byte[]) calls abstract read()
 * - javax.servlet.http.HttpServlet — service() calls doGet()/doPost()
 * 
 * Spring:
 * - JdbcTemplate — template for JDBC operations (connection, statement, result handling)
 * - RestTemplate — template for HTTP operations
 * - AbstractController in Spring MVC
 */

// ========== ABSTRACT CLASS (template) ==========
abstract class OrderProcessor {

    // TEMPLATE METHOD — defines the algorithm skeleton. Final = subclass can't change order
    public final void processOrder(String orderId) {
        System.out.println("=== Processing Order: " + orderId + " ===");
        validateOrder(orderId);
        calculateTotal(orderId);
        processPayment(orderId);     // Abstract — subclass decides HOW
        if (requiresShipping()) {    // Hook method — subclass can override
            arrangeShipping(orderId); // Abstract — subclass decides HOW
        }
        sendConfirmation(orderId);   // Abstract — subclass decides HOW
        System.out.println("=== Order " + orderId + " Complete ===\n");
    }

    // Concrete step — same for all subclasses
    private void validateOrder(String orderId) {
        System.out.println("  1. Validating order " + orderId + "... ✓");
    }

    // Concrete step — same for all
    private void calculateTotal(String orderId) {
        System.out.println("  2. Calculating total... ✓");
    }

    // ABSTRACT STEPS — subclass MUST implement
    protected abstract void processPayment(String orderId);
    protected abstract void arrangeShipping(String orderId);
    protected abstract void sendConfirmation(String orderId);

    // HOOK METHOD — default behavior, subclass CAN override (but doesn't have to)
    protected boolean requiresShipping() {
        return true; // Default: physical products need shipping
    }
}

// ========== CONCRETE IMPLEMENTATIONS ==========
class PhysicalOrderProcessor extends OrderProcessor {
    @Override
    protected void processPayment(String orderId) {
        System.out.println("  3. [Physical] Processing credit card payment...");
    }

    @Override
    protected void arrangeShipping(String orderId) {
        System.out.println("  4. [Physical] Arranging courier delivery (3-5 days)...");
    }

    @Override
    protected void sendConfirmation(String orderId) {
        System.out.println("  5. [Physical] Sending email with tracking number...");
    }
    // requiresShipping() → default true (physical needs shipping)
}

class DigitalOrderProcessor extends OrderProcessor {
    @Override
    protected void processPayment(String orderId) {
        System.out.println("  3. [Digital] Processing UPI payment...");
    }

    @Override
    protected void arrangeShipping(String orderId) {
        // Won't be called because requiresShipping() returns false
        System.out.println("  4. [Digital] This should NOT appear!");
    }

    @Override
    protected void sendConfirmation(String orderId) {
        System.out.println("  4. [Digital] Sending download link via email...");
    }

    @Override
    protected boolean requiresShipping() {
        return false; // Digital products don't need shipping — HOOK overridden
    }
}

class SubscriptionOrderProcessor extends OrderProcessor {
    @Override
    protected void processPayment(String orderId) {
        System.out.println("  3. [Subscription] Setting up recurring payment...");
    }

    @Override
    protected void arrangeShipping(String orderId) {
        System.out.println("  4. [Subscription] No physical shipping needed");
    }

    @Override
    protected void sendConfirmation(String orderId) {
        System.out.println("  5. [Subscription] Sending welcome email + account activation...");
    }

    @Override
    protected boolean requiresShipping() {
        return false;
    }
}

// ========== WHAT BREAKS ==========
// 1. Template method NOT final → subclass overrides it → breaks algorithm structure
// 2. Too many abstract methods → subclass becomes complex, hard to implement correctly
// 3. Template Method uses inheritance (tight coupling). Strategy uses composition (loose coupling)
//    Prefer Strategy when algorithms are completely different; Template when structure is same
// 4. Hook methods with poor defaults → subclass forgets to override → silent wrong behavior

public class TemplateMethodDemo {
    public static void main(String[] args) {
        OrderProcessor physical = new PhysicalOrderProcessor();
        physical.processOrder("ORD-001");

        OrderProcessor digital = new DigitalOrderProcessor();
        digital.processOrder("ORD-002");

        OrderProcessor subscription = new SubscriptionOrderProcessor();
        subscription.processOrder("ORD-003");
    }
}
