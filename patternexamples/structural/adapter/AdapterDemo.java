package patternexamples.structural.adapter;

/**
 * ADAPTER PATTERN (GoF)
 * 
 * Intent: Convert the interface of a class into another interface clients expect.
 *         Makes incompatible interfaces work together — the "translator" between two systems.
 * 
 * Two types:
 * - Object Adapter: uses composition (holds reference to adaptee) — preferred in Java
 * - Class Adapter: uses inheritance (extends adaptee) — requires multiple inheritance (not in Java)
 * 
 * When to use:
 * - Integrating third-party library with different interface
 * - Legacy system migration — wrap old API with new interface
 * - Unifying multiple payment gateways under one interface
 * 
 * JDK examples:
 * - Arrays.asList(array) — adapts array to List interface
 * - InputStreamReader — adapts InputStream (bytes) to Reader (chars)
 * - Collections.enumeration() — adapts Iterator to Enumeration
 * 
 * Spring: HandlerAdapter — adapts different handler types to DispatcherServlet
 */

// ========== TARGET INTERFACE (what our app expects) ==========
interface PaymentProcessor {
    boolean charge(String orderId, double amount);
    boolean refund(String transactionId, double amount);
    String getProviderName();
}

// ========== ADAPTEE 1: Stripe-like API (different interface) ==========
class StripeAPI {
    // Stripe uses different method names and parameter types
    public String createCharge(int amountInCents, String currency, String description) {
        System.out.println("[Stripe] Charging " + amountInCents + " cents: " + description);
        return "stripe_txn_" + System.currentTimeMillis();
    }

    public boolean reverseCharge(String chargeId) {
        System.out.println("[Stripe] Reversing charge: " + chargeId);
        return true;
    }
}

// ========== ADAPTEE 2: PayPal-like API (completely different interface) ==========
class PayPalSDK {
    private boolean connected = false;

    public void connect(String merchantId) {
        System.out.println("[PayPal] Connected as merchant: " + merchantId);
        connected = true;
    }

    public String sendPayment(String recipient, double amount) {
        if (!connected) throw new RuntimeException("Not connected!");
        System.out.println("[PayPal] Sending $" + amount + " to " + recipient);
        return "pp_" + System.currentTimeMillis();
    }

    public boolean issueRefund(String paymentId, double amount) {
        System.out.println("[PayPal] Refunding $" + amount + " for payment: " + paymentId);
        return true;
    }
}

// ========== ADAPTER 1: Stripe → PaymentProcessor ==========
class StripeAdapter implements PaymentProcessor {
    private final StripeAPI stripe; // Composition — holds adaptee

    public StripeAdapter(StripeAPI stripe) {
        this.stripe = stripe;
    }

    @Override
    public boolean charge(String orderId, double amount) {
        // Translate: our dollars → Stripe's cents, our orderId → Stripe's description
        int cents = (int) (amount * 100);
        String txnId = stripe.createCharge(cents, "USD", "Order: " + orderId);
        return txnId != null;
    }

    @Override
    public boolean refund(String transactionId, double amount) {
        return stripe.reverseCharge(transactionId);
    }

    @Override
    public String getProviderName() { return "Stripe"; }
}

// ========== ADAPTER 2: PayPal → PaymentProcessor ==========
class PayPalAdapter implements PaymentProcessor {
    private final PayPalSDK paypal;

    public PayPalAdapter(PayPalSDK paypal, String merchantId) {
        this.paypal = paypal;
        this.paypal.connect(merchantId); // Adapter handles setup
    }

    @Override
    public boolean charge(String orderId, double amount) {
        String paymentId = paypal.sendPayment(orderId, amount);
        return paymentId != null;
    }

    @Override
    public boolean refund(String transactionId, double amount) {
        return paypal.issueRefund(transactionId, amount);
    }

    @Override
    public String getProviderName() { return "PayPal"; }
}

// ========== CLIENT — works with PaymentProcessor only ==========
class CheckoutService {
    private final PaymentProcessor processor;

    public CheckoutService(PaymentProcessor processor) {
        this.processor = processor;
    }

    public void checkout(String orderId, double amount) {
        System.out.println("Processing via " + processor.getProviderName());
        boolean success = processor.charge(orderId, amount);
        System.out.println("Payment " + (success ? "SUCCESS" : "FAILED"));
    }
}

// ========== WHAT BREAKS ==========
// 1. Without adapter: CheckoutService needs if/else for each provider → violates OCP
// 2. Stripe changes API → only StripeAdapter changes, CheckoutService untouched
// 3. Adding RazorPay → create RazorPayAdapter, no existing code modified

public class AdapterDemo {
    public static void main(String[] args) {
        // Stripe checkout
        PaymentProcessor stripe = new StripeAdapter(new StripeAPI());
        CheckoutService stripeCheckout = new CheckoutService(stripe);
        stripeCheckout.checkout("ORD-001", 759.99);

        System.out.println();

        // PayPal checkout — same client code, different adapter
        PaymentProcessor paypal = new PayPalAdapter(new PayPalSDK(), "MERCHANT_123");
        CheckoutService paypalCheckout = new CheckoutService(paypal);
        paypalCheckout.checkout("ORD-002", 499.00);
    }
}
