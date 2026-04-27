package patternexamples.behavioral.iterator;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * ITERATOR PATTERN (GoF)
 * 
 * Intent: Provide a way to access elements of a collection SEQUENTIALLY without
 *         exposing its underlying representation (array, linked list, tree, etc.).
 * 
 * Your project: RecentlyViewedTracker implements Iterable<Long> with custom reverse Iterator
 * 
 * When to use:
 * - Traverse a collection without knowing its internal structure
 * - Support multiple traversal strategies (forward, reverse, filtered)
 * - Uniform iteration interface across different collection types
 * 
 * JDK examples:
 * - java.util.Iterator<T> — hasNext(), next(), remove()
 * - java.lang.Iterable<T> — enables for-each loop
 * - java.util.Spliterator — parallel iteration for streams
 * - java.util.Scanner — iterates over tokens
 * 
 * Spring: ResultSet iteration in JdbcTemplate (RowMapper iterates rows)
 */

// ========== CUSTOM COLLECTION ==========
class ProductCatalog implements Iterable<String> {
    private final String[] products;
    private int size = 0;

    public ProductCatalog(int capacity) {
        this.products = new String[capacity];
    }

    public void add(String product) {
        if (size >= products.length) throw new IllegalStateException("Catalog full");
        products[size++] = product;
    }

    public int size() { return size; }

    // Default iterator — forward
    @Override
    public Iterator<String> iterator() {
        return new ForwardIterator();
    }

    // Additional iterator — reverse (like your RecentlyViewedTracker)
    public Iterator<String> reverseIterator() {
        return new ReverseIterator();
    }

    // Additional iterator — filtered
    public Iterator<String> filteredIterator(String prefix) {
        return new FilteredIterator(prefix);
    }

    // ========== FORWARD ITERATOR ==========
    private class ForwardIterator implements Iterator<String> {
        private int cursor = 0;

        @Override
        public boolean hasNext() { return cursor < size; }

        @Override
        public String next() {
            if (!hasNext()) throw new NoSuchElementException();
            return products[cursor++];
        }
    }

    // ========== REVERSE ITERATOR ==========
    private class ReverseIterator implements Iterator<String> {
        private int cursor = size - 1;

        @Override
        public boolean hasNext() { return cursor >= 0; }

        @Override
        public String next() {
            if (!hasNext()) throw new NoSuchElementException();
            return products[cursor--];
        }
    }

    // ========== FILTERED ITERATOR ==========
    private class FilteredIterator implements Iterator<String> {
        private final String prefix;
        private int cursor = 0;
        private String nextItem = null;

        public FilteredIterator(String prefix) {
            this.prefix = prefix;
            advance(); // Find first matching element
        }

        private void advance() {
            nextItem = null;
            while (cursor < size) {
                if (products[cursor].startsWith(prefix)) {
                    nextItem = products[cursor++];
                    return;
                }
                cursor++;
            }
        }

        @Override
        public boolean hasNext() { return nextItem != null; }

        @Override
        public String next() {
            if (!hasNext()) throw new NoSuchElementException();
            String result = nextItem;
            advance();
            return result;
        }
    }
}

// ========== WHAT BREAKS ==========
// 1. Modifying collection during iteration → ConcurrentModificationException (fail-fast)
//    ArrayList tracks modCount; iterator checks it on every next()
// 2. Not implementing Iterable → can't use for-each loop
// 3. Iterator.remove() is optional — may throw UnsupportedOperationException
// 4. Calling next() without hasNext() → NoSuchElementException
// 5. Multiple iterators on same collection are independent — each has own cursor

public class IteratorDemo {
    public static void main(String[] args) {
        ProductCatalog catalog = new ProductCatalog(10);
        catalog.add("Laptop Pro");
        catalog.add("Phone X");
        catalog.add("Laptop Air");
        catalog.add("Tablet S");
        catalog.add("Phone Mini");
        catalog.add("Laptop Gaming");

        // Forward iteration (for-each works because Iterable is implemented)
        System.out.println("=== Forward (for-each) ===");
        for (String product : catalog) {
            System.out.println("  " + product);
        }

        // Reverse iteration
        System.out.println("\n=== Reverse ===");
        Iterator<String> reverse = catalog.reverseIterator();
        while (reverse.hasNext()) {
            System.out.println("  " + reverse.next());
        }

        // Filtered iteration — only "Laptop" products
        System.out.println("\n=== Filtered (Laptop*) ===");
        Iterator<String> laptops = catalog.filteredIterator("Laptop");
        while (laptops.hasNext()) {
            System.out.println("  " + laptops.next());
        }

        // Multiple independent iterators
        System.out.println("\n=== Two independent iterators ===");
        Iterator<String> iter1 = catalog.iterator();
        Iterator<String> iter2 = catalog.iterator();
        System.out.println("  iter1: " + iter1.next()); // Laptop Pro
        System.out.println("  iter1: " + iter1.next()); // Phone X
        System.out.println("  iter2: " + iter2.next()); // Laptop Pro (independent!)
    }
}
