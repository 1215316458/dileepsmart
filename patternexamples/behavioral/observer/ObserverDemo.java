package patternexamples.behavioral.observer;

import java.util.*;

/**
 * OBSERVER PATTERN (GoF)
 * 
 * Intent: Define a one-to-many dependency so that when one object (subject) changes state,
 *         all dependents (observers) are notified and updated automatically.
 *         Also known as: Publish-Subscribe, Event-Listener.
 * 
 * Your project: InMemoryEventPublisher with EnumMap<EventType, List<EventListener>>
 * 
 * When to use:
 * - Event-driven systems (UI events, domain events, message queues)
 * - Loose coupling between event producer and consumers
 * - Multiple objects need to react to state changes
 * 
 * JDK examples:
 * - java.util.EventListener (Swing)
 * - java.beans.PropertyChangeListener
 * - java.util.Observer (deprecated in Java 9)
 * 
 * Spring:
 * - ApplicationEventPublisher + @EventListener
 * - ApplicationEvent + ApplicationListener
 * - @TransactionalEventListener (fires after transaction commits)
 */

// ========== EVENT ==========
class OrderEvent {
    enum Type { PLACED, SHIPPED, DELIVERED, CANCELLED }

    private final Type type;
    private final String orderId;
    private final double amount;

    public OrderEvent(Type type, String orderId, double amount) {
        this.type = type;
        this.orderId = orderId;
        this.amount = amount;
    }

    public Type getType() { return type; }
    public String getOrderId() { return orderId; }
    public double getAmount() { return amount; }
}

// ========== OBSERVER INTERFACE ==========
interface OrderEventListener {
    void onEvent(OrderEvent event);
}

// ========== CONCRETE OBSERVERS ==========
class EmailNotifier implements OrderEventListener {
    @Override
    public void onEvent(OrderEvent event) {
        System.out.println("  [EMAIL] Order " + event.getOrderId() + " — " + event.getType());
    }
}

class SMSNotifier implements OrderEventListener {
    @Override
    public void onEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.Type.SHIPPED || event.getType() == OrderEvent.Type.DELIVERED) {
            System.out.println("  [SMS] Shipping update for " + event.getOrderId() + ": " + event.getType());
        }
    }
}

class AnalyticsTracker implements OrderEventListener {
    @Override
    public void onEvent(OrderEvent event) {
        System.out.println("  [ANALYTICS] Tracked: " + event.getType() + " | Amount: ₹" + event.getAmount());
    }
}

class InventoryUpdater implements OrderEventListener {
    @Override
    public void onEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.Type.CANCELLED) {
            System.out.println("  [INVENTORY] Restocking for cancelled order: " + event.getOrderId());
        }
    }
}

// ========== SUBJECT (Event Publisher) ==========
class OrderEventPublisher {
    // EnumMap for type-specific listeners (like your InMemoryEventPublisher)
    private final Map<OrderEvent.Type, List<OrderEventListener>> listeners = new EnumMap<>(OrderEvent.Type.class);

    public OrderEventPublisher() {
        for (OrderEvent.Type type : OrderEvent.Type.values()) {
            listeners.put(type, new ArrayList<>());
        }
    }

    // Subscribe to specific event type
    public void subscribe(OrderEvent.Type type, OrderEventListener listener) {
        listeners.get(type).add(listener);
    }

    // Unsubscribe
    public void unsubscribe(OrderEvent.Type type, OrderEventListener listener) {
        listeners.get(type).remove(listener);
    }

    // Publish event — notify all subscribers of that type
    public void publish(OrderEvent event) {
        System.out.println("Publishing: " + event.getType() + " for " + event.getOrderId());
        for (OrderEventListener listener : listeners.get(event.getType())) {
            listener.onEvent(event);
        }
    }
}

// ========== WHAT BREAKS ==========
// 1. Observer throws exception → remaining observers not notified. Wrap each in try-catch
// 2. Memory leak: observer registered but never unregistered → subject holds reference → GC can't collect
//    Fix: WeakReference<Observer> or explicit unsubscribe
// 3. Circular notification: Observer A updates Subject → notifies Observer B → updates Subject → notifies A...
// 4. Order of notification is not guaranteed (unless you enforce it)
// 5. Synchronous notification: slow observer blocks publisher. Fix: async notification (Spring @Async + @EventListener)

public class ObserverDemo {
    public static void main(String[] args) {
        OrderEventPublisher publisher = new OrderEventPublisher();

        // Create observers
        EmailNotifier email = new EmailNotifier();
        SMSNotifier sms = new SMSNotifier();
        AnalyticsTracker analytics = new AnalyticsTracker();
        InventoryUpdater inventory = new InventoryUpdater();

        // Subscribe — each observer to relevant events
        publisher.subscribe(OrderEvent.Type.PLACED, email);
        publisher.subscribe(OrderEvent.Type.PLACED, analytics);
        publisher.subscribe(OrderEvent.Type.SHIPPED, email);
        publisher.subscribe(OrderEvent.Type.SHIPPED, sms);
        publisher.subscribe(OrderEvent.Type.SHIPPED, analytics);
        publisher.subscribe(OrderEvent.Type.DELIVERED, sms);
        publisher.subscribe(OrderEvent.Type.CANCELLED, email);
        publisher.subscribe(OrderEvent.Type.CANCELLED, inventory);
        publisher.subscribe(OrderEvent.Type.CANCELLED, analytics);

        // Publish events
        publisher.publish(new OrderEvent(OrderEvent.Type.PLACED, "ORD-001", 5999.00));
        System.out.println();
        publisher.publish(new OrderEvent(OrderEvent.Type.SHIPPED, "ORD-001", 5999.00));
        System.out.println();
        publisher.publish(new OrderEvent(OrderEvent.Type.CANCELLED, "ORD-002", 1299.00));

        // Unsubscribe analytics from PLACED
        System.out.println("\n--- After unsubscribing analytics from PLACED ---");
        publisher.unsubscribe(OrderEvent.Type.PLACED, analytics);
        publisher.publish(new OrderEvent(OrderEvent.Type.PLACED, "ORD-003", 3499.00));
    }
}
