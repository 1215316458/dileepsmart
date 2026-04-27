package patternexamples.behavioral.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * COMMAND PATTERN (GoF)
 * 
 * Intent: Encapsulate a REQUEST as an object, allowing you to parameterize clients,
 *         queue requests, log them, and support UNDO operations.
 * 
 * When to use:
 * - Undo/Redo functionality (text editors, drawing apps)
 * - Task queuing and scheduling (thread pools, job queues)
 * - Macro recording (sequence of commands replayed)
 * - Transaction logging (replay commands after crash)
 * 
 * JDK examples:
 * - Runnable — command with no args and no return
 * - Callable<V> — command with return value
 * - javax.swing.Action — UI command
 * 
 * Spring:
 * - Spring Batch: Job = sequence of Steps (commands)
 * - @Async methods are submitted as commands to thread pool
 */

// ========== COMMAND INTERFACE ==========
interface OrderCommand {
    void execute();
    void undo();
    String getDescription();
}

// ========== RECEIVER (the actual business logic) ==========
class OrderService {
    public void createOrder(String orderId, double amount) {
        System.out.println("  [Service] Created order " + orderId + " for ₹" + amount);
    }

    public void cancelOrder(String orderId) {
        System.out.println("  [Service] Cancelled order " + orderId);
    }

    public void restoreOrder(String orderId) {
        System.out.println("  [Service] Restored cancelled order " + orderId);
    }

    public void applyDiscount(String orderId, int percent) {
        System.out.println("  [Service] Applied " + percent + "% discount to " + orderId);
    }

    public void removeDiscount(String orderId) {
        System.out.println("  [Service] Removed discount from " + orderId);
    }

    public void updateStatus(String orderId, String status) {
        System.out.println("  [Service] Updated " + orderId + " status to: " + status);
    }
}

// ========== CONCRETE COMMANDS ==========
class CreateOrderCommand implements OrderCommand {
    private final OrderService service;
    private final String orderId;
    private final double amount;

    public CreateOrderCommand(OrderService service, String orderId, double amount) {
        this.service = service;
        this.orderId = orderId;
        this.amount = amount;
    }

    @Override
    public void execute() { service.createOrder(orderId, amount); }

    @Override
    public void undo() { service.cancelOrder(orderId); }

    @Override
    public String getDescription() { return "Create Order " + orderId; }
}

class CancelOrderCommand implements OrderCommand {
    private final OrderService service;
    private final String orderId;

    public CancelOrderCommand(OrderService service, String orderId) {
        this.service = service;
        this.orderId = orderId;
    }

    @Override
    public void execute() { service.cancelOrder(orderId); }

    @Override
    public void undo() { service.restoreOrder(orderId); }

    @Override
    public String getDescription() { return "Cancel Order " + orderId; }
}

class ApplyDiscountCommand implements OrderCommand {
    private final OrderService service;
    private final String orderId;
    private final int percent;

    public ApplyDiscountCommand(OrderService service, String orderId, int percent) {
        this.service = service;
        this.orderId = orderId;
        this.percent = percent;
    }

    @Override
    public void execute() { service.applyDiscount(orderId, percent); }

    @Override
    public void undo() { service.removeDiscount(orderId); }

    @Override
    public String getDescription() { return "Apply " + percent + "% discount to " + orderId; }
}

// ========== INVOKER (executes commands, maintains history for undo) ==========
class OrderCommandInvoker {
    private final Deque<OrderCommand> history = new ArrayDeque<>();

    public void executeCommand(OrderCommand command) {
        System.out.println("Executing: " + command.getDescription());
        command.execute();
        history.push(command); // Save for undo
    }

    public void undoLast() {
        if (history.isEmpty()) {
            System.out.println("Nothing to undo!");
            return;
        }
        OrderCommand command = history.pop();
        System.out.println("Undoing: " + command.getDescription());
        command.undo();
    }

    public void showHistory() {
        System.out.println("Command History (" + history.size() + " commands):");
        history.forEach(cmd -> System.out.println("  - " + cmd.getDescription()));
    }
}

// ========== WHAT BREAKS ==========
// 1. Undo without saving enough state → can't properly reverse the operation
//    Command must capture ALL state needed for undo at execute() time
// 2. Commands with side effects (sent email, charged card) → undo is compensation, not true reversal
// 3. Large history → memory issue. Limit history size or persist to disk
// 4. Thread safety: if invoker is shared, history stack needs synchronization

public class CommandDemo {
    public static void main(String[] args) {
        OrderService service = new OrderService();
        OrderCommandInvoker invoker = new OrderCommandInvoker();

        // Execute commands
        invoker.executeCommand(new CreateOrderCommand(service, "ORD-001", 5999.00));
        invoker.executeCommand(new ApplyDiscountCommand(service, "ORD-001", 15));
        invoker.executeCommand(new CreateOrderCommand(service, "ORD-002", 1299.00));
        invoker.executeCommand(new CancelOrderCommand(service, "ORD-002"));

        // Show history
        System.out.println();
        invoker.showHistory();

        // Undo operations
        System.out.println();
        invoker.undoLast(); // Undo cancel → restore ORD-002
        invoker.undoLast(); // Undo create ORD-002 → cancel ORD-002
        invoker.undoLast(); // Undo discount → remove discount from ORD-001
    }
}
