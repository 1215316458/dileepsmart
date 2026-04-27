package patternexamples.behavioral.mediator;

import java.util.*;

/**
 * MEDIATOR PATTERN (GoF)
 * 
 * Intent: Define an object that ENCAPSULATES how a set of objects interact.
 *         Objects don't communicate directly — they go through the mediator.
 *         Reduces many-to-many relationships to one-to-many (star topology).
 * 
 * When to use:
 * - Multiple objects communicate in complex ways (chat room, air traffic control)
 * - You want to reduce coupling between components
 * - Centralize control logic that spans multiple objects
 * 
 * JDK examples:
 * - java.util.Timer — mediates between TimerTasks
 * - java.util.concurrent.Executor — mediates between task submitters and threads
 * 
 * Spring:
 * - DispatcherServlet — mediates between request, handler mapping, controller, view resolver
 * - ApplicationContext — mediates between beans (dependency injection)
 * - Spring Integration: MessageChannel mediates between endpoints
 */

// ========== MEDIATOR INTERFACE ==========
interface OrderMediator {
    void notify(String sender, String event, Map<String, Object> data);
    void register(String name, OrderComponent component);
}

// ========== COMPONENT BASE ==========
abstract class OrderComponent {
    protected OrderMediator mediator;
    protected final String name;

    public OrderComponent(String name) {
        this.name = name;
    }

    public void setMediator(OrderMediator mediator) {
        this.mediator = mediator;
    }
}

// ========== CONCRETE COMPONENTS (don't know about each other) ==========
class InventoryComponent extends OrderComponent {
    public InventoryComponent() { super("Inventory"); }

    public void reserveStock(String productId) {
        System.out.println("  [Inventory] Reserved stock for " + productId);
        mediator.notify(name, "STOCK_RESERVED", Map.of("productId", productId));
    }

    public void releaseStock(String productId) {
        System.out.println("  [Inventory] Released stock for " + productId);
    }

    public void onPaymentFailed(Map<String, Object> data) {
        releaseStock((String) data.get("productId"));
    }
}

class PaymentComponent extends OrderComponent {
    public PaymentComponent() { super("Payment"); }

    public void processPayment(String orderId, double amount) {
        System.out.println("  [Payment] Processing ₹" + amount + " for " + orderId);
        boolean success = amount < 100000; // Simulate: fails for large amounts
        if (success) {
            mediator.notify(name, "PAYMENT_SUCCESS", Map.of("orderId", orderId, "amount", amount));
        } else {
            mediator.notify(name, "PAYMENT_FAILED", Map.of("orderId", orderId));
        }
    }

    public void onStockReserved(Map<String, Object> data) {
        processPayment("ORD-001", 5999.0);
    }
}

class ShippingComponent extends OrderComponent {
    public ShippingComponent() { super("Shipping"); }

    public void createShipment(String orderId) {
        System.out.println("  [Shipping] Shipment created for " + orderId);
        mediator.notify(name, "SHIPPED", Map.of("orderId", orderId));
    }

    public void onPaymentSuccess(Map<String, Object> data) {
        createShipment((String) data.get("orderId"));
    }
}

class NotificationComponent extends OrderComponent {
    public NotificationComponent() { super("Notification"); }

    public void sendNotification(String message) {
        System.out.println("  [Notification] " + message);
    }

    public void onPaymentSuccess(Map<String, Object> data) {
        sendNotification("Payment confirmed for " + data.get("orderId"));
    }

    public void onShipped(Map<String, Object> data) {
        sendNotification("Order " + data.get("orderId") + " has been shipped!");
    }

    public void onPaymentFailed(Map<String, Object> data) {
        sendNotification("Payment failed for " + data.get("orderId") + ". Please retry.");
    }
}

// ========== CONCRETE MEDIATOR (knows all components and orchestrates) ==========
class OrderProcessingMediator implements OrderMediator {
    private final Map<String, OrderComponent> components = new HashMap<>();

    @Override
    public void register(String name, OrderComponent component) {
        components.put(name, component);
        component.setMediator(this);
    }

    @Override
    public void notify(String sender, String event, Map<String, Object> data) {
        System.out.println("  [Mediator] " + sender + " → " + event);

        switch (event) {
            case "STOCK_RESERVED":
                ((PaymentComponent) components.get("Payment")).onStockReserved(data);
                break;
            case "PAYMENT_SUCCESS":
                ((ShippingComponent) components.get("Shipping")).onPaymentSuccess(data);
                ((NotificationComponent) components.get("Notification")).onPaymentSuccess(data);
                break;
            case "PAYMENT_FAILED":
                ((InventoryComponent) components.get("Inventory")).onPaymentFailed(data);
                ((NotificationComponent) components.get("Notification")).onPaymentFailed(data);
                break;
            case "SHIPPED":
                ((NotificationComponent) components.get("Notification")).onShipped(data);
                break;
        }
    }
}

// ========== WHAT BREAKS ==========
// 1. Mediator becomes God object — too much logic centralized. Keep it thin (routing only)
// 2. Without mediator: Inventory calls Payment, Payment calls Shipping, Shipping calls Notification
//    → tight coupling, circular dependencies, hard to test
// 3. Single point of failure — mediator goes down, everything stops
// 4. Mediator vs Observer: Observer is decoupled (pub-sub), Mediator has explicit routing logic

public class MediatorDemo {
    public static void main(String[] args) {
        // Create mediator and components
        OrderProcessingMediator mediator = new OrderProcessingMediator();

        InventoryComponent inventory = new InventoryComponent();
        PaymentComponent payment = new PaymentComponent();
        ShippingComponent shipping = new ShippingComponent();
        NotificationComponent notification = new NotificationComponent();

        // Register all components with mediator
        mediator.register("Inventory", inventory);
        mediator.register("Payment", payment);
        mediator.register("Shipping", shipping);
        mediator.register("Notification", notification);

        // Trigger the chain — components communicate ONLY through mediator
        System.out.println("=== Order Processing (Success) ===");
        inventory.reserveStock("PROD-LAPTOP");
        // Mediator orchestrates: Stock Reserved → Payment → Payment Success → Shipping + Notification → Shipped → Notification
    }
}
