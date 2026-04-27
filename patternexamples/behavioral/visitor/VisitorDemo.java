package patternexamples.behavioral.visitor;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * VISITOR PATTERN (GoF)
 * 
 * Intent: Add NEW OPERATIONS to existing classes WITHOUT modifying them.
 *         Uses double dispatch — the element accepts a visitor, then calls the visitor's
 *         method for its specific type.
 * 
 * When to use:
 * - You need to add operations to a stable class hierarchy (classes rarely change)
 * - Operations change frequently (new reports, exports, validations)
 * - You want to avoid polluting domain classes with unrelated operations
 * 
 * JDK examples:
 * - java.nio.file.FileVisitor — visitFile(), preVisitDirectory(), postVisitDirectory()
 * - javax.lang.model.element.ElementVisitor (annotation processing)
 * - java.beans.Expression
 * 
 * Spring: BeanDefinitionVisitor — visits and processes bean definitions
 */

// ========== ELEMENT INTERFACE (accepts visitor) ==========
interface Product {
    void accept(ProductVisitor visitor);
    String getName();
    BigDecimal getPrice();
}

// ========== CONCRETE ELEMENTS ==========
class Electronics implements Product {
    private final String name;
    private final BigDecimal price;
    private final int warrantyMonths;

    public Electronics(String name, BigDecimal price, int warrantyMonths) {
        this.name = name;
        this.price = price;
        this.warrantyMonths = warrantyMonths;
    }

    @Override
    public void accept(ProductVisitor visitor) {
        visitor.visit(this); // Double dispatch — calls visit(Electronics)
    }

    @Override public String getName() { return name; }
    @Override public BigDecimal getPrice() { return price; }
    public int getWarrantyMonths() { return warrantyMonths; }
}

class Clothing implements Product {
    private final String name;
    private final BigDecimal price;
    private final String size;

    public Clothing(String name, BigDecimal price, String size) {
        this.name = name;
        this.price = price;
        this.size = size;
    }

    @Override
    public void accept(ProductVisitor visitor) {
        visitor.visit(this); // Calls visit(Clothing)
    }

    @Override public String getName() { return name; }
    @Override public BigDecimal getPrice() { return price; }
    public String getSize() { return size; }
}

class Food implements Product {
    private final String name;
    private final BigDecimal price;
    private final String expiryDate;

    public Food(String name, BigDecimal price, String expiryDate) {
        this.name = name;
        this.price = price;
        this.expiryDate = expiryDate;
    }

    @Override
    public void accept(ProductVisitor visitor) {
        visitor.visit(this); // Calls visit(Food)
    }

    @Override public String getName() { return name; }
    @Override public BigDecimal getPrice() { return price; }
    public String getExpiryDate() { return expiryDate; }
}

// ========== VISITOR INTERFACE ==========
interface ProductVisitor {
    void visit(Electronics electronics);
    void visit(Clothing clothing);
    void visit(Food food);
}

// ========== CONCRETE VISITORS (new operations without modifying Product classes) ==========
class TaxCalculatorVisitor implements ProductVisitor {
    private BigDecimal totalTax = BigDecimal.ZERO;

    @Override
    public void visit(Electronics e) {
        BigDecimal tax = e.getPrice().multiply(new BigDecimal("0.18")); // 18% GST
        totalTax = totalTax.add(tax);
        System.out.println("  [Tax] " + e.getName() + ": 18% GST = ₹" + tax);
    }

    @Override
    public void visit(Clothing c) {
        BigDecimal tax = e(c.getPrice(), "0.05"); // 5% GST
        totalTax = totalTax.add(tax);
        System.out.println("  [Tax] " + c.getName() + ": 5% GST = ₹" + tax);
    }

    @Override
    public void visit(Food f) {
        System.out.println("  [Tax] " + f.getName() + ": 0% GST (essential)");
    }

    private BigDecimal e(BigDecimal price, String rate) {
        return price.multiply(new BigDecimal(rate));
    }

    public BigDecimal getTotalTax() { return totalTax; }
}

class ShippingCostVisitor implements ProductVisitor {
    private BigDecimal totalShipping = BigDecimal.ZERO;

    @Override
    public void visit(Electronics e) {
        BigDecimal cost = new BigDecimal("199"); // Heavy items
        totalShipping = totalShipping.add(cost);
        System.out.println("  [Ship] " + e.getName() + ": ₹" + cost + " (heavy)");
    }

    @Override
    public void visit(Clothing c) {
        BigDecimal cost = new BigDecimal("49"); // Light items
        totalShipping = totalShipping.add(cost);
        System.out.println("  [Ship] " + c.getName() + ": ₹" + cost + " (light)");
    }

    @Override
    public void visit(Food f) {
        BigDecimal cost = new BigDecimal("99"); // Perishable — special handling
        totalShipping = totalShipping.add(cost);
        System.out.println("  [Ship] " + f.getName() + ": ₹" + cost + " (perishable)");
    }

    public BigDecimal getTotalShipping() { return totalShipping; }
}

class ExportVisitor implements ProductVisitor {
    private final StringBuilder csv = new StringBuilder("type,name,price,extra\n");

    @Override
    public void visit(Electronics e) {
        csv.append("Electronics,").append(e.getName()).append(",").append(e.getPrice())
           .append(",warranty=").append(e.getWarrantyMonths()).append("m\n");
    }

    @Override
    public void visit(Clothing c) {
        csv.append("Clothing,").append(c.getName()).append(",").append(c.getPrice())
           .append(",size=").append(c.getSize()).append("\n");
    }

    @Override
    public void visit(Food f) {
        csv.append("Food,").append(f.getName()).append(",").append(f.getPrice())
           .append(",expiry=").append(f.getExpiryDate()).append("\n");
    }

    public String getCsv() { return csv.toString(); }
}

// ========== WHAT BREAKS ==========
// 1. Adding new Product type (Books) → must add visit(Books) to Visitor interface → ALL visitors must update
//    Visitor works best when element types are STABLE but operations change frequently
// 2. Visitor breaks encapsulation — needs access to element's internal state via getters
// 3. Double dispatch complexity — hard to understand for newcomers
// 4. If element hierarchy changes often → use Strategy or polymorphism instead

public class VisitorDemo {
    public static void main(String[] args) {
        List<Product> cart = Arrays.asList(
            new Electronics("Laptop", new BigDecimal("75999"), 24),
            new Clothing("T-Shirt", new BigDecimal("999"), "L"),
            new Food("Organic Rice", new BigDecimal("450"), "2026-12-31"),
            new Electronics("Mouse", new BigDecimal("1499"), 12)
        );

        // Tax calculation — new operation, no Product classes modified
        System.out.println("=== Tax Calculation ===");
        TaxCalculatorVisitor taxVisitor = new TaxCalculatorVisitor();
        cart.forEach(p -> p.accept(taxVisitor));
        System.out.println("Total Tax: ₹" + taxVisitor.getTotalTax());

        // Shipping cost — another new operation
        System.out.println("\n=== Shipping Cost ===");
        ShippingCostVisitor shipVisitor = new ShippingCostVisitor();
        cart.forEach(p -> p.accept(shipVisitor));
        System.out.println("Total Shipping: ₹" + shipVisitor.getTotalShipping());

        // CSV Export — yet another operation
        System.out.println("\n=== CSV Export ===");
        ExportVisitor exportVisitor = new ExportVisitor();
        cart.forEach(p -> p.accept(exportVisitor));
        System.out.println(exportVisitor.getCsv());
    }
}
