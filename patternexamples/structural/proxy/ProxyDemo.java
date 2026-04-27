package patternexamples.structural.proxy;

import java.util.HashMap;
import java.util.Map;

/**
 * PROXY PATTERN (GoF)
 * 
 * Intent: Provide a SURROGATE or placeholder for another object to control access to it.
 *         Same interface as the real object — client doesn't know it's talking to a proxy.
 * 
 * Types of Proxy:
 * 1. Virtual Proxy — lazy initialization (create expensive object only when needed)
 * 2. Protection Proxy — access control (check permissions before delegating)
 * 3. Caching Proxy — cache results to avoid repeated expensive operations
 * 4. Logging Proxy — log method calls before/after delegating
 * 5. Remote Proxy — represents object in different JVM/server (RMI)
 * 
 * JDK examples:
 * - java.lang.reflect.Proxy — dynamic proxy (creates proxy at runtime)
 * - java.rmi.* — remote method invocation proxy
 * 
 * Spring (HEAVILY uses proxy):
 * - @Transactional → CGLIB/JDK proxy wraps bean, manages transaction before/after
 * - @Cacheable → proxy checks cache before calling real method
 * - @Async → proxy submits method to thread pool
 * - @Secured / @PreAuthorize → proxy checks permissions
 * - AOP (Aspect-Oriented Programming) = proxy-based
 */

// ========== SUBJECT INTERFACE ==========
interface ProductService {
    String getProduct(String productId);
    void updateProduct(String productId, String data);
}

// ========== REAL SUBJECT (expensive operations) ==========
class ProductServiceImpl implements ProductService {
    @Override
    public String getProduct(String productId) {
        simulateDbCall();
        return "Product{id=" + productId + ", name='Laptop', price=75999}";
    }

    @Override
    public void updateProduct(String productId, String data) {
        simulateDbCall();
        System.out.println("  [DB] Updated product " + productId + ": " + data);
    }

    private void simulateDbCall() {
        System.out.println("  [DB] Executing database query... (slow)");
    }
}

// ========== CACHING PROXY (like Spring @Cacheable) ==========
class CachingProductProxy implements ProductService {
    private final ProductService realService;
    private final Map<String, String> cache = new HashMap<>();

    public CachingProductProxy(ProductService realService) {
        this.realService = realService;
    }

    @Override
    public String getProduct(String productId) {
        if (cache.containsKey(productId)) {
            System.out.println("  [CACHE HIT] Returning cached result for " + productId);
            return cache.get(productId);
        }
        System.out.println("  [CACHE MISS] Fetching from DB for " + productId);
        String result = realService.getProduct(productId);
        cache.put(productId, result);
        return result;
    }

    @Override
    public void updateProduct(String productId, String data) {
        realService.updateProduct(productId, data);
        cache.remove(productId); // Invalidate cache on write (like @CacheEvict)
    }
}

// ========== ACCESS CONTROL PROXY (like Spring @PreAuthorize) ==========
class SecuredProductProxy implements ProductService {
    private final ProductService realService;
    private final String currentUserRole;

    public SecuredProductProxy(ProductService realService, String currentUserRole) {
        this.realService = realService;
        this.currentUserRole = currentUserRole;
    }

    @Override
    public String getProduct(String productId) {
        // Everyone can read
        return realService.getProduct(productId);
    }

    @Override
    public void updateProduct(String productId, String data) {
        // Only ADMIN and SELLER can update
        if (!"ADMIN".equals(currentUserRole) && !"SELLER".equals(currentUserRole)) {
            throw new SecurityException("Access denied! Role " + currentUserRole + " cannot update products");
        }
        realService.updateProduct(productId, data);
    }
}

// ========== LOGGING PROXY (like Spring AOP @Around advice) ==========
class LoggingProductProxy implements ProductService {
    private final ProductService realService;

    public LoggingProductProxy(ProductService realService) {
        this.realService = realService;
    }

    @Override
    public String getProduct(String productId) {
        long start = System.currentTimeMillis();
        System.out.println("  [LOG] → getProduct(" + productId + ")");
        String result = realService.getProduct(productId);
        long elapsed = System.currentTimeMillis() - start;
        System.out.println("  [LOG] ← getProduct returned in " + elapsed + "ms");
        return result;
    }

    @Override
    public void updateProduct(String productId, String data) {
        long start = System.currentTimeMillis();
        System.out.println("  [LOG] → updateProduct(" + productId + ", " + data + ")");
        realService.updateProduct(productId, data);
        long elapsed = System.currentTimeMillis() - start;
        System.out.println("  [LOG] ← updateProduct completed in " + elapsed + "ms");
    }
}

// ========== WHAT BREAKS ==========
// 1. Proxy must implement SAME interface — if interface changes, all proxies must update
// 2. Stacking proxies: Logging(Caching(Secured(Real))) — order matters!
//    Security check should be FIRST (outermost), not after cache hit
// 3. Spring gotcha: calling @Transactional method from WITHIN same class bypasses proxy
//    Because this.method() doesn't go through proxy — only external calls do
// 4. CGLIB proxy can't proxy final classes/methods (Spring uses CGLIB by default since Spring Boot 2)

public class ProxyDemo {
    public static void main(String[] args) {
        ProductService realService = new ProductServiceImpl();

        // === Caching Proxy ===
        System.out.println("=== Caching Proxy ===");
        ProductService cached = new CachingProductProxy(realService);
        System.out.println(cached.getProduct("P001")); // Cache miss → DB call
        System.out.println(cached.getProduct("P001")); // Cache hit → no DB call
        cached.updateProduct("P001", "price=69999");   // Invalidates cache
        System.out.println(cached.getProduct("P001")); // Cache miss again

        // === Access Control Proxy ===
        System.out.println("\n=== Access Control Proxy ===");
        ProductService adminProxy = new SecuredProductProxy(realService, "ADMIN");
        adminProxy.updateProduct("P001", "price=59999"); // Allowed

        ProductService customerProxy = new SecuredProductProxy(realService, "CUSTOMER");
        try {
            customerProxy.updateProduct("P001", "price=0"); // Denied!
        } catch (SecurityException e) {
            System.out.println("  ❌ " + e.getMessage());
        }

        // === Stacked Proxies (like Spring's proxy chain) ===
        System.out.println("\n=== Stacked: Logging → Caching → Real ===");
        ProductService stacked = new LoggingProductProxy(new CachingProductProxy(realService));
        stacked.getProduct("P002"); // Log + Cache miss + DB
        stacked.getProduct("P002"); // Log + Cache hit (no DB)
    }
}
