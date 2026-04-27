package patternexamples.behavioral.state;

/**
 * STATE PATTERN (GoF)
 * 
 * Intent: Allow an object to ALTER its behavior when its internal state changes.
 *         The object appears to change its class. Eliminates large if/else or switch on state.
 * 
 * Your project: OrderStatus enum with EnumSet transitions (state machine)
 * 
 * When to use:
 * - Object behavior depends on its state (order processing, vending machine, TCP connection)
 * - Large switch/case on state variable → replace with State objects
 * - State transitions have rules (can't go from DELIVERED back to CREATED)
 * 
 * JDK examples:
 * - javax.faces.lifecycle.Lifecycle — JSF lifecycle phases
 * - Thread states: NEW → RUNNABLE → BLOCKED → WAITING → TERMINATED
 * 
 * Spring:
 * - Spring State Machine framework (spring-statemachine)
 * - Spring Batch job states (STARTING → STARTED → COMPLETED/FAILED)
 */

// ========== STATE INTERFACE ==========
interface OrderState {
    void confirm(OrderContext order);
    void ship(OrderContext order);
    void deliver(OrderContext order);
    void cancel(OrderContext order);
    String getStatus();
}

// ========== CONCRETE STATES ==========
class CreatedState implements OrderState {
    @Override
    public void confirm(OrderContext order) {
        System.out.println("  Order confirmed! Payment processed.");
        order.setState(new ConfirmedState());
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  ❌ Cannot ship — order not confirmed yet!");
    }

    @Override
    public void deliver(OrderContext order) {
        System.out.println("  ❌ Cannot deliver — order not shipped yet!");
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  Order cancelled from CREATED state.");
        order.setState(new CancelledState());
    }

    @Override
    public String getStatus() { return "CREATED"; }
}

class ConfirmedState implements OrderState {
    @Override
    public void confirm(OrderContext order) {
        System.out.println("  ❌ Already confirmed!");
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  Order shipped! Tracking number generated.");
        order.setState(new ShippedState());
    }

    @Override
    public void deliver(OrderContext order) {
        System.out.println("  ❌ Cannot deliver — not shipped yet!");
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  Order cancelled. Refund initiated.");
        order.setState(new CancelledState());
    }

    @Override
    public String getStatus() { return "CONFIRMED"; }
}

class ShippedState implements OrderState {
    @Override
    public void confirm(OrderContext order) {
        System.out.println("  ❌ Already confirmed and shipped!");
    }

    @Override
    public void ship(OrderContext order) {
        System.out.println("  ❌ Already shipped!");
    }

    @Override
    public void deliver(OrderContext order) {
        System.out.println("  Order delivered! Thank you for shopping.");
        order.setState(new DeliveredState());
    }

    @Override
    public void cancel(OrderContext order) {
        System.out.println("  ❌ Cannot cancel — already shipped! Request return instead.");
    }

    @Override
    public String getStatus() { return "SHIPPED"; }
}

class DeliveredState implements OrderState {
    @Override
    public void confirm(OrderContext order) { System.out.println("  ❌ Already delivered!"); }
    @Override
    public void ship(OrderContext order) { System.out.println("  ❌ Already delivered!"); }
    @Override
    public void deliver(OrderContext order) { System.out.println("  ❌ Already delivered!"); }
    @Override
    public void cancel(OrderContext order) { System.out.println("  ❌ Cannot cancel delivered order!"); }
    @Override
    public String getStatus() { return "DELIVERED"; }
}

class CancelledState implements OrderState {
    @Override
    public void confirm(OrderContext order) { System.out.println("  ❌ Order is cancelled!"); }
    @Override
    public void ship(OrderContext order) { System.out.println("  ❌ Order is cancelled!"); }
    @Override
    public void deliver(OrderContext order) { System.out.println("  ❌ Order is cancelled!"); }
    @Override
    public void cancel(OrderContext order) { System.out.println("  ❌ Already cancelled!"); }
    @Override
    public String getStatus() { return "CANCELLED"; }
}

// ========== CONTEXT ==========
class OrderContext {
    private OrderState state;
    private final String orderId;

    public OrderContext(String orderId) {
        this.orderId = orderId;
        this.state = new CreatedState(); // Initial state
    }

    public void setState(OrderState state) {
        System.out.println("  [Transition] " + this.state.getStatus() + " → " + state.getStatus());
        this.state = state;
    }

    // Delegate to current state — behavior changes based on state
    public void confirm() { state.confirm(this); }
    public void ship() { state.ship(this); }
    public void deliver() { state.deliver(this); }
    public void cancel() { state.cancel(this); }

    public String getStatus() { return state.getStatus(); }

    @Override
    public String toString() { return "Order{" + orderId + ", status=" + getStatus() + "}"; }
}

// ========== WHAT BREAKS ==========
// 1. Without State pattern: confirm() has switch(status) { case CREATED:... case CONFIRMED:... }
//    Every method has the same switch → duplicated, error-prone
// 2. Adding new state (RETURNED) → create ReturnedState class, update transitions in ShippedState/DeliveredState
// 3. State objects can be singletons (stateless) or new instances (if they carry data)
// 4. State vs Strategy: State transitions are automatic/internal; Strategy is chosen by client externally

public class StateDemo {
    public static void main(String[] args) {
        // Happy path: CREATED → CONFIRMED → SHIPPED → DELIVERED
        System.out.println("=== Happy Path ===");
        OrderContext order1 = new OrderContext("ORD-001");
        System.out.println(order1);
        order1.confirm();
        order1.ship();
        order1.deliver();
        System.out.println(order1);

        // Invalid transitions
        System.out.println("\n=== Invalid Transitions ===");
        OrderContext order2 = new OrderContext("ORD-002");
        order2.ship();      // Can't ship before confirm
        order2.deliver();   // Can't deliver before ship

        // Cancel flow
        System.out.println("\n=== Cancel Flow ===");
        OrderContext order3 = new OrderContext("ORD-003");
        order3.confirm();
        order3.cancel();    // Cancel after confirm → refund
        order3.confirm();   // Can't confirm cancelled order

        // Can't cancel shipped order
        System.out.println("\n=== Can't Cancel Shipped ===");
        OrderContext order4 = new OrderContext("ORD-004");
        order4.confirm();
        order4.ship();
        order4.cancel();    // Rejected!
    }
}
