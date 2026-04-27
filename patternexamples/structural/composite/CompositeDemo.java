package patternexamples.structural.composite;

import java.util.ArrayList;
import java.util.List;

/**
 * COMPOSITE PATTERN (GoF)
 * 
 * Intent: Compose objects into TREE structures. Treat individual objects (leaf) and
 *         compositions (branch) UNIFORMLY through a common interface.
 * 
 * When to use:
 * - File system (File = leaf, Directory = composite, both have getSize())
 * - UI components (Button = leaf, Panel = composite, both have render())
 * - Organization hierarchy (Employee = leaf, Department = composite)
 * - Menu system (MenuItem = leaf, SubMenu = composite)
 * 
 * JDK examples:
 * - java.awt.Component (leaf) / java.awt.Container (composite)
 * - javax.swing.JComponent hierarchy
 * - org.w3c.dom.Node — DOM tree
 * 
 * Spring: CompositeHealthIndicator — aggregates multiple health checks
 */

// ========== COMPONENT (common interface for leaf and composite) ==========
interface FileSystemItem {
    String getName();
    long getSize();
    void display(String indent);
}

// ========== LEAF ==========
class File implements FileSystemItem {
    private final String name;
    private final long size;

    public File(String name, long size) {
        this.name = name;
        this.size = size;
    }

    @Override
    public String getName() { return name; }

    @Override
    public long getSize() { return size; }

    @Override
    public void display(String indent) {
        System.out.println(indent + "📄 " + name + " (" + size + " KB)");
    }
}

// ========== COMPOSITE ==========
class Directory implements FileSystemItem {
    private final String name;
    private final List<FileSystemItem> children = new ArrayList<>();

    public Directory(String name) {
        this.name = name;
    }

    public void add(FileSystemItem item) {
        children.add(item);
    }

    public void remove(FileSystemItem item) {
        children.remove(item);
    }

    @Override
    public String getName() { return name; }

    @Override
    public long getSize() {
        // Recursively sum all children — leaf returns its size, composite recurses
        return children.stream().mapToLong(FileSystemItem::getSize).sum();
    }

    @Override
    public void display(String indent) {
        System.out.println(indent + "📁 " + name + "/ (" + getSize() + " KB)");
        for (FileSystemItem child : children) {
            child.display(indent + "  "); // Recursive display
        }
    }
}

// ========== WHAT BREAKS ==========
// 1. Without Composite: client needs instanceof checks everywhere
//    if (item instanceof File) getFileSize() else if (item instanceof Directory) sumChildren()
// 2. Adding new type (SymLink) → just implement FileSystemItem, no existing code changes
// 3. Calling add() on a File (leaf) → should throw UnsupportedOperationException or not expose add()
//    Design choice: "transparency" (add on Component) vs "safety" (add only on Composite)

public class CompositeDemo {
    public static void main(String[] args) {
        // Build tree structure
        Directory root = new Directory("project");

        Directory src = new Directory("src");
        src.add(new File("Main.java", 5));
        src.add(new File("Order.java", 12));
        src.add(new File("Product.java", 8));

        Directory models = new Directory("models");
        models.add(new File("User.java", 6));
        models.add(new File("CartItem.java", 4));
        src.add(models); // Nested composite

        Directory test = new Directory("test");
        test.add(new File("MainTest.java", 3));
        test.add(new File("OrderTest.java", 7));

        root.add(src);
        root.add(test);
        root.add(new File("pom.xml", 2));
        root.add(new File("README.md", 1));

        // Uniform treatment — client doesn't care if leaf or composite
        root.display("");
        System.out.println("\nTotal project size: " + root.getSize() + " KB");
        System.out.println("Src size: " + src.getSize() + " KB");
        System.out.println("Models size: " + models.getSize() + " KB");
    }
}
