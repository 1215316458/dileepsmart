package patternexamples.behavioral.strategy;

import java.math.BigDecimal;

/**
 * STRATEGY PATTERN (GoF)
 * 
 * Intent: Define a family of algorithms, encapsulate each one, and make them INTERCHANGEABLE.
 *         Client selects algorithm at runtime without changing the context class.
 * 
 * Your project: PricingStrategy interface + RegularPricing, PremiumUserPricing, BulkPricing
 *               PricingContext holds the strategy and delegates to it.
 * 
 * When to use:
 * - Multiple algorithms for the same task (sorting, pricing, validation, compression)
 * - Eliminate if/else or switch for algorithm selection
 * - Algorithm needs to be swapped at runtime
 * 
 * JDK examples:
 * - Comparator<T> — sorting strategy passed to Collections.sort()
 * - java.util.zip — Deflater strategy (BEST_SPEED, BEST_COMPRESSION)
 * 
 * Spring:
 * - AuthenticationStrategy in Spring Security
 * - ResourceLoader strategies (ClassPathResource, FileSystemResource, UrlResource)
 */

// ========== STRATEGY INTERFACE ==========
interface PricingStrategy {
    BigDecimal calculatePrice(BigDecimal basePrice, int quantity);
    String getName();
}

// ========== CONCRETE STRATEGIES ==========
class RegularPricing implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(BigDecimal basePrice, int quantity) {
        return basePrice.multiply(BigDecimal.valueOf(quantity));
    }
    @Override
    public String getName() { return "Regular"; }
}

class PremiumUserPricing implements PricingStrategy {
    private static final BigDecimal DISCOUNT = new BigDecimal("0.90"); // 10% off

    @Override
    public BigDecimal calculatePrice(BigDecimal basePrice, int quantity) {
        return basePrice.multiply(BigDecimal.valueOf(quantity)).multiply(DISCOUNT);
    }
    @Override
    public String getName() { return "Premium (10% off)"; }
}

class BulkPricing implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(BigDecimal basePrice, int quantity) {
        BigDecimal discount = quantity >= 100 ? new BigDecimal("0.75") :
                              quantity >= 50  ? new BigDecimal("0.85") :
                              quantity >= 10  ? new BigDecimal("0.90") :
                                                BigDecimal.ONE;
        return basePrice.multiply(BigDecimal.valueOf(quantity)).multiply(discount);
    }
    @Override
    public String getName() { return "Bulk"; }
}

// With Java 8 lambdas — strategy can be a lambda (since it's a functional interface)
// No need for separate classes for simple strategies

// ========== CONTEXT ==========
class PricingContext {
    private PricingStrategy strategy;

    public PricingContext(PricingStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy; // Swap at runtime!
    }

    public BigDecimal getPrice(BigDecimal basePrice, int quantity) {
        System.out.println("Using strategy: " + strategy.getName());
        return strategy.calculatePrice(basePrice, quantity);
    }
}

// ========== WHAT BREAKS ==========
// 1. Without Strategy: PricingContext has if(userType=="premium") else if(quantity>100)...
//    Adding new pricing → modify PricingContext → violates OCP
// 2. Strategy adds classes — for trivial algorithms, use lambdas instead
// 3. Client must know which strategy to pick — consider combining with Factory
// 4. Strategy doesn't maintain state between calls (stateless) — if you need state, reconsider

public class StrategyDemo {
    public static void main(String[] args) {
        BigDecimal unitPrice = new BigDecimal("1000.00");

        PricingContext context = new PricingContext(new RegularPricing());
        System.out.println("Regular: ₹" + context.getPrice(unitPrice, 5));

        // Swap strategy at runtime
        context.setStrategy(new PremiumUserPricing());
        System.out.println("Premium: ₹" + context.getPrice(unitPrice, 5));

        context.setStrategy(new BulkPricing());
        System.out.println("Bulk (5):   ₹" + context.getPrice(unitPrice, 5));
        System.out.println("Bulk (50):  ₹" + context.getPrice(unitPrice, 50));
        System.out.println("Bulk (100): ₹" + context.getPrice(unitPrice, 100));

        // Lambda strategy (Java 8+) — no class needed
        System.out.println("\n--- Lambda Strategy ---");
        PricingStrategy festivalPricing = new PricingStrategy() {
            public BigDecimal calculatePrice(BigDecimal base, int qty) {
                return base.multiply(BigDecimal.valueOf(qty)).multiply(new BigDecimal("0.70")); // 30% off
            }
            public String getName() { return "Festival Sale (30% off)"; }
        };
        context.setStrategy(festivalPricing);
        System.out.println("Festival: ₹" + context.getPrice(unitPrice, 5));
    }
}
