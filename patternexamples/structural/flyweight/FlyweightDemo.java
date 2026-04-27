package patternexamples.structural.flyweight;

import java.util.HashMap;
import java.util.Map;

/**
 * FLYWEIGHT PATTERN (GoF)
 * 
 * Intent: Share common state (intrinsic) across many objects to save memory.
 *         Separate intrinsic state (shared, immutable) from extrinsic state (unique, passed by client).
 * 
 * When to use:
 * - Large number of similar objects consuming too much memory
 * - Most object state can be made extrinsic (passed in from outside)
 * - Object identity is not important (shared objects)
 * 
 * JDK examples:
 * - Integer.valueOf(127) — caches -128 to 127 (IntegerCache)
 * - String.intern() — string pool in PermGen/Metaspace
 * - Boolean.TRUE / Boolean.FALSE — only 2 instances ever
 * - Enum values — one instance per constant
 * 
 * Spring: Singleton beans are a form of flyweight (one shared instance)
 */

// ========== FLYWEIGHT (shared, immutable intrinsic state) ==========
class TreeType {
    private final String name;      // Intrinsic — shared
    private final String color;     // Intrinsic — shared
    private final String texture;   // Intrinsic — shared (imagine this is a large image)

    public TreeType(String name, String color, String texture) {
        this.name = name;
        this.color = color;
        this.texture = texture;
        System.out.println("  [Created] TreeType: " + name + " (this is expensive — texture loading)");
    }

    // Extrinsic state (x, y) passed in — NOT stored in flyweight
    public void render(int x, int y) {
        System.out.println("  Rendering " + name + " (" + color + ") at (" + x + "," + y + ")");
    }

    public String getName() { return name; }
}

// ========== FLYWEIGHT FACTORY (caches and reuses flyweights) ==========
class TreeTypeFactory {
    private static final Map<String, TreeType> cache = new HashMap<>();

    public static TreeType getTreeType(String name, String color, String texture) {
        String key = name + "_" + color + "_" + texture;
        // Return cached instance or create new one
        return cache.computeIfAbsent(key, k -> new TreeType(name, color, texture));
    }

    public static int getCacheSize() { return cache.size(); }
}

// ========== CONTEXT (holds extrinsic state + reference to flyweight) ==========
class Tree {
    private final int x;           // Extrinsic — unique per tree
    private final int y;           // Extrinsic — unique per tree
    private final TreeType type;   // Flyweight — shared across many trees

    public Tree(int x, int y, TreeType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public void render() {
        type.render(x, y);
    }
}

// ========== WHAT BREAKS ==========
// 1. Making flyweight mutable → one client changes shared state → affects ALL users
//    Flyweight MUST be immutable
// 2. Without flyweight: 1 million trees × 1MB texture each = 1TB memory
//    With flyweight: 5 tree types × 1MB = 5MB + 1M × 8 bytes (x,y) = ~13MB
// 3. Flyweight adds complexity — only use when memory is actually a problem
// 4. Thread safety: factory's cache must be thread-safe (ConcurrentHashMap) in multi-threaded apps

public class FlyweightDemo {
    public static void main(String[] args) {
        System.out.println("=== Creating Forest with 10 trees (only 3 types) ===\n");

        // 10 trees but only 3 TreeType objects created
        Tree[] forest = new Tree[10];
        forest[0] = new Tree(10, 20, TreeTypeFactory.getTreeType("Oak", "Green", "oak_texture.png"));
        forest[1] = new Tree(30, 40, TreeTypeFactory.getTreeType("Pine", "DarkGreen", "pine_texture.png"));
        forest[2] = new Tree(50, 60, TreeTypeFactory.getTreeType("Oak", "Green", "oak_texture.png"));      // Reused!
        forest[3] = new Tree(70, 80, TreeTypeFactory.getTreeType("Birch", "LightGreen", "birch_texture.png"));
        forest[4] = new Tree(90, 10, TreeTypeFactory.getTreeType("Pine", "DarkGreen", "pine_texture.png")); // Reused!
        forest[5] = new Tree(15, 25, TreeTypeFactory.getTreeType("Oak", "Green", "oak_texture.png"));       // Reused!
        forest[6] = new Tree(35, 45, TreeTypeFactory.getTreeType("Oak", "Green", "oak_texture.png"));       // Reused!
        forest[7] = new Tree(55, 65, TreeTypeFactory.getTreeType("Pine", "DarkGreen", "pine_texture.png")); // Reused!
        forest[8] = new Tree(75, 85, TreeTypeFactory.getTreeType("Birch", "LightGreen", "birch_texture.png")); // Reused!
        forest[9] = new Tree(95, 15, TreeTypeFactory.getTreeType("Oak", "Green", "oak_texture.png"));       // Reused!

        System.out.println("\nTreeType objects created: " + TreeTypeFactory.getCacheSize()); // 3, not 10!
        System.out.println("Tree objects created: " + forest.length); // 10

        System.out.println("\n=== Rendering Forest ===");
        for (Tree tree : forest) {
            tree.render();
        }

        // JDK Flyweight example
        System.out.println("\n=== JDK Integer Cache (Flyweight) ===");
        Integer a = Integer.valueOf(127);
        Integer b = Integer.valueOf(127);
        System.out.println("127 == 127? " + (a == b));  // true — same cached object

        Integer c = Integer.valueOf(128);
        Integer d = Integer.valueOf(128);
        System.out.println("128 == 128? " + (c == d));  // false — outside cache range
    }
}
