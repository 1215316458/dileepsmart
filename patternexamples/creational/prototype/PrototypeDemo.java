package patternexamples.creational.prototype;

import java.util.ArrayList;
import java.util.List;

/**
 * PROTOTYPE PATTERN (GoF)
 * 
 * Intent: Create new objects by CLONING an existing object (prototype) instead of using 'new'.
 *         Useful when object creation is expensive (DB fetch, complex computation, deep object graph).
 * 
 * When to use:
 * - Creating object is costly (network call, heavy computation)
 * - You need many similar objects with slight variations
 * - Object configuration is complex — clone a pre-configured template
 * 
 * JDK examples:
 * - Object.clone() — shallow copy
 * - Cloneable marker interface
 * - Arrays.copyOf() — array cloning
 * 
 * Spring: Prototype scope beans — @Scope("prototype") creates new instance per injection
 * (Note: Spring prototype scope is NOT the GoF Prototype pattern — different concept, same name)
 */

// ========== PROTOTYPE INTERFACE ==========
interface ProductPrototype {
    ProductPrototype deepClone();
}

// ========== CONCRETE PROTOTYPE ==========
class Product implements ProductPrototype {
    private String name;
    private double price;
    private List<String> tags; // Mutable reference — must deep copy!
    private Specification spec; // Nested object — must deep copy!

    public Product(String name, double price, List<String> tags, Specification spec) {
        this.name = name;
        this.price = price;
        this.tags = tags;
        this.spec = spec;
    }

    // DEEP CLONE — creates independent copy of everything
    @Override
    public ProductPrototype deepClone() {
        List<String> clonedTags = new ArrayList<>(this.tags); // New list with same elements
        Specification clonedSpec = new Specification(this.spec.getWeight(), this.spec.getColor());
        return new Product(this.name, this.price, clonedTags, clonedSpec);
    }

    // SHALLOW CLONE (using Object.clone) — DANGEROUS for mutable fields
    public Product shallowClone() {
        try {
            return (Product) super.clone(); // Only copies references, not objects
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    // Setters for modification after cloning
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void addTag(String tag) { this.tags.add(tag); }
    public void setSpec(Specification spec) { this.spec = spec; }

    public List<String> getTags() { return tags; }
    public Specification getSpec() { return spec; }

    @Override
    public String toString() {
        return "Product{name='" + name + "', price=" + price +
               ", tags=" + tags + ", spec=" + spec + "}";
    }
}

class Specification {
    private double weight;
    private String color;

    public Specification(double weight, String color) {
        this.weight = weight;
        this.color = color;
    }

    public double getWeight() { return weight; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    @Override
    public String toString() {
        return "Spec{weight=" + weight + ", color='" + color + "'}";
    }
}

// ========== PROTOTYPE REGISTRY (optional — caches prototypes) ==========
class ProductRegistry {
    private final java.util.Map<String, Product> prototypes = new java.util.HashMap<>();

    public void register(String key, Product prototype) {
        prototypes.put(key, prototype);
    }

    public Product create(String key) {
        Product prototype = prototypes.get(key);
        if (prototype == null) throw new IllegalArgumentException("No prototype: " + key);
        return (Product) prototype.deepClone(); // Always return a clone
    }
}

// ========== WHAT BREAKS ==========
// 1. Shallow clone with mutable fields: clone.addTag("new") → original also gets "new" tag!
//    Both point to SAME List object in memory
// 2. Object.clone() without implementing Cloneable → CloneNotSupportedException
// 3. Deep clone missing a nested object → partial sharing → subtle bugs
// 4. Circular references in object graph → infinite recursion during deep clone
//    Fix: use serialization-based clone (serialize → deserialize) or track visited objects

public class PrototypeDemo {
    public static void main(String[] args) {
        // Create expensive original (imagine this came from DB)
        List<String> tags = new ArrayList<>(List.of("electronics", "premium"));
        Specification spec = new Specification(1.5, "Silver");
        Product original = new Product("Laptop", 75999.0, tags, spec);

        System.out.println("Original: " + original);

        // DEEP CLONE — independent copy
        Product deepClone = (Product) original.deepClone();
        deepClone.setName("Laptop Pro");
        deepClone.setPrice(99999.0);
        deepClone.addTag("pro-series");
        deepClone.getSpec().setColor("Space Gray");

        System.out.println("\nAfter deep clone modification:");
        System.out.println("Original:   " + original);   // Unchanged!
        System.out.println("Deep Clone: " + deepClone);   // Modified independently

        // PROTOTYPE REGISTRY — template-based creation
        System.out.println("\n--- Registry Demo ---");
        ProductRegistry registry = new ProductRegistry();
        registry.register("basic-laptop", new Product("Laptop", 50000, new ArrayList<>(List.of("electronics")), new Specification(1.2, "Black")));
        registry.register("basic-phone", new Product("Phone", 20000, new ArrayList<>(List.of("mobile")), new Specification(0.2, "White")));

        Product laptop1 = registry.create("basic-laptop");
        Product laptop2 = registry.create("basic-laptop");
        laptop2.setName("Gaming Laptop");
        laptop2.setPrice(120000);

        System.out.println("Laptop 1: " + laptop1); // basic
        System.out.println("Laptop 2: " + laptop2); // customized
        System.out.println("Same object? " + (laptop1 == laptop2)); // false
    }
}
