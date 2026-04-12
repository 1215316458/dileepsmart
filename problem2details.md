Problem 2 Concepts Revision
2a: Generic Repository Pattern
Generics with bounded types

Repository<T extends BaseEntity<ID>, ID> — T must be a subclass of BaseEntity. You can't pass String as T.

This is the same pattern Spring Data JPA uses — JpaRepository<Product, Long> looks identical.

Abstract class implementing interface

InMemoryRepository implements all 6 methods once. Concrete repos (ProductRepository, UserRepository) inherit them for free.

Override only what's different — save() in UserRepository adds email check, save() in ProductRepository maintains price index.

2b: Collections Deep Dive
HashMap

InMemoryRepository uses HashMap<ID, T> — O(1) for put/get/remove

Keys are hashed using hashCode(), stored in buckets

That's why BaseEntity.hashCode() matters — bad hash = all entries in one bucket = O(n)

TreeMap (ProductRepository)

Keys are sorted — backed by a Red-Black tree

O(log n) for put/get, but enables subMap(min, max) for range queries

HashMap can't do range queries — you'd have to scan everything

Used as a price index: TreeMap<BigDecimal, List<Product>>

LinkedHashMap (OrderRepository)

HashMap + doubly linked list maintaining insertion order

Same O(1) performance as HashMap, but iteration follows insertion order

Perfect for "find orders by user in chronological order"

HashSet (UserRepository)

Internally uses a HashMap<E, Object> — keys are the set elements

O(1) for contains() — perfect for email uniqueness check

emails.contains(email) is instant vs looping through all users

LinkedHashSet (RecentlyViewedTracker)

HashSet + insertion order preserved

No duplicates + order matters = exactly what "recently viewed" needs

remove() + add() moves element to end (most recent)

PriorityQueue (OrderRepository)

Not FIFO — elements ordered by a Comparator

Internally a min-heap (binary tree stored as array)

add() = O(log n), poll() = O(log n), always returns highest priority

We used Role.ordinal() — ADMIN(0) < SELLER(1) < CUSTOMER(2), so ADMIN is polled first

Collections comparison:

Need                    → Use
Fast lookup by key      → HashMap
Sorted keys + ranges    → TreeMap
Insertion order + key   → LinkedHashMap
Unique values, fast     → HashSet
Unique + ordered        → LinkedHashSet
Priority ordering       → PriorityQueue

Copy
Comparable vs Comparator
Comparable (inside the class)

Product implements Comparable<Product>

Defines ONE natural ordering: compareTo sorts by name

Used by: Collections.sort(products), TreeSet, TreeMap

Comparator (outside the class)

Static fields: Product.BY_PRICE, Product.BY_STOCK, Product.BY_CREATED_DATE

Defines MANY external orderings

Used by: Collections.sort(products, Product.BY_PRICE), PriorityQueue

Comparable = "I know how to compare myself" (one way)
Comparator = "Someone else decides how to compare" (many ways)

Copy
Unmodifiable Collections
Collections.unmodifiableList(list)

Returns a read-only view — add(), remove(), set() throw UnsupportedOperationException

The original list can still be modified internally

Used in ShoppingCart.getItems() and RecentlyViewedTracker.getRecentlyViewed()

Why? Encapsulation — callers shouldn't modify your internal state through a returned reference

Custom Iterator
Iterable<Long> + Iterator<Long>

Iterable = "I can be iterated" — requires iterator() method

Implementing Iterable enables for-each loop: for (Long id : tracker)

Our custom Iterator reverses the order — most recent first

hasNext() = "is there more?", next() = "give me the next one"

2c: Map Methods
merge(key, value, remappingFunction)

Key absent  → puts value directly
Key present → runs function(existingValue, newValue) → puts result

Copy
Used in ShoppingCart.addItem() — if product already in cart, merge quantities.

computeIfAbsent(key, mappingFunction)

Key absent  → runs function(key) → puts result
Key present → returns existing value

Copy
Used in ProductRepository.save() — creates new ArrayList for price index if needed.

computeIfPresent(key, remappingFunction)

Key absent  → does nothing
Key present → runs function(key, existingValue) → puts result

Copy
Used in ShoppingCart.updateQuantity() — only updates if product exists in cart.

WeakHashMap (ProductCache)
Strong reference vs Weak reference:

// Strong — GC will NOT collect this
Product p = new Product(...);

// Weak — GC CAN collect this when no strong refs exist
WeakReference<Product> weak = new WeakReference<>(p);
p = null; // now GC can collect it

Copy
java
WeakHashMap holds keys as weak references

When no strong reference to the key exists anywhere, GC removes the entry

Simulates cache eviction — unused entries are automatically cleaned up

In production, this becomes Redis with TTL (Problem 12)

2d: Serialization
What is it?

Converting an object → byte stream (to save to file or send over network)

Deserialization = byte stream → object

Serializable interface

Marker interface (no methods) — tells JVM "this class can be serialized"

serialVersionUID — version number. If class changes and UID doesn't match, deserialization fails with InvalidClassException

transient keyword

private transient String password — this field is SKIPPED during serialization

After deserialization, password is null

Why? Security — never persist passwords in plain text to files

In Spring, this concept maps to @JsonIgnore for JSON serialization

ObjectOutputStream / ObjectInputStream

Serialize:   Object → ObjectOutputStream → FileOutputStream → file
Deserialize: file → FileInputStream → ObjectInputStream → Object

Copy
How this maps to microservices:

Java serialization → JSON serialization (Jackson)

Serializable → @JsonSerialize

transient → @JsonIgnore

File storage → HTTP request/response bodies, Kafka messages

Key Patterns Summary
Pattern	Where	Why
Generic Repository	Repository<T, ID>	Type-safe CRUD, same as Spring Data
Template Method	InMemoryRepository (override save)	Base behavior + customization
Index pattern	TreeMap in ProductRepository	Fast range queries
Uniqueness constraint	HashSet in UserRepository	O(1) duplicate check
Immutable return	Collections.unmodifiableList	Protect internal state
Cache pattern	WeakHashMap	Auto-eviction via GC
Serialization	DataPersistence	Object persistence