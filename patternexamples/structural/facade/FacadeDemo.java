package patternexamples.structural.facade;

/**
 * FACADE PATTERN (GoF)
 * 
 * Intent: Provide a SIMPLIFIED interface to a complex subsystem.
 *         Client talks to one class instead of coordinating 5-10 subsystem classes.
 * 
 * When to use:
 * - Complex subsystem with many classes (payment + inventory + shipping + notification)
 * - You want to reduce coupling between client and subsystem
 * - Layered architecture — each layer is a facade to the layer below
 * 
 * JDK examples:
 * - javax.faces.context.FacesContext — facade over servlet API
 * - java.net.URL — facade over protocol handlers, streams, connections
 * 
 * Spring:
 * - Spring JdbcTemplate — facade over JDBC (Connection, Statement, ResultSet)
 * - RestTemplate / WebClient — facade over HTTP client complexity
 * - @Service layer is a facade over @Repository layer
 */

// ========== COMPLEX SUBSYSTEMS ==========
class InventoryService {
    public boolean checkStock(String productId, int quantity) {
        System.out.println("  [Inventory] Checking stock for " + productId + " qty=" + quantity);
        return true; // Simulate available
    }

    public void reserveStock(String productId, int quantity) {
        System.out.println("  [Inventory] Reserved " + quantity + " units of " + productId);
    }

    public void releaseStock(String productId, int quantity) {
        System.out.println("  [Inventory] Released " + quantity + " units of " + productId);
    }
}

class PaymentService {
    public boolean validateCard(String cardNumber) {
        System.out.println("  [Payment] Validating card ending " + cardNumber.substring(cardNumber.length() - 4));
        return true;
    }

    public String processPayment(double amount, String cardNumber) {
        System.out.println("  [Payment] Charged ₹" + amount + " to card");
        return "TXN_" + System.currentTimeMillis();
    }

    public void refund(String transactionId) {
        System.out.println("  [Payment] Refunded transaction: " + transactionId);
    }
}

class ShippingService {
    public String calculateShipping(String address) {
        System.out.println("  [Shipping] Calculating shipping to: " + address);
        return "3-5 business days";
    }

    public String createShipment(String orderId, String address) {
        System.out.println("  [Shipping] Shipment created for order " + orderId);
        return "SHIP_" + System.currentTimeMillis();
    }
}

class NotificationService {
    public void sendOrderConfirmation(String email, String orderId) {
        System.out.println("  [Notification] Order confirmation sent to " + email + " for " + orderId);
    }

    public void sendShippingUpdate(String email, String trackingId) {
        System.out.println("  [Notification] Shipping update sent to " + email + ": " + trackingId);
    }
}

class FraudDetectionService {
    public boolean checkFraud(String userId, double amount) {
        System.out.println("  [Fraud] Checking user " + userId + " for amount ₹" + amount);
        return false; // No fraud detected
    }
}

// ========== FACADE — simplifies all the above into one method ==========
class OrderFacade {
    private final InventoryService inventory = new InventoryService();
    private final PaymentService payment = new PaymentService();
    private final ShippingService shipping = new ShippingService();
    private final NotificationService notification = new NotificationService();
    private final FraudDetectionService fraud = new FraudDetectionService();

    /**
     * Client calls ONE method instead of coordinating 5 services.
     * Facade handles the orchestration, error handling, and rollback.
     */
    public String placeOrder(String userId, String productId, int quantity,
                             double amount, String cardNumber, String address, String email) {
        System.out.println("=== Placing Order ===");

        // Step 1: Fraud check
        if (fraud.checkFraud(userId, amount)) {
            System.out.println("❌ Order rejected — fraud detected");
            return null;
        }

        // Step 2: Check inventory
        if (!inventory.checkStock(productId, quantity)) {
            System.out.println("❌ Order rejected — out of stock");
            return null;
        }

        // Step 3: Reserve stock
        inventory.reserveStock(productId, quantity);

        // Step 4: Process payment
        if (!payment.validateCard(cardNumber)) {
            inventory.releaseStock(productId, quantity); // Rollback
            System.out.println("❌ Order rejected — invalid card");
            return null;
        }
        String txnId = payment.processPayment(amount, cardNumber);

        // Step 5: Create shipment
        String orderId = "ORD_" + System.currentTimeMillis();
        String trackingId = shipping.createShipment(orderId, address);

        // Step 6: Notify
        notification.sendOrderConfirmation(email, orderId);
        notification.sendShippingUpdate(email, trackingId);

        System.out.println("✅ Order " + orderId + " placed successfully!");
        return orderId;
    }
}

// ========== WHAT BREAKS ==========
// 1. Without Facade: client must know about 5 services, call them in correct order, handle rollbacks
// 2. Facade becoming a "God class" — too much logic. Keep it thin — delegate to services
// 3. Facade doesn't PREVENT direct subsystem access — it's optional simplification, not enforcement
// 4. Testing: mock the facade for unit tests, use real subsystems for integration tests

public class FacadeDemo {
    public static void main(String[] args) {
        OrderFacade facade = new OrderFacade();

        // Client code is SIMPLE — one call does everything
        String orderId = facade.placeOrder(
            "USER_001", "PROD_LAPTOP", 1,
            75999.00, "4111111111111234",
            "123 Main St, Bangalore", "user@example.com"
        );

        System.out.println("\nReturned Order ID: " + orderId);
    }
}
