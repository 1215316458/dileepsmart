# Problem 2 — Collections, Generics, Serialization & Repository Pattern

## Interview Questions with Internals & Project References

---

### Q1: Explain the Repository interface generics: `Repository<T extends BaseEntity<ID>, ID>`. What is a bounded type parameter?

**One-line:** `T extends BaseEntity<ID>` constrains T to only accept BaseEntity subclasses, ensuring type safety — you can't create a `Repository<String, Long>`.

**Detailed Explanation:**
The bound `T extends BaseEntity<ID>` means:
- T must be a subclass of BaseEntity (or BaseEntity itself)
- The compiler knows T has `getId()`, `getCreatedAt()`, etc.
- Without the bound, T would be erased to Object — no access to entity methods

**Internals — PECS (Producer Extends, Consumer Super):**
- `<T extends BaseEntity<ID>>` → upper bound → T produces BaseEntity behavior
- `<? extends Product>` → read-only (producer) — can get Product out, can't put in
- `<? super Product>` → write-only (consumer) — can put Product in, can't get specific type out
- `List<? extends Number>` → can read as Number, can't add (compiler doesn't know exact type)

**Code Reference:**
```java
// repositories/Repository.java
public interface Repository<T extends BaseEntity<ID>, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void deleteById(ID id);
    boolean existsById(ID id);
    long count();
}

// repositories/InMemoryRepository.java
public abstract class InMemoryRepository<T extends BaseEntity<ID>, ID> implements Repository<T, ID> {
    protected Map<ID, T> store = new ConcurrentHashMap<>();
    // T is guaranteed to have getId() because of the bound
}
```

**What breaks:**
- Without bound: `Repository<String, Long>` compiles → `String` has no `getId()` → runtime error
- Using raw types: `Repository repo = new ProductRepository()` → loses type safety, unchecked warnings

**Production Mapping:**
- Spring Data: `JpaRepository<T, ID>` — exact same pattern
- `CrudRepository<Product, Long>` → T=Product, ID=Long

---

### Q2: Why does InMemoryRepository use ConcurrentHashMap? Explain its internals vs HashMap.

**One-line:** ConcurrentHashMap allows concurrent reads and writes without locking the entire map; it uses segment-level (Java 7) or node-level (Java 8+) locking.

**Detailed Explanation:**
Multiple threads (web requests) may read/write products simultaneously. `HashMap` is not thread-safe — concurrent modification can cause infinite loops (Java 7 linked list cycle) or lost updates.

**Internals — HashMap (NOT thread-safe):**
1. Array of `Node<K,V>[]` (default size 16)
2. `put(key, value)`: `hash(key) & (n-1)` → bucket index
3. Collision → linked list (Java 7) or linked list → Red-Black tree when chain > 8 (Java 8+)
4. Load factor 0.75 → resize (double) when 75% full
5. Resize: create new array, rehash ALL entries → O(n), not thread-safe

**Internals — ConcurrentHashMap (Java 8+):**
1. Same `Node[]` array structure
2. `put()`: if bucket empty → CAS (compare-and-swap) to insert → no lock
3. `put()`: if bucket occupied → `synchronized(firstNodeInBucket)` → lock only that bucket
4. Reads (`get()`) are lock-free — uses `volatile` reads on node values
5. No null keys or values allowed (unlike HashMap)
6. `size()` is approximate under concurrency — uses `CounterCell[]` (like LongAdder)
7. `computeIfAbsent()`, `merge()` are atomic operations

**Code Reference:**
```java
// repositories/InMemoryRepository.java
protected Map<ID, T> store = new ConcurrentHashMap<>();

@Override
public T save(T entity) {
    store.put(entity.getId(), entity);  // thread-safe put
    return entity;
}

@Override
public Optional<T> findById(ID id) {
    return Optional.ofNullable(store.get(id));  // lock-free read
}

@Override
public List<T> findAll() {
    return new ArrayList<>(store.values());  // snapshot of values
}
```

**What breaks with HashMap:**
- Two threads call `save()` simultaneously → both trigger resize → infinite loop (Java 7) or lost entries
- `Collections.synchronizedMap(new HashMap<>())` → locks entire map on every operation → poor concurrency
- `Hashtable` → same problem, synchronized on every method

**Production Mapping:**
- ConcurrentHashMap → Redis (distributed concurrent key-value store)
- Spring Data JPA → database handles concurrency via transactions and row-level locking

---

### Q3: Explain TreeMap in ProductRepository. How does subMap work for range queries?

**One-line:** TreeMap is a Red-Black tree that keeps keys sorted; subMap returns a view of entries within a key range in O(log n) time.

**Detailed Explanation:**
`ProductRepository` maintains a `TreeMap<BigDecimal, List<Product>>` as a price index. This enables efficient range queries like "find all products between $50 and $100" without scanning all products.

**Internals — Red-Black Tree:**
1. Self-balancing BST with color property (red/black) on each node
2. Guarantees: height ≤ 2 * log₂(n+1) → O(log n) for get/put/remove
3. Rotations (left/right) + recoloring maintain balance after insert/delete
4. `subMap(fromKey, toKey)` → walks tree from fromKey to toKey → O(log n + k) where k = results
5. `subMap()` returns a VIEW — changes to the view affect the original map

**Code Reference:**
```java
// repositories/ProductRepository.java
private final TreeMap<BigDecimal, List<Product>> priceIndex = new TreeMap<>();

@Override
public Product save(Product entity) {
    super.save(entity);
    // Maintain price index
    priceIndex.computeIfAbsent(entity.getPrice(), k -> new ArrayList<>()).add(entity);
    return entity;
}

public List<Product> findByPriceRange(BigDecimal min, BigDecimal max) {
    // subMap(fromKey, inclusive, toKey, inclusive) → sorted entries in range
    return priceIndex.subMap(min, true, max, true)
            .values().stream()
            .flatMap(List::stream)    // flatten List<List<Product>> → List<Product>
            .collect(Collectors.toList());
}
```

**Internals — subMap:**
- `subMap(50, true, 100, true)` → finds node with key ≥ 50 (O(log n)), iterates in-order until key > 100
- Returns a `NavigableMap` view — backed by the original tree
- `headMap(key)` → all entries < key; `tailMap(key)` → all entries ≥ key

**What breaks:**
- Using HashMap for price index → must scan ALL entries for range query → O(n)
- Not updating priceIndex on price change → stale index, wrong query results
- `subMap()` view is live — if you modify it, the original TreeMap changes too

**Production Mapping:**
- Database: `SELECT * FROM products WHERE price BETWEEN ? AND ?` with B-tree index
- Redis: `ZRANGEBYSCORE` on sorted sets
- Elasticsearch: range queries on numeric fields

---

### Q4: Explain LinkedHashMap in OrderRepository. Why preserve insertion order?

**One-line:** LinkedHashMap maintains a doubly-linked list across all entries, preserving insertion order — orders are returned chronologically.

**Detailed Explanation:**
`OrderRepository` uses `LinkedHashMap` as its store so that `findAll()` returns orders in the order they were created, which is important for order history display.

**Internals — LinkedHashMap:**
1. Extends HashMap — same hash table structure
2. Each entry has `before` and `after` pointers → doubly-linked list
3. `put()` → HashMap insert + append to linked list tail
4. Iteration follows linked list → insertion order (not hash order)
5. Can also be configured for access order: `new LinkedHashMap<>(16, 0.75f, true)` → LRU cache
6. `removeEldestEntry()` override → auto-evict oldest entry when size exceeds limit

**Code Reference:**
```java
// repositories/OrderRepository.java
public OrderRepository() {
    this.store = new LinkedHashMap<>();  // insertion order preserved
    this.processingQueue = new PriorityQueue<>(
        Comparator.comparingInt(order -> order.getUserRole().ordinal())
    );
}
```

**What breaks:**
- Using `HashMap` → `findAll()` returns orders in random hash-bucket order → confusing UI
- Using `TreeMap` → would need a Comparable key, and Long IDs don't guarantee chronological order if IDs are reused

**Production Mapping:**
- Database: `ORDER BY created_at` in SQL
- LRU Cache: `LinkedHashMap` with access order = true + `removeEldestEntry()` → simple cache
- Spring Cache: `@Cacheable` with eviction policies

---

### Q5: Explain PriorityQueue in OrderRepository. How does the heap work?

**One-line:** PriorityQueue is a min-heap that always returns the smallest element first; here it prioritizes orders by user role ordinal (ADMIN=0 first).

**Detailed Explanation:**
The `processingQueue` ensures premium users (ADMIN, SELLER) get their orders processed before regular customers. `PriorityQueue` uses a binary heap internally.

**Internals — Binary Heap:**
1. Stored as an array: `Object[] queue`
2. For element at index `i`: parent = `(i-1)/2`, left child = `2*i+1`, right child = `2*i+2`
3. Min-heap property: parent ≤ children
4. `offer()` (add): place at end, "sift up" — swap with parent while smaller → O(log n)
5. `poll()` (remove min): remove root, move last to root, "sift down" — swap with smaller child → O(log n)
6. `peek()`: return root without removing → O(1)
7. NOT sorted — only guarantees the minimum is at the root
8. Default capacity: 11, grows by 50% when full (if size < 64) or 100% (if size ≥ 64)

**Code Reference:**
```java
// repositories/OrderRepository.java
private final PriorityQueue<Order> processingQueue = new PriorityQueue<>(
    Comparator.comparingInt(order -> order.getUserRole().ordinal())
    // ADMIN=0, SELLER=1, CUSTOMER=2 → ADMIN processed first
);

public Optional<Order> processNext() {
    return Optional.ofNullable(processingQueue.poll());  // removes and returns highest priority
}
```

**What breaks:**
- Using `LinkedList` as queue → FIFO, no priority → ADMIN waits behind 1000 CUSTOMER orders
- PriorityQueue is NOT thread-safe → use `PriorityBlockingQueue` for concurrent access
- Iterating PriorityQueue does NOT return elements in priority order — only `poll()` guarantees order

**Production Mapping:**
- Message queues: RabbitMQ priority queues, Kafka with priority topics
- Spring: `@Order` annotation for bean initialization priority
- Task scheduling: priority-based thread pools

---

### Q6: Explain HashSet for email uniqueness in UserRepository. How does HashSet work internally?

**One-line:** HashSet is backed by a HashMap where elements are keys and values are a dummy constant; `contains()` is O(1) average via hash lookup.

**Detailed Explanation:**
`UserRepository` uses `HashSet<String> emails` to enforce email uniqueness. Before saving a user, it checks `emails.contains(email)` — O(1) average.

**Internals — HashSet:**
1. Internally: `private transient HashMap<E, Object> map`
2. `add(element)` → `map.put(element, PRESENT)` where `PRESENT = new Object()`
3. `contains(element)` → `map.containsKey(element)` → hash lookup → O(1) average
4. Relies on `element.hashCode()` and `element.equals()` — String implements both correctly
5. String hashCode: `s[0]*31^(n-1) + s[1]*31^(n-2) + ... + s[n-1]` — cached after first computation

**Code Reference:**
```java
// repositories/UserRepository.java
public class UserRepository extends InMemoryRepository<User, Long> {
    private HashSet<String> emails = new HashSet<>();

    @Override
    public User save(User entity) {
        if (emails.contains(entity.getEmail())) {
            throw new DuplicateEmailException(
                "User with email " + entity.getEmail() + " already exists"
            );
        }
        emails.add(entity.getEmail());
        return super.save(entity);
    }
}
```

**What breaks:**
- Using `List<String>` for emails → `contains()` is O(n) → slow for large user bases
- Not checking before save → duplicate emails in the system → login ambiguity
- HashSet is NOT thread-safe → concurrent registrations could both pass the check → use `ConcurrentHashMap.newKeySet()`

**Production Mapping:**
- Database: `UNIQUE` constraint on email column → enforced at DB level
- Spring Data: `@Column(unique = true)` on email field
- Redis: `SISMEMBER` for set membership check

---

### Q7: Explain Map.merge() and computeIfPresent() in ShoppingCart.

**One-line:** `merge()` atomically inserts or updates a map entry; `computeIfPresent()` updates only if the key exists — both avoid manual get-check-put patterns.

**Detailed Explanation:**
`ShoppingCart` uses `merge()` to add items (create or update quantity) and `computeIfPresent()` to update quantity of existing items.

**Internals — merge():**
```
merge(key, newValue, remappingFunction):
  if key absent → put(key, newValue)
  if key present → put(key, remappingFunction.apply(oldValue, newValue))
  if remapping returns null → remove(key)
```

**Internals — computeIfPresent():**
```
computeIfPresent(key, remappingFunction):
  if key present → put(key, remappingFunction.apply(key, oldValue))
  if key absent → do nothing
  if remapping returns null → remove(key)
```

**Code Reference:**
```java
// cart/ShoppingCart.java
public void addItem(Product product, int quantity) {
    cartMap.merge(product.getId(), new CartItem(product, quantity),
            (existingItem, newItem) -> new CartItem(product,
                    existingItem.getQuantity() + newItem.getQuantity()));
    // If product not in cart → insert new CartItem
    // If product already in cart → merge quantities
}

public void updateQuantity(Long productId, int quantity) {
    if (quantity <= 0) {
        removeItem(productId);
    } else {
        cartMap.computeIfPresent(productId,
            (id, item) -> new CartItem(item.getProduct(), quantity));
        // Only updates if product exists in cart
    }
}

public List<CartItem> getItems() {
    return Collections.unmodifiableList(new ArrayList<>(cartMap.values()));
    // Defensive copy + unmodifiable wrapper → caller can't modify cart
}
```

**What breaks:**
- Manual get-check-put: `if (map.containsKey(key)) { map.put(key, ...) }` → race condition in concurrent access
- Returning `cartMap.values()` directly → caller can `clear()` the cart externally
- `Collections.unmodifiableList(cartMap.values())` without `new ArrayList<>()` → still backed by map, changes reflect

**Production Mapping:**
- Spring Session: shopping cart stored in Redis/HTTP session
- `Map.merge()` → Redis `HINCRBY` (atomic increment of hash field)

---

### Q8: Explain LinkedHashSet and custom Iterator in RecentlyViewedTracker.

**One-line:** LinkedHashSet maintains insertion order with O(1) add/remove/contains; the custom Iterator reverses order to show most recently viewed first.

**Detailed Explanation:**
`RecentlyViewedTracker` uses `LinkedHashSet<Long>` to track the last 10 viewed product IDs. When a product is re-viewed, it's moved to the end (remove + add). When capacity is exceeded, the oldest (first) entry is removed.

**Internals — LinkedHashSet:**
1. Extends `HashSet` which uses `LinkedHashMap` internally
2. Maintains doubly-linked list in insertion order
3. `remove(productId)` + `add(productId)` → moves to end (most recent)
4. To remove oldest: get iterator, call `next()` (first element), call `remove()`

**Internals — Iterable/Iterator contract:**
- `Iterable<Long>` → class can be used in for-each loops: `for (Long id : tracker)`
- `iterator()` returns an `Iterator<Long>` with `hasNext()` and `next()`
- Custom iterator reverses the order → most recent first

**Code Reference:**
```java
// cart/RecentlyViewedTracker.java
public class RecentlyViewedTracker implements Iterable<Long> {
    private static final int MAX_SIZE = 10;
    private final LinkedHashSet<Long> viewedProducts = new LinkedHashSet<>();

    public void addProduct(Long productId) {
        viewedProducts.remove(productId);       // remove if exists (O(1))
        if (viewedProducts.size() >= MAX_SIZE) {
            Iterator<Long> it = viewedProducts.iterator();
            it.next();                           // get first (oldest)
            it.remove();                         // remove oldest
        }
        viewedProducts.add(productId);           // add to end (most recent)
    }

    @Override
    public Iterator<Long> iterator() {
        List<Long> reversed = new ArrayList<>(viewedProducts);
        Collections.reverse(reversed);
        return new Iterator<Long>() {
            private int index = 0;
            @Override public boolean hasNext() { return index < reversed.size(); }
            @Override public Long next() { return reversed.get(index++); }
        };
    }
}
```

**What breaks:**
- Using `ArrayList` → `remove(productId)` is O(n), `contains()` is O(n)
- Using `HashSet` (not Linked) → no insertion order → can't determine "oldest" to evict
- Not removing before re-adding → duplicate entries (LinkedHashSet prevents this, but order doesn't update)

**Production Mapping:**
- Redis: `ZADD` with timestamp as score → sorted set of recently viewed
- Browser: `localStorage` with timestamp-based eviction
- Spring: custom `@Cacheable` with LRU eviction

---

### Q9: Explain WeakHashMap in ProductCache. How does GC interact with it?

**One-line:** WeakHashMap entries are automatically removed when keys have no strong references — the GC reclaims weak-referenced keys, enabling automatic cache eviction.

**Detailed Explanation:**
`ProductCache` uses `WeakHashMap<Long, Product>` to cache products. When no other part of the code holds a strong reference to the key (Long), the GC can reclaim it, and the entry is automatically removed from the map.

**Internals — Reference Types:**
1. **Strong:** `Object obj = new Object()` → GC never collects while reference exists
2. **Weak:** `WeakReference<Object> ref = new WeakReference<>(obj)` → GC collects when no strong refs remain
3. **Soft:** `SoftReference` → GC collects only when memory is low (better for caches)
4. **Phantom:** `PhantomReference` → for cleanup actions after GC

**Internals — WeakHashMap:**
1. Keys are wrapped in `WeakReference`
2. When key has no strong references → GC enqueues it in a `ReferenceQueue`
3. On next map operation (`get`, `put`, `size`) → map polls the queue and removes stale entries
4. NOT thread-safe — use `Collections.synchronizedMap(new WeakHashMap<>())`

**Code Reference:**
```java
// cart/ProductCache.java
public class ProductCache {
    private final WeakHashMap<Long, Product> cache = new WeakHashMap<>();

    public void put(Long id, Product product) {
        cache.put(id, product);
    }

    public Optional<Product> get(Long id) {
        return Optional.ofNullable(cache.get(id));
    }
}
```

**Important caveat with Long keys:**
- `Long.valueOf(n)` for n in [-128, 127] returns cached instances → strong reference from JVM → never GC'd
- For larger values, `new Long(n)` creates new object → can be GC'd
- This means cache entries with small IDs may never be evicted!

**What breaks:**
- Using `HashMap` → entries never evicted → memory leak as cache grows
- Using `WeakHashMap` with `String.intern()` keys → interned strings are strongly referenced → never evicted
- Not handling `Optional.empty()` from `get()` → NullPointerException

**Production Mapping:**
- Caffeine / Guava Cache → proper cache with TTL, max size, eviction policies
- Redis → distributed cache with TTL
- Spring `@Cacheable` → annotation-driven caching

---

### Q10: Explain Serialization in DataPersistence. What is serialVersionUID? What happens to transient fields?

**One-line:** Serialization converts objects to byte streams for storage/transmission; `serialVersionUID` ensures version compatibility; `transient` fields are skipped and get default values on deserialization.

**Detailed Explanation:**
`DataPersistence` uses `ObjectOutputStream` to serialize lists of entities to files and `ObjectInputStream` to deserialize them back.

**Internals — Serialization Process:**
1. `ObjectOutputStream.writeObject(obj)` → checks if class implements `Serializable`
2. Writes class metadata (name, serialVersionUID, field descriptors)
3. Writes non-transient, non-static field values recursively
4. If field is an object → recursively serialize it (must also be Serializable)
5. Circular references handled via object graph tracking

**Internals — serialVersionUID:**
- If not declared → JVM auto-generates based on class structure (fields, methods, etc.)
- If you add/remove a field → auto-generated UID changes → `InvalidClassException` on deserialization
- Explicit `serialVersionUID = 1L` → you control compatibility
- Adding a new field with explicit UID → deserialization succeeds, new field gets default value

**Internals — transient:**
- `transient String password` → skipped during serialization
- After deserialization: `password = null` (default for String)
- `transient int count` → after deserialization: `count = 0`

**Code Reference:**
```java
// util/DataPersistence.java
public class DataPersistence {
    public static <T> void serialize(List<T> data, String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(data);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> List<T> deserialize(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (List<T>) ois.readObject();  // unchecked cast — type erasure
        }
    }
}

// models/BaseEntity.java
public abstract class BaseEntity<ID> implements Serializable {
    private static final long serialVersionUID = 1L;  // explicit version control
}

// models/User.java
private transient String password;  // never serialized
```

**What breaks:**
- Without `Serializable` on BaseEntity → `NotSerializableException` at runtime
- Without explicit `serialVersionUID` → adding a field breaks deserialization of old data
- Serializing `Product` which has `Category` enum → enums are serializable by default (by name)
- `@SuppressWarnings("unchecked")` on deserialize → type safety lost, wrong type → ClassCastException

**Production Mapping:**
- JSON serialization (Jackson) replaces Java serialization in modern apps
- `transient` → `@JsonIgnore`
- `serialVersionUID` → JSON schema versioning / API versioning
- `ObjectOutputStream` → `ObjectMapper.writeValueAsString()`
- Spring: `@RequestBody` / `@ResponseBody` use Jackson, not Java serialization

---

### Q11: Explain the stream operations in ProductRepository.findByCategory(). How does the stream pipeline work internally?

**One-line:** Streams are lazy — intermediate operations (filter, map) build a pipeline; terminal operations (collect) trigger execution in a single pass.

**Code Reference:**
```java
// repositories/ProductRepository.java
public List<Product> findByCategory(Category category) {
    return store.values().stream()          // Source: Collection → Stream
            .filter(p -> p.getCategory().equals(category))  // Intermediate: lazy
            .collect(Collectors.toList());   // Terminal: triggers execution
}
```

**Internals — Stream Pipeline:**
1. `store.values().stream()` → creates a `ReferencePipeline.Head` (source stage)
2. `.filter(predicate)` → creates a `ReferencePipeline.StatelessOp` → linked to Head
3. `.collect(collector)` → terminal operation → triggers pipeline execution
4. **Loop fusion:** filter + collect execute in ONE pass over the data (not two separate loops)
5. **Short-circuiting:** operations like `findFirst()` stop as soon as one element matches

**What breaks:**
- Calling `stream()` twice on the same stream → `IllegalStateException` (streams are single-use)
- Modifying `store` during stream iteration → `ConcurrentModificationException` (for non-concurrent maps)

**Production Mapping:**
- Spring Data: `findByCategory(Category category)` → JPA generates SQL `WHERE category = ?`
- Database does the filtering, not in-memory streams

---

### Q12: Why does ShoppingCart.getTotalAmount() use stream reduce with three arguments?

**One-line:** The three-argument `reduce()` is for parallel streams — it needs an identity, accumulator, and combiner to merge partial results from different threads.

**Code Reference:**
```java
// cart/ShoppingCart.java
public BigDecimal getTotalAmount(PricingStrategy pricingStrategy) {
    return cartMap.values().stream().reduce(
        BigDecimal.ZERO,                    // identity (starting value)
        (subtotal, item) -> subtotal.add(   // accumulator (combine element into result)
            pricingStrategy.calculatePrice(item.getProduct(), item.getQuantity())
        ),
        BigDecimal::add                     // combiner (merge two partial results)
    );
}
```

**Internals:**
- `identity`: starting value for each thread's partial result
- `accumulator`: `(BigDecimal, CartItem) → BigDecimal` — different types! (that's why 3-arg is needed)
- `combiner`: `(BigDecimal, BigDecimal) → BigDecimal` — merges partial results in parallel execution
- Two-argument `reduce()` requires same type for stream elements and result
- Three-argument allows different types (stream of CartItem → BigDecimal result)

**Production Mapping:**
- SQL: `SELECT SUM(price * quantity) FROM cart_items`
- Spring: service layer calculates total, often with `@Transactional` for consistency
