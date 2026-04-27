# Problem 1 — OOP, Design Patterns, Enums & Exceptions

## Interview Questions with Internals & Project References

---

### Q1: Why is BaseEntity an abstract class instead of an interface? What's the trade-off?

**One-line:** Abstract classes allow shared state (fields) and default behavior; interfaces can't hold instance state (pre-Java 8 default methods still can't hold fields).

**Detailed Explanation:**
`BaseEntity<ID>` in `models/BaseEntity.java` holds `id`, `createdAt`, `updatedAt` fields and provides concrete implementations of `equals()`, `hashCode()`, and `toString()`. An interface cannot hold instance fields — only `public static final` constants.

**Internals:**
- Abstract class → single inheritance, but can have constructors, fields, access modifiers
- Interface → multiple inheritance of type, but no state (fields are implicitly `public static final`)
- Java 8 default methods in interfaces still can't access instance state
- Abstract class constructor runs via `super()` chain — `BaseEntity()` sets `createdAt = LocalDateTime.now()`

**Code Reference:**
```java
// models/BaseEntity.java
public abstract class BaseEntity<ID> implements Serializable {
    private static final long serialVersionUID = 1L;
    protected ID id;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    public BaseEntity() {
        this.createdAt = LocalDateTime.now(); // constructor sets creation time
    }
}
```

**What breaks if you use an interface:**
- Can't store `id`, `createdAt`, `updatedAt` as instance fields
- Can't have a constructor that auto-sets `createdAt`
- Every subclass (Product, User, Order) would duplicate field declarations
- `equals()`/`hashCode()` based on `id` would be duplicated in every class

**Production Mapping:**
- Spring Data JPA: `@MappedSuperclass` on BaseEntity → same pattern, abstract class with `@Id`, `@CreatedDate`, `@LastModifiedDate`
- JPA requires entities to be classes (not interfaces) for proxy generation

---

### Q2: Explain the equals/hashCode contract in BaseEntity. What happens if you break it?

**One-line:** Objects that are `equals()` MUST have the same `hashCode()`; breaking this makes HashMap/HashSet lose entries silently.

**Detailed Explanation:**
`BaseEntity.equals()` compares by `id` field only. `hashCode()` uses `Objects.hash(id)`. This means two entities with the same `id` are considered equal regardless of other fields.

**Internals — How HashMap uses equals/hashCode:**
1. `map.put(key, value)` → calls `key.hashCode()` → computes bucket index: `hash & (n-1)`
2. If bucket is empty → insert directly
3. If bucket has entries → iterate linked list/tree, call `key.equals(existingKey)` on each
4. If `equals()` returns true → replace value; if false → append to chain
5. Java 8+: when chain length > 8 AND table size ≥ 64 → convert to Red-Black tree (O(log n) lookup)

**Code Reference:**
```java
// models/BaseEntity.java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;                          // identity check
    if (obj == null || getClass() != obj.getClass()) return false; // type check
    BaseEntity<?> that = (BaseEntity<?>) obj;
    return Objects.equals(id, that.id);                    // business key
}

@Override
public int hashCode() {
    return Objects.hash(id);
}
```

**What breaks:**
- If `equals()` says two objects are equal but `hashCode()` differs → HashMap puts them in different buckets → `map.get()` can't find the entry → silent data loss
- In `UserRepository`, the `store` is a `ConcurrentHashMap<ID, T>` — if `hashCode()` is broken, `findById()` returns `Optional.empty()` even though the entity exists
- `HashSet<String> emails` in `UserRepository` would fail duplicate detection

**Production Mapping:**
- JPA entities: always override `equals()`/`hashCode()` using business key (not auto-generated ID before persist)
- Hibernate proxies: use `getClass()` check carefully — `instanceof` vs `getClass()` matters with lazy loading

---

### Q3: Why does BaseEntity use StringBuilder in toString() instead of string concatenation?

**One-line:** StringBuilder avoids creating intermediate String objects; the compiler optimizes `+` to StringBuilder anyway in modern Java, but explicit StringBuilder is clearer for complex builds.

**Detailed Explanation:**
Each `+` on Strings creates a new String object (Strings are immutable). For simple cases, the compiler optimizes to StringBuilder. But in loops or complex concatenation, explicit StringBuilder is more predictable.

**Internals:**
- `String` is immutable → `"a" + "b"` creates a new String object on the heap
- `StringBuilder` maintains a mutable `char[]` buffer (default capacity 16), appends in-place
- When buffer is full → `Arrays.copyOf()` with new capacity = `oldCapacity * 2 + 2`
- `StringBuilder` is NOT thread-safe (vs `StringBuffer` which is synchronized)
- Java 9+ uses `invokedynamic` for string concatenation (`StringConcatFactory`) — even more optimized

**Code Reference:**
```java
// models/BaseEntity.java
@Override
public String toString() {
    return new StringBuilder(getClass().getSimpleName())
            .append("{id=").append(id)
            .append(", createdAt=").append(createdAt)
            .append(", updatedAt=").append(updatedAt)
            .append("}")
            .toString();
}
```

**What breaks:**
- In hot paths (logging every request), string concatenation in loops creates garbage for GC
- `StringBuffer` would add unnecessary synchronization overhead in single-threaded context

**Production Mapping:**
- Lombok `@ToString` generates similar StringBuilder code
- Logging frameworks (SLF4J): use `{}` placeholders to avoid string concatenation when log level is disabled

---

### Q4: Explain the Singleton pattern in IdGenerator. Why eager initialization? Why AtomicLong?

**One-line:** Eager singleton is thread-safe by JVM class loading guarantee; AtomicLong provides lock-free thread-safe ID generation via CAS.

**Detailed Explanation:**
`IdGenerator` uses eager initialization — the instance is created when the class is loaded. This is inherently thread-safe because the JVM guarantees class loading is synchronized.

**Internals — Singleton Variants:**
1. **Eager (your code):** `private static final INSTANCE = new IdGenerator()` — created at class load, thread-safe by JLS §12.4.2
2. **Lazy with synchronized:** `synchronized getInstance()` — thread-safe but slow (every call acquires lock)
3. **Double-checked locking:** `volatile` + `synchronized` block — fast after first init, but complex
4. **Enum singleton:** `enum IdGenerator { INSTANCE }` — best, handles serialization/reflection attacks
5. **Bill Pugh (holder pattern):** inner static class — lazy + thread-safe without synchronized

**Internals — AtomicLong:**
- Uses `sun.misc.Unsafe.compareAndSwapLong()` → maps to CPU `CMPXCHG` instruction
- CAS loop: read current → compute new → attempt swap → retry if another thread changed it
- No locks, no context switches → much faster than `synchronized` under contention
- `getAndIncrement()` internally does: `do { old = get(); } while (!compareAndSet(old, old + 1)); return old;`

**Code Reference:**
```java
// util/IdGenerator.java
public class IdGenerator {
    private static final IdGenerator INSTANCE = new IdGenerator(); // eager
    private AtomicLong id = new AtomicLong(1L);                   // lock-free counter

    private IdGenerator() {}  // private constructor prevents external instantiation

    public static IdGenerator getInstance() { return INSTANCE; }

    public long nextId() { return id.getAndIncrement(); } // CAS-based increment
}
```

**What breaks:**
- Without `private` constructor → anyone can `new IdGenerator()` → duplicate IDs
- Using `long` instead of `AtomicLong` → race condition: two threads read same value, both increment to same ID
- Lazy singleton without proper synchronization → two instances created under concurrent access

**Production Mapping:**
- Spring beans are singletons by default (`@Scope("singleton")`)
- Database sequences / UUID generators replace in-memory ID generation
- Twitter Snowflake / ULID for distributed unique IDs

---

### Q5: Explain the Builder pattern in Order. Why not use a constructor with many parameters?

**One-line:** Builder provides readable, flexible object construction with optional parameters and enforces immutability by making the constructor private.

**Detailed Explanation:**
`Order` has a private constructor that only accepts a `Builder`. The Builder collects parameters via fluent methods, then `build()` creates the Order. This avoids telescoping constructors (constructors with increasing parameter counts).

**Internals:**
- Private constructor → only `Builder.build()` can create an Order
- Builder is a static inner class → can access Order's private constructor
- Fluent API: each setter returns `this` → enables method chaining
- `Order.Builder(userId)` → required parameter in Builder constructor; optional params via methods
- `status` is always `PENDING` on creation → enforced invariant, not settable by caller

**Code Reference:**
```java
// models/Order.java
private Order(Builder builder) {
    this.setId(IdGenerator.getInstance().nextId());
    this.userId = builder.userId;
    this.userRole = builder.userRole;
    this.items = builder.items;
    this.shippingAddress = builder.shippingAddress;
    this.status = OrderStatus.PENDING;        // invariant: always starts PENDING
    this.totalAmount = calculateTotal();       // derived field
}

public static class Builder {
    private Long userId;                       // required
    private Role userRole = Role.CUSTOMER;     // default value
    private List<CartItem> items = new ArrayList<>();
    private String shippingAddress;

    public Builder(Long userId) { this.userId = userId; }  // required in constructor

    public Builder userRole(Role userRole) {
        this.userRole = userRole;
        return this;                           // fluent API
    }
    // ... other setters return this
    public Order build() { return new Order(this); }
}
```

**Usage:**
```java
Order order = new Order.Builder(userId)
    .userRole(Role.CUSTOMER)
    .items(cartItems)
    .shippingAddress("Gachibowli")
    .build();
```

**What breaks:**
- Without Builder: `new Order(userId, role, items, address, null, null)` — which null is which?
- Public constructor → caller could set `status = DELIVERED` on creation, bypassing state machine
- Without default values → every caller must specify all parameters

**Production Mapping:**
- Lombok `@Builder` generates this exact pattern
- Spring's `ResponseEntity.ok().body(data).build()`
- `CompletableFuture` pipeline is conceptually similar — chained construction of async operations

---

### Q6: Explain the Strategy pattern with PricingStrategy. How does it achieve Open/Closed Principle?

**One-line:** Strategy encapsulates interchangeable algorithms behind an interface; new pricing rules are added by creating new classes, not modifying existing ones.

**Detailed Explanation:**
`PricingStrategy` is an interface with one method: `calculatePrice(Product, int)`. Three implementations exist: `RegularPricing`, `PremiumUserPricing`, `BulkPricing`. `PricingContext` holds a reference to the current strategy and delegates to it.

**Internals — How polymorphism works at JVM level:**
1. `PricingStrategy strategy = new BulkPricing()` → reference type is interface, object type is concrete
2. `strategy.calculatePrice(...)` → JVM uses `invokeinterface` bytecode
3. JVM looks up the method in the object's actual class vtable (virtual method table)
4. After enough calls, JIT compiler inlines the method if it detects monomorphic call site (only one implementation used)
5. If multiple implementations used → megamorphic dispatch, slower

**Code Reference:**
```java
// patterns/PricingStrategy.java
public interface PricingStrategy {
    BigDecimal calculatePrice(Product product, int quantity);
}

// patterns/BulkPricing.java
public class BulkPricing implements PricingStrategy {
    @Override
    public BigDecimal calculatePrice(Product product, int quantity) {
        if (quantity > 10) {
            return product.getPrice().multiply(BigDecimal.valueOf(quantity * 0.9));
        }
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}

// patterns/PricingContext.java — the context that delegates
public class PricingContext {
    private PricingStrategy pricingStrategy;
    public PricingContext(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;  // swap at runtime
    }
    public BigDecimal calculatePrice(Product product, int quantity) {
        return pricingStrategy.calculatePrice(product, quantity);
    }
}
```

**What breaks without Strategy:**
```java
// Anti-pattern: if-else chain that violates Open/Closed
if (userType == "premium") { price = price * 0.95; }
else if (userType == "bulk") { price = quantity > 10 ? price * 0.9 : price; }
// Adding new pricing = modifying this method = risk of breaking existing logic
```

**Production Mapping:**
- Spring: `@Autowired List<PricingStrategy>` + `@Qualifier` to inject specific strategy
- Payment gateways: `PaymentStrategy` → Stripe, PayPal, RazorPay implementations
- Spring Security: `AuthenticationProvider` is a strategy pattern

---

### Q7: Explain the Observer pattern in InMemoryEventPublisher. Why EnumMap?

**One-line:** Observer decouples event producers from consumers; EnumMap is optimized for enum keys using a fixed-size array indexed by ordinal.

**Detailed Explanation:**
`InMemoryEventPublisher` maintains a map of `EventType → List<EventListener>`. When an event is published, all subscribers for that event type are notified. This decouples the order service from notification, logging, analytics, etc.

**Internals — EnumMap:**
- Backed by `Object[]` array of size = number of enum constants
- Key lookup: `array[enumConstant.ordinal()]` → O(1), no hashing needed
- No hash collisions possible → faster than HashMap for enum keys
- Memory: compact, no Entry objects, no linked lists
- `computeIfAbsent(eventType, k -> new ArrayList<>())` → atomically creates list if absent

**Code Reference:**
```java
// patterns/InMemoryEventPublisher.java
public class InMemoryEventPublisher implements EventPublisher {
    private final Map<EventType, List<EventListener>> listeners = new EnumMap<>(EventType.class);

    @Override
    public void subscribe(EventType eventType, EventListener listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    @Override
    public void publish(Event event) {
        List<EventListener> subscribers = listeners.get(event.getEventType());
        if (subscribers != null) {
            for (EventListener listener : subscribers) {
                listener.onEvent(event);  // notify each subscriber
            }
        }
    }
}
```

**What breaks:**
- Using `HashMap<EventType, ...>` instead of `EnumMap` → works but wastes memory (Entry objects, hash table overhead)
- Synchronous notification → if one listener throws, remaining listeners are skipped
- No error handling → one bad listener crashes the entire publish cycle
- Not thread-safe → concurrent subscribe + publish can cause ConcurrentModificationException

**Production Mapping:**
- Spring `@EventListener` / `ApplicationEventPublisher` → same pattern, framework-managed
- Kafka: each `EventType` → Kafka topic, listeners → consumer groups
- AWS SNS/SQS: publish to SNS topic, SQS queues subscribe

---

### Q8: Explain the OrderStatus enum state machine. Why use a static block? Why EnumSet?

**One-line:** Static block initializes transitions because enum constants can't reference each other in constructors (forward reference); EnumSet is a bit-vector optimized for enum elements.

**Detailed Explanation:**
`OrderStatus` defines valid state transitions: PENDING → CONFIRMED/CANCELLED, CONFIRMED → PROCESSING/CANCELLED, etc. The `allowedTransitions` field uses `EnumSet` and is initialized in a `static` block.

**Internals — Why static block is required:**
- Enum constants are created in declaration order: PENDING first, then CONFIRMED, etc.
- In PENDING's constructor, CONFIRMED doesn't exist yet → can't reference it
- Static block runs AFTER all constants are created → safe to reference any constant
- This is a Java language constraint: enum constant initialization happens before static initialization

**Internals — EnumSet:**
- For enums with ≤ 64 constants: `RegularEnumSet` backed by a single `long` (64 bits)
- Each enum constant = one bit position (by ordinal)
- `contains()` = bitwise AND: `(elements & (1L << ordinal)) != 0` → O(1)
- `add()` = bitwise OR: `elements |= (1L << ordinal)` → O(1)
- `EnumSet.of(CONFIRMED, CANCELLED)` → sets bits at positions 1 and 5
- `EnumSet.noneOf(OrderStatus.class)` → all bits zero → empty set

**Code Reference:**
```java
// enums/OrderStatus.java
public enum OrderStatus {
    PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED;

    private Set<OrderStatus> allowedTransitions;

    static {
        PENDING.allowedTransitions = EnumSet.of(CONFIRMED, CANCELLED);
        CONFIRMED.allowedTransitions = EnumSet.of(PROCESSING, CANCELLED);
        PROCESSING.allowedTransitions = EnumSet.of(SHIPPED, CANCELLED);
        SHIPPED.allowedTransitions = EnumSet.of(DELIVERED);
        DELIVERED.allowedTransitions = EnumSet.noneOf(OrderStatus.class);
        CANCELLED.allowedTransitions = EnumSet.noneOf(OrderStatus.class);
    }

    public boolean canTransitionTo(OrderStatus next) {
        return allowedTransitions.contains(next);  // bit check: O(1)
    }
}

// models/Order.java — uses the state machine
public void transitionTo(OrderStatus next) {
    if (!this.status.canTransitionTo(next)) {
        throw new InvalidOrderStateException(
            "Cannot transition from " + this.status + " to " + next
        );
    }
    this.status = next;
}
```

**What breaks:**
- Without state machine → caller can set `PENDING → DELIVERED` directly, skipping payment/shipping
- Using `HashSet` instead of `EnumSet` → works but wastes memory (Entry objects vs single long)
- Without static block → compilation error or null transitions

**Production Mapping:**
- Spring State Machine: `StateMachineConfigurer` with transitions
- Database: `status` column with CHECK constraint or application-level validation
- Microservices: Saga pattern — each state transition = a step in the saga

---

### Q9: Explain the Category enum with fields and the fromString() method. Why return Optional?

**One-line:** Enums with fields model fixed sets of domain values with associated data; Optional.fromString avoids null returns and forces callers to handle the "not found" case.

**Detailed Explanation:**
`Category` has `displayName` and `taxRate` fields. The `fromString()` method converts a string to a Category enum, returning `Optional.empty()` if no match is found.

**Internals — Enum with fields:**
- Each enum constant is a `public static final` instance of the enum class
- `ELECTRONICS("electronics category", 10.2)` → calls the private constructor
- Enum constants are stored in a synthetic `$VALUES` array
- `values()` returns a clone of `$VALUES` (new array each call — cache it if called frequently)
- `ordinal()` returns the declaration position (0, 1, 2, 3)

**Code Reference:**
```java
// enums/Category.java
public enum Category {
    ELECTRONICS("electronics category", 10.2),
    CLOTHING("fashion category", 15.6),
    BOOKS("kindle category", 5.4),
    FOOD("Eat and dine category", 18.2);

    private final String displayName;
    private final double taxRate;

    Category(String displayName, double taxRate) {
        this.displayName = displayName;
        this.taxRate = taxRate;
    }

    public static Optional<Category> fromString(String name) {
        for (Category category : values()) {
            if (category.name().equalsIgnoreCase(name)) {
                return Optional.of(category);
            }
        }
        return Optional.empty();  // not null!
    }
}
```

**What breaks:**
- Returning `null` instead of `Optional.empty()` → callers forget null check → NullPointerException
- Using `valueOf()` directly → throws `IllegalArgumentException` for invalid names (no graceful handling)
- Storing `taxRate` as `double` → floating point precision issues for financial calculations (should use `BigDecimal`)

**Production Mapping:**
- JPA: `@Enumerated(EnumType.STRING)` to store enum name in DB (not ordinal — ordinal breaks if you reorder)
- Jackson: `@JsonCreator` on `fromString()` for JSON deserialization
- Spring: custom `Converter<String, Category>` for request parameter binding

---

### Q10: Explain the exception hierarchy. Why extend RuntimeException? Why error codes?

**One-line:** Unchecked exceptions (RuntimeException) don't force callers to catch/declare; error codes enable programmatic error handling and API error responses.

**Detailed Explanation:**
`EcommerceException` extends `RuntimeException` (unchecked) and adds an `errorCode` field. Specific exceptions like `ProductNotFoundException("PRODUCT_001", message)` carry domain-specific error codes.

**Internals — Checked vs Unchecked:**
- `Exception` (checked) → compiler forces `try-catch` or `throws` declaration
- `RuntimeException` (unchecked) → no compile-time enforcement
- Rule of thumb: checked for recoverable conditions, unchecked for programming errors
- In modern Java/Spring: unchecked exceptions are preferred — checked exceptions leak implementation details across layers

**Code Reference:**
```java
// exceptions/EcommerceException.java
public abstract class EcommerceException extends RuntimeException {
    private final String errorCode;
    public EcommerceException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}

// exceptions/ProductNotFoundException.java
public class ProductNotFoundException extends EcommerceException {
    public ProductNotFoundException(String message) {
        super("PRODUCT_001", message);  // fixed error code per exception type
    }
}

// exceptions/DuplicateEmailException.java → "USER_001"
// exceptions/InsufficientStockException.java → "PRODUCT_002"
// exceptions/InvalidOrderStateException.java → "ORDER_001"
// exceptions/PaymentFailedException.java → "PAYMENT_001"
// exceptions/UnauthorizedException.java → "AUTH_001"
```

**What breaks:**
- Using checked exceptions → every method in the call chain must declare `throws` → cluttered signatures
- Without error codes → API consumers can only parse error messages (fragile, breaks with message changes)
- Without abstract base class → no common type to catch all domain exceptions: `catch (EcommerceException e)`
- Catching `Exception` or `Throwable` → swallows system errors like `OutOfMemoryError`

**Production Mapping:**
- Spring `@ControllerAdvice` + `@ExceptionHandler(EcommerceException.class)` → maps to HTTP status codes
- Error codes → REST API error response: `{"errorCode": "PRODUCT_001", "message": "..."}`
- `ProductNotFoundException` → HTTP 404, `UnauthorizedException` → HTTP 401
- Microservices: error codes help trace which service generated the error

---

### Q11: Explain the Factory pattern in NotificationFactory. How is it different from Abstract Factory?

**One-line:** Simple Factory uses a static method to create objects based on input; Abstract Factory creates families of related objects through an interface.

**Code Reference:**
```java
// patterns/NotificationFactory.java
public class NotificationFactory {
    public static String create(EventType eventType) {
        switch (eventType) {
            case ORDER_PLACED:  return "Your Order has been placed Successfully";
            case ORDER_SHIPPED: return "Your Order has been shipped";
            case STOCK_LOW:     return "Stock is low";
            case USER_REGISTERED: return "User is registered successfully";
            default: return "Exception in event type";
        }
    }
}
```

**What breaks:**
- Adding a new `EventType` without updating the switch → falls to default → wrong message silently
- No compile-time safety — unlike enum methods or Strategy pattern

**Production Mapping:**
- Spring: `BeanFactory` / `ApplicationContext` is a factory
- `ResponseEntity` factory methods: `ResponseEntity.ok()`, `ResponseEntity.notFound()`

---

### Q12: Why does Product implement Comparable and also define static Comparators?

**One-line:** `Comparable` defines the natural ordering (by name); static `Comparator` fields provide alternative orderings (by price, stock, date) without modifying the class.

**Internals:**
- `Comparable<Product>` → `compareTo()` → used by `Collections.sort()`, `TreeMap`, `TreeSet` by default
- `Comparator.comparing(Product::getPrice)` → creates a Comparator using method reference → internally calls `getPrice()` and compares results
- `Comparator.comparingInt()` → avoids boxing int to Integer (performance)
- You can chain: `BY_PRICE.thenComparing(BY_STOCK)` → sort by price, then by stock for ties

**Code Reference:**
```java
// models/Product.java
public class Product extends BaseEntity<Long> implements Comparable<Product> {
    public static final Comparator<Product> BY_PRICE = Comparator.comparing(Product::getPrice);
    public static final Comparator<Product> BY_STOCK = Comparator.comparingInt(Product::getStock);
    public static final Comparator<Product> BY_CREATED_DATE = Comparator.comparing(Product::getCreatedAt);

    @Override
    public int compareTo(Product other) {
        return this.name.compareTo(other.name);  // natural ordering: alphabetical
    }
}
```

**Production Mapping:**
- JPA: `ORDER BY` in JPQL/SQL replaces in-memory sorting
- Spring Data: `Sort.by("price")` in repository methods

---

### Q13: Why is the password field in User marked as transient?

**One-line:** `transient` excludes the field from Java serialization, preventing sensitive data from being written to disk or transmitted over the network.

**Internals:**
- `ObjectOutputStream.writeObject()` skips `transient` fields
- After deserialization, `transient` fields are set to their default value (`null` for objects, `0` for primitives)
- `BaseEntity implements Serializable` → all subclasses are serializable
- `serialVersionUID` ensures version compatibility during deserialization

**Code Reference:**
```java
// models/User.java
public class User extends BaseEntity<Long> {
    private String username;
    private String email;
    private transient String password; // excluded from serialization
    private Role role;
}
```

**What breaks:**
- Without `transient` → password written to file in `DataPersistence.serialize()` → security vulnerability
- After deserialization → `password` is `null` → must re-authenticate

**Production Mapping:**
- Jackson: `@JsonIgnore` on password field → excluded from JSON serialization
- Spring Security: `BCryptPasswordEncoder` → store hash, never the raw password
- JPA: `@Column` still persists to DB, but `transient` (Java keyword) or `@Transient` (JPA) excludes from persistence

---

### Q14: Explain the generics in BaseEntity<ID>. What is type erasure?

**One-line:** `BaseEntity<ID>` allows subclasses to specify their ID type (Long, String, UUID); at runtime, generics are erased to Object — the JVM doesn't know about type parameters.

**Internals — Type Erasure:**
1. Compiler checks type safety at compile time
2. Compiler erases type parameters: `BaseEntity<Long>` → `BaseEntity` (raw type)
3. Compiler inserts casts: `(Long) entity.getId()` wherever needed
4. At runtime: `BaseEntity<Long>` and `BaseEntity<String>` are the same class
5. You can't do `new T()`, `instanceof T`, or `T.class` because T doesn't exist at runtime

**Code Reference:**
```java
// models/BaseEntity.java
public abstract class BaseEntity<ID> implements Serializable {
    protected ID id;  // at runtime, this is just Object

    // Wildcard in equals: BaseEntity<?> — accepts any type parameter
    public boolean equals(Object obj) {
        BaseEntity<?> that = (BaseEntity<?>) obj;  // unbounded wildcard
        return Objects.equals(id, that.id);
    }
}

// Product extends BaseEntity<Long> → ID is bound to Long at compile time
// Repository<T extends BaseEntity<ID>, ID> → bounded type parameter
```

**What breaks:**
- Without generics → `BaseEntity` with `Object id` → callers must cast: `(Long) entity.getId()`
- Wrong cast → `ClassCastException` at runtime (not caught at compile time)
- `List<Product>` and `List<Order>` are both `List` at runtime → can't overload methods by generic type

**Production Mapping:**
- Spring Data: `JpaRepository<Product, Long>` → same pattern
- Jackson: `TypeReference<List<Product>>` to preserve generic type info for deserialization
