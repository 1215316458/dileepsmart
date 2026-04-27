package patternexamples.behavioral.memento;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * MEMENTO PATTERN (GoF)
 * 
 * Intent: Capture an object's internal state so it can be RESTORED later,
 *         without violating encapsulation. The saved state is opaque to other objects.
 * 
 * Three roles:
 * - Originator: the object whose state is saved (Order)
 * - Memento: the snapshot of state (OrderMemento) — immutable, opaque
 * - Caretaker: manages mementos (OrderHistory) — doesn't peek inside
 * 
 * When to use:
 * - Undo/Redo (text editors, form wizards)
 * - Checkpointing (save game, transaction savepoints)
 * - Version history (document revisions)
 * 
 * JDK examples:
 * - Serializable — serialize object state to bytes (broad memento)
 * - java.util.Date — getTime()/setTime() can save/restore
 * 
 * Spring: Database savepoints in @Transactional (SAVEPOINT = memento of DB state)
 */

// ========== MEMENTO (immutable snapshot — opaque to caretaker) ==========
class OrderMemento {
    private final String status;
    private final double amount;
    private final String shippingAddress;
    private final LocalDateTime savedAt;

    // Package-private constructor — only Originator (Order) should create mementos
    OrderMemento(String status, double amount, String shippingAddress) {
        this.status = status;
        this.amount = amount;
        this.shippingAddress = shippingAddress;
        this.savedAt = LocalDateTime.now();
    }

    // Package-private getters — only Originator should read these
    String getStatus() { return status; }
    double getAmount() { return amount; }
    String getShippingAddress() { return shippingAddress; }
    LocalDateTime getSavedAt() { return savedAt; }

    @Override
    public String toString() {
        return "Snapshot[" + savedAt.toLocalTime() + ": status=" + status +
               ", amount=" + amount + ", address=" + shippingAddress + "]";
    }
}

// ========== ORIGINATOR (creates and restores from mementos) ==========
class Order {
    private String orderId;
    private String status;
    private double amount;
    private String shippingAddress;

    public Order(String orderId, double amount, String address) {
        this.orderId = orderId;
        this.status = "CREATED";
        this.amount = amount;
        this.shippingAddress = address;
    }

    // Save current state to memento
    public OrderMemento save() {
        System.out.println("  [Save] Saving state: " + this);
        return new OrderMemento(status, amount, shippingAddress);
    }

    // Restore state from memento
    public void restore(OrderMemento memento) {
        this.status = memento.getStatus();
        this.amount = memento.getAmount();
        this.shippingAddress = memento.getShippingAddress();
        System.out.println("  [Restore] Restored to: " + this);
    }

    // Business methods that change state
    public void applyDiscount(int percent) {
        this.amount = this.amount * (100 - percent) / 100;
        System.out.println("  Applied " + percent + "% discount → ₹" + amount);
    }

    public void updateAddress(String address) {
        this.shippingAddress = address;
        System.out.println("  Updated address → " + address);
    }

    public void updateStatus(String status) {
        this.status = status;
        System.out.println("  Updated status → " + status);
    }

    @Override
    public String toString() {
        return "Order{" + orderId + ", status=" + status +
               ", amount=₹" + amount + ", address=" + shippingAddress + "}";
    }
}

// ========== CARETAKER (manages memento history — doesn't look inside) ==========
class OrderHistory {
    private final Deque<OrderMemento> history = new ArrayDeque<>();
    private final Order order;

    public OrderHistory(Order order) {
        this.order = order;
    }

    public void checkpoint() {
        history.push(order.save());
    }

    public void undo() {
        if (history.isEmpty()) {
            System.out.println("  No more history to undo!");
            return;
        }
        OrderMemento memento = history.pop();
        order.restore(memento);
    }

    public void showHistory() {
        System.out.println("  History (" + history.size() + " snapshots):");
        history.forEach(m -> System.out.println("    " + m));
    }
}

// ========== WHAT BREAKS ==========
// 1. Storing too many mementos → memory issue. Limit history or use incremental snapshots
// 2. Memento exposes internal state via public getters → breaks encapsulation
//    Fix: use package-private access or nested class
// 3. Deep objects: memento must deep-copy mutable fields (lists, maps) — shallow copy shares references
// 4. Memento doesn't capture external state (DB, file system) — only in-memory state

public class MementoDemo {
    public static void main(String[] args) {
        Order order = new Order("ORD-001", 10000.0, "Bangalore");
        OrderHistory history = new OrderHistory(order);

        System.out.println("=== Initial State ===");
        System.out.println(order);

        // Checkpoint → modify → checkpoint → modify
        history.checkpoint();
        order.applyDiscount(10);

        history.checkpoint();
        order.updateAddress("Mumbai");

        history.checkpoint();
        order.updateStatus("CONFIRMED");
        order.applyDiscount(5);

        System.out.println("\n=== Current State ===");
        System.out.println(order);

        System.out.println("\n=== History ===");
        history.showHistory();

        // Undo step by step
        System.out.println("\n=== Undo 1 ===");
        history.undo();
        System.out.println(order);

        System.out.println("\n=== Undo 2 ===");
        history.undo();
        System.out.println(order);

        System.out.println("\n=== Undo 3 ===");
        history.undo();
        System.out.println(order);
    }
}
