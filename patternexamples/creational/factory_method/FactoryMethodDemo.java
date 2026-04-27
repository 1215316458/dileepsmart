package patternexamples.creational.factory_method;

/**
 * FACTORY METHOD PATTERN (GoF)
 * 
 * Intent: Define an interface for creating objects, but let SUBCLASSES decide which class to instantiate.
 *         The parent class defines the "what" (template), subclass defines the "which" (concrete type).
 * 
 * Key difference from Simple Factory:
 * - Simple Factory: one class with switch/if-else (your NotificationFactory.java)
 * - Factory Method: abstract method in parent, subclasses override to create specific objects
 * 
 * When to use:
 * - When a class can't anticipate which objects it needs to create
 * - When you want subclasses to specify the objects they create
 * - Framework code that delegates creation to application code
 * 
 * JVM/JDK examples:
 * - Collection.iterator() — ArrayList returns ArrayList$Itr, HashSet returns HashMap$KeyIterator
 * - Calendar.getInstance() — returns GregorianCalendar based on locale
 * - NumberFormat.getInstance()
 * 
 * Spring: @Bean methods in @Configuration are factory methods
 */

// ========== PRODUCT INTERFACE ==========
interface Notification {
    void send(String message);
    String getType();
}

// ========== CONCRETE PRODUCTS ==========
class EmailNotification implements Notification {
    public void send(String message) {
        System.out.println("[EMAIL] Sending: " + message);
    }
    public String getType() { return "Email"; }
}

class SMSNotification implements Notification {
    public void send(String message) {
        System.out.println("[SMS] Sending: " + message);
    }
    public String getType() { return "SMS"; }
}

class PushNotification implements Notification {
    public void send(String message) {
        System.out.println("[PUSH] Sending: " + message);
    }
    public String getType() { return "Push"; }
}

// ========== CREATOR (abstract) ==========
abstract class NotificationService {
    // FACTORY METHOD — subclasses decide which Notification to create
    protected abstract Notification createNotification();

    // Template logic that USES the factory method
    public void notifyUser(String userId, String message) {
        Notification notification = createNotification(); // Delegates to subclass
        System.out.println("Notifying user " + userId + " via " + notification.getType());
        notification.send(message);
    }
}

// ========== CONCRETE CREATORS ==========
class EmailNotificationService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new EmailNotification(); // This subclass decides: Email
    }
}

class SMSNotificationService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new SMSNotification(); // This subclass decides: SMS
    }
}

class PushNotificationService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new PushNotification(); // This subclass decides: Push
    }
}

// ========== WHAT BREAKS ==========
// 1. Adding new notification type (WhatsApp) → create WhatsAppNotification + WhatsAppNotificationService
//    No existing code modified → Open/Closed Principle satisfied
// 2. Without factory method: NotificationService would need switch/if-else → violates OCP
// 3. If createNotification() is not abstract → subclass might forget to override → wrong type created

public class FactoryMethodDemo {
    public static void main(String[] args) {
        // Client code works with abstract NotificationService — doesn't know concrete type
        NotificationService service;

        service = new EmailNotificationService();
        service.notifyUser("U001", "Your order has shipped!");

        service = new SMSNotificationService();
        service.notifyUser("U002", "OTP: 123456");

        service = new PushNotificationService();
        service.notifyUser("U003", "Flash sale starts now!");

        // In Spring: you'd use @Qualifier or @Profile to inject the right service
        // @Autowired @Qualifier("emailNotificationService") NotificationService service;
    }
}
