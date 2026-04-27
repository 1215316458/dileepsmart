# Problem 3 — Streams, Optional, Functional Interfaces & Custom Collector

## Interview Questions with Internals & Project References

---

### Q1: Explain the 5 core functional interfaces used in the project. How do they map to lambda expressions?

**One-line:** Predicate (test), Function (transform), Supplier (create), Consumer (use), BiFunction (two-input transform) — each is a single-abstract-method interface that lambdas implement.

**Detailed Explanation:**

| Interface | SAM Method | Signature | Project Class |
|-----------|-----------|-----------|---------------|
| `Predicate<T>` | `test(T)` | `T → boolean` | `ProductFilter` |
| `Function<T,R>` | `apply(T)` | `T → R` | `ProductTransformer` |
| `Supplier<T>` | `get()` | `() → T` | `OrderFactory` |
| `Consumer<T>` | `accept(T)` | `T → void` | `OrderLogger` |
| `BiFunction<T,U,R>` | `apply(T,U)` | `(T,U) → R` | `PriceCalculator` |

**Internals — How lambdas work at JVM level:**
1. Compiler generates `invokedynamic` bytecode (not anonymous inner class)
2. First call → `LambdaMetafactory.metafactory()` creates a class at runtime
3. Subsequent calls → reuse the generated class (cached)
4. Stateless lambdas (no captured variables) → singleton instance reused
5. Lambdas capturing variables → new instance per call (captures are stored as fields)
6. Method references (`Product::getPrice`) → even more optimized, direct method handle

**Code References:**
```java
// service/ProductFilter.java — Predicate<Product>
public static Predicate<Product> byCategory(Category category) {
    return product -> product.getCategory().equals(category);
}
public static Predicate<Product> byPriceRange(BigDecimal min, BigDecimal max) {
    return product -> product.getPrice().compareTo(min) >= 0 &&
                      product.getPrice().compareTo(max) <= 0;
}

// service/ProductTransformer.java — Function<Product, ProductDTO>
public static Function<Product, ProductDTO> toSummary() {
    return product -> new ProductDTO(product.getId(), product.getName(),
                                     null, product.getPrice(), 0, null);
}

// service/OrderFactory.java — Supplier<Order>
public static Supplier<Order> createOrder() {
    return () -> new Order.Builder(1L).shippingAddress("Gachibowli").build();
}

// service/OrderLogger.java — Consumer<Order>
public static Consumer<Order> logger() {
    return order -> System.out.println("Order #" + order.getId() + " | Status: " + order.getStatus());
}

// service/PriceCalculator.java — BiFunction<Product, Integer, BigDecimal>
public static BiFunction<Product, Integer, BigDecimal> calculator() {
    return (product, quantity) -> product.getPrice().multiply(BigDecimal.valueOf(quantity));
}
```

**Predicate Composition:**
```java
// Combine predicates with and(), or(), negate()
Predicate<Product> filter = ProductFilter.byCategory(Category.ELECTRONICS)
    .and(ProductFilter.byInStock())
    .and(ProductFilter.byPriceRange(new BigDecimal("50"), new BigDecimal("500")));
// Internally: and() creates a new Predicate that calls both and returns &&
```

**What breaks:**
- Using anonymous inner classes instead of lambdas → verbose, creates a new .class file each
- Predicate without composition → manual `if (cat && stock && price)` → not reusable

**Production Mapping:**
- Spring: `Specification<Product>` → JPA Criteria API predicates, composable with `.and()`, `.or()`
- Spring Validation: `Predicate`-like validators
- Reactive: `Mono.filter(predicate)`, `Flux.map(function)`

---

### Q2: Explain flatMap in ProductAnalytics.topNProductsBySales(). What's the difference between map and flatMap?

**One-line:** `map()` transforms each element 1:1; `flatMap()` transforms each element to a stream and flattens all streams into one — used when each element produces multiple results.

**Detailed Explanation:**
Each Order has a `List<CartItem>`. To analyze sales across all orders, we need to "flatten" the nested lists into a single stream of CartItems.

**Internals:**
- `map(order -> order.getItems())` → `Stream<List<CartItem>>` (stream of lists — nested!)
- `flatMap(order -> order.getItems().stream())` → `Stream<CartItem>` (flattened — single level)
- Internally: flatMap creates a new stream for each element, then concatenates them lazily

**Code Reference:**
```java
// analytics/ProductAnalytics.java
public Map<Long, Integer> topNProductsBySales(List<Order> orders, int n) {
    return orders.stream()
        .flatMap(order -> order.getItems().stream())  // List<Order> → Stream<CartItem>
        .collect(Collectors.groupingBy(
            cartItem -> cartItem.getProduct().getId(),
            Collectors.summingInt(cartItem -> cartItem.getQuantity())
        ))
        .entrySet().stream()
        .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
        .limit(n)
        .collect(Collectors.toMap(
            Map.Entry::getKey, Map.Entry::getValue,
            (e1, e2) -> e1,                    // merge function (not needed, keys unique)
            () -> new java.util.LinkedHashMap<>()  // preserve sorted order
        ));
}
```

**Pipeline breakdown:**
1. `flatMap` → flatten orders into cart items
2. `groupingBy` + `summingInt` → Map<ProductId, TotalQuantity>
3. `entrySet().stream()` → new stream from the map
4. `sorted().reversed()` → highest sales first
5. `limit(n)` → top N (short-circuiting)
6. `toMap` with LinkedHashMap → preserve sorted order in result

**What breaks:**
- Using `map()` instead of `flatMap()` → `Stream<List<CartItem>>` → can't call `getProduct()` on a List
- `toMap()` without merge function → `IllegalStateException` if duplicate keys
- `toMap()` without LinkedHashMap supplier → HashMap doesn't preserve sort order

**Production Mapping:**
- SQL: `SELECT product_id, SUM(quantity) FROM order_items GROUP BY product_id ORDER BY SUM(quantity) DESC LIMIT n`
- Spring Data: `@Query` with JPQL aggregation

---

### Q3: Explain groupingBy, reducing, and partitioningBy in OrderAnalytics.

**One-line:** `groupingBy` creates a Map by classifier; `reducing` aggregates within groups; `partitioningBy` splits into exactly two groups (true/false).

**Code References:**

**groupingBy + reducing (revenue per category):**
```java
// analytics/OrderAnalytics.java
public Map<Category, BigDecimal> revenuePerCategory(List<Order> orders) {
    return orders.stream()
        .flatMap(order -> order.getItems().stream())
        .collect(Collectors.groupingBy(
            cartItem -> cartItem.getProduct().getCategory(),  // classifier
            Collectors.reducing(BigDecimal.ZERO, CartItem::getSubtotal, BigDecimal::add)
            // downstream: identity=ZERO, mapper=getSubtotal, reducer=add
        ));
}
```

**Nested groupingBy (Category → YearMonth → Revenue):**
```java
public Map<Category, Map<YearMonth, BigDecimal>> fullReport(List<Order> orders) {
    return orders.stream()
        .flatMap(order -> order.getItems().stream()
            .map(item -> new Object[]{
                item.getProduct().getCategory(),
                YearMonth.from(order.getCreatedAt()),
                item.getSubtotal()
            }))
        .collect(Collectors.groupingBy(
            arr -> (Category) arr[0],
            Collectors.groupingBy(
                arr -> (YearMonth) arr[1],
                Collectors.reducing(BigDecimal.ZERO, arr -> (BigDecimal) arr[2], BigDecimal::add)
            )
        ));
}
```

**partitioningBy (delivered vs not):**
```java
public Map<Boolean, Map<OrderStatus, Long>> orderStatusDistribution(List<Order> orders) {
    return orders.stream()
        .collect(Collectors.partitioningBy(
            order -> order.getStatus() == OrderStatus.DELIVERED,  // true/false split
            Collectors.groupingBy(Order::getStatus, Collectors.counting())
        ));
}
// Result: {true: {DELIVERED: 50}, false: {PENDING: 20, PROCESSING: 30}}
```

**Internals — groupingBy:**
1. For each element → apply classifier → get group key
2. Look up key in result Map → if absent, create new downstream collector container
3. Accumulate element into the downstream collector
4. `groupingBy(classifier)` → downstream defaults to `toList()`
5. `groupingBy(classifier, downstream)` → custom aggregation per group

**Internals — partitioningBy:**
- Always returns `Map<Boolean, ...>` with exactly two keys: `true` and `false`
- Even if no elements match → both keys exist (empty collections)
- More efficient than `groupingBy` for boolean classification

**What breaks:**
- `groupingBy` with null classifier result → `NullPointerException` (HashMap doesn't allow null keys in this context)
- Nested groupingBy with `Object[]` → loses type safety, casts can fail

**Production Mapping:**
- SQL: `GROUP BY category`, `SUM()`, `COUNT()`, `HAVING`
- SQL: `CASE WHEN status = 'DELIVERED' THEN 'completed' ELSE 'pending' END` → partitioning
- Spring Data: `@Query("SELECT c.category, SUM(c.subtotal) FROM ... GROUP BY c.category")`

---

### Q4: Explain the custom SalesReportCollector. What are the 4 components of a Collector?

**One-line:** A Collector has supplier (create container), accumulator (add element), combiner (merge containers for parallel), finisher (transform to final result).

**Detailed Explanation:**
`SalesReportCollector` collects a stream of Orders into a `SalesReport` by accumulating into a mutable `SalesReportAccumulator`, then finishing into an immutable `SalesReport`.

**Internals — Collector<T, A, R>:**
- `T` = input type (Order)
- `A` = accumulator type (SalesReportAccumulator) — mutable intermediate container
- `R` = result type (SalesReport) — final immutable result

**The 4 (+1) components:**
1. **supplier():** `() → new SalesReportAccumulator()` — creates empty container
2. **accumulator():** `(accumulator, order) → accumulator.accumulate(order)` — adds one element
3. **combiner():** `(acc1, acc2) → { acc1.combine(acc2); return acc1; }` — merges two containers (for parallel)
4. **finisher():** `(accumulator) → accumulator.toReport()` — transforms to final result
5. **characteristics():** `Collections.emptySet()` — no special characteristics

**Code Reference:**
```java
// analytics/SalesReportCollector.java
public class SalesReportCollector implements Collector<Order, SalesReportAccumulator, SalesReport> {
    @Override public Supplier<SalesReportAccumulator> supplier() {
        return SalesReportAccumulator::new;
    }
    @Override public BiConsumer<SalesReportAccumulator, Order> accumulator() {
        return SalesReportAccumulator::accumulate;
    }
    @Override public BinaryOperator<SalesReportAccumulator> combiner() {
        return (a, b) -> { a.combine(b); return a; };
    }
    @Override public Function<SalesReportAccumulator, SalesReport> finisher() {
        return SalesReportAccumulator::toReport;
    }
    @Override public Set<Characteristics> characteristics() {
        return Collections.emptySet();
    }
}

// analytics/SalesReportAccumulator.java
public void accumulate(Order order) {
    this.totalRevenue = this.totalRevenue.add(order.getTotalAmount());
    this.orderCount++;
    order.getItems().forEach(item ->
        topProducts.merge(item.getProduct().getId(), item.getQuantity(), Integer::sum));
}

public void combine(SalesReportAccumulator other) {
    this.totalRevenue = this.totalRevenue.add(other.totalRevenue);
    this.orderCount += other.orderCount;
    other.topProducts.forEach((productId, quantity) ->
        this.topProducts.merge(productId, quantity, Integer::sum));
}

public SalesReport toReport() {
    this.averageOrderValue = orderCount > 0
        ? this.totalRevenue.divide(BigDecimal.valueOf(this.orderCount), 2, RoundingMode.HALF_UP)
        : BigDecimal.ZERO;
    return new SalesReport(this.totalRevenue, this.orderCount, this.averageOrderValue, this.topProducts);
}
```

**Usage:**
```java
SalesReport report = orders.stream().collect(new SalesReportCollector());
```

**Characteristics explained:**
- `CONCURRENT` → accumulator is thread-safe, can be called concurrently (not here — HashMap isn't thread-safe)
- `UNORDERED` → result doesn't depend on encounter order
- `IDENTITY_FINISH` → finisher is identity function (A == R), skip finisher step
- Empty set → none of the above, sequential accumulation, finisher required

**What breaks:**
- `IDENTITY_FINISH` when A ≠ R → ClassCastException (SalesReportAccumulator is not SalesReport)
- `CONCURRENT` without thread-safe accumulator → race conditions in parallel streams
- Combiner that doesn't properly merge → wrong totals in parallel execution

**Production Mapping:**
- Spring: custom `ResultSetExtractor` for complex SQL result mapping
- Kafka Streams: `KGroupedStream.aggregate()` — same supplier/aggregator/merger pattern
- MapReduce: supplier=mapper setup, accumulator=map, combiner=reduce

---

### Q5: Explain Optional usage patterns. When should you NOT use Optional?

**One-line:** Optional forces callers to handle absence explicitly; don't use it for fields, method parameters, collections, or when null is a valid business value.

**Code References:**

**map vs flatMap:**
```java
// service/OptionalExamples.java

// map: transforms the value inside Optional
public BigDecimal getProductPriceIfUnderLimit(List<Product> products, Long id, BigDecimal limit) {
    return products.stream()
        .filter(product -> product.getId().equals(id))
        .findFirst()
        .map(Product::getPrice)           // Optional<Product> → Optional<BigDecimal>
        .filter(price -> price.compareTo(limit) < 0)  // Optional<BigDecimal> → Optional<BigDecimal>
        .orElseThrow(() -> new ProductNotFoundException(...));
}

// flatMap: when the mapping function itself returns Optional (avoids Optional<Optional<T>>)
public Optional<BigDecimal> getCheapestPriceInCategory(List<Product> products, Category category) {
    return findCheapestInCategory(products, category)  // returns Optional<Product>
        .flatMap(product -> Optional.ofNullable(product.getPrice()));
        // flatMap: Optional<Product> → Optional<BigDecimal> (not Optional<Optional<BigDecimal>>)
}
```

**orElse vs orElseGet vs orElseThrow:**
```java
// orElse: always evaluates the default (even if value present)
String name = optional.orElse("default");

// orElseGet: lazy — only evaluates if empty (use for expensive defaults)
String name = optional.orElseGet(() -> expensiveComputation());

// orElseThrow: throw if empty
Product p = optional.orElseThrow(() -> new ProductNotFoundException("Not found"));

// ifPresent: execute action only if present
optional.ifPresent(product -> System.out.println("Found: " + product.getName()));
```

**Anti-patterns:**
```java
// BAD: Optional as field
private Optional<String> middleName;  // use null instead, Optional adds overhead

// BAD: Optional as method parameter
public void process(Optional<String> name) { }  // just use @Nullable String

// BAD: Optional.get() without check
optional.get();  // throws NoSuchElementException if empty — defeats the purpose

// BAD: Optional for collections
Optional<List<Product>> products;  // return empty list instead: Collections.emptyList()

// BAD: orElse with side effects
optional.orElse(createAndSaveDefault());  // createAndSaveDefault() runs even if value present!
```

**Production Mapping:**
- Spring Data: `Optional<Product> findById(Long id)` — repository returns Optional
- Jackson: `Optional` fields serialize as null or absent
- Java 11+: `optional.isEmpty()`, `optional.ifPresentOrElse()`

---

### Q6: Explain parallel streams in ParallelStreamExamples. When are they slower? What's the thread safety issue?

**One-line:** Parallel streams use ForkJoinPool.commonPool() to split work across CPU cores; they're slower for small collections (thread overhead > computation) and unsafe with non-thread-safe collectors.

**Code References:**

**UNSAFE — ArrayList is not thread-safe:**
```java
// service/ParallelStreamExamples.java
public List<String> unsafeParallelCollection(List<Product> products) {
    List<String> names = new ArrayList<>();
    products.parallelStream()
        .forEach(p -> names.add(p.getName())); // BROKEN — ArrayList not thread-safe
    return names;
    // Can cause: ArrayIndexOutOfBoundsException, lost elements, duplicates
}
```

**SAFE — ConcurrentLinkedQueue:**
```java
public List<String> safeParallelWithConcurrentQueue(List<Product> products) {
    ConcurrentLinkedQueue<String> names = new ConcurrentLinkedQueue<>();
    products.parallelStream()
        .forEach(p -> names.add(p.getName()));  // thread-safe
    return new ArrayList<>(names);
}
```

**SAFE — Collectors.toList() (best approach):**
```java
public List<String> safeParallelWithCollector(List<Product> products) {
    return products.parallelStream()
        .map(Product::getName)
        .collect(Collectors.toList());  // collector handles thread safety internally
}
```

**Internals — How parallel streams work:**
1. `parallelStream()` → uses `ForkJoinPool.commonPool()` (default: CPU cores - 1 threads)
2. Source is split using `Spliterator.trySplit()` → divides data into chunks
3. Each chunk processed by a ForkJoinPool worker thread
4. Results combined using the collector's combiner
5. `ArrayList` source → splits well (random access); `LinkedList` → splits poorly (sequential access)

**When parallel is SLOWER:**
- Small collections (< 10,000 elements) → thread creation/coordination overhead > computation savings
- I/O-bound operations → threads block on I/O, not CPU-bound
- Operations with ordering requirements → parallel must maintain encounter order
- Shared mutable state → synchronization kills parallelism

**Code Reference — demonstrating slowness:**
```java
public void demonstrateWhenParallelIsSlower(List<Product> products) {
    long start = System.nanoTime();
    long seqCount = products.stream().filter(p -> p.getStock() > 0).count();
    long seqTime = System.nanoTime() - start;

    start = System.nanoTime();
    long parCount = products.parallelStream().filter(p -> p.getStock() > 0).count();
    long parTime = System.nanoTime() - start;
    // For small lists: parallel is SLOWER due to ForkJoinPool overhead
}
```

**Production Mapping:**
- Spring WebFlux: `Flux.parallel()` → reactive parallel processing
- `@Async` + `CompletableFuture` → better control over thread pool
- Custom ForkJoinPool: `new ForkJoinPool(4).submit(() -> stream.parallel()...)` → isolate from common pool

---

### Q7: Explain the filter-map-reduce pattern in InventoryAnalytics.

**One-line:** filter selects elements, map transforms them, reduce combines them into a single result — this is the fundamental stream processing pattern.

**Code Reference:**
```java
// analytics/InventoryAnalytics.java
public BigDecimal totalInventoryValue(List<Product> products) {
    return products.stream()
        .map(product -> product.getPrice().multiply(BigDecimal.valueOf(product.getStock())))
        // map: Product → BigDecimal (price × stock)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
        // reduce: combine all BigDecimals into one sum
}

public List<Product> lowStockAlerts(List<Product> products, int threshold) {
    return products.stream()
        .filter(product -> product.getStock() < threshold)  // filter: keep low stock
        .sorted(Product.BY_STOCK)                            // sort: lowest first
        .collect(Collectors.toList());                       // collect: to list
}
```

**Internals — reduce():**
- `reduce(identity, accumulator)`:
  - Start with identity (BigDecimal.ZERO)
  - For each element: `result = accumulator.apply(result, element)`
  - Returns the final result
- Identity must satisfy: `accumulator.apply(identity, x) == x` for all x
- For BigDecimal: `ZERO.add(x) == x` ✓

**Internals — Lazy evaluation:**
- `filter()` and `map()` don't execute immediately — they build a pipeline
- `reduce()` or `collect()` triggers execution
- **Loop fusion:** filter + map + reduce execute in a single pass (not 3 separate loops)
- **Short-circuiting:** `findFirst()`, `limit()`, `anyMatch()` stop early

**Production Mapping:**
- SQL: `SELECT SUM(price * stock) FROM products` → same as totalInventoryValue
- SQL: `SELECT * FROM products WHERE stock < ? ORDER BY stock` → same as lowStockAlerts
- MapReduce: filter=map phase, reduce=reduce phase

---

### Q8: Explain the deadStock() method. How does it combine streams with Set operations?

**One-line:** First collect recently ordered product IDs into a Set (O(1) lookup), then filter products not in that Set — avoids O(n²) nested loop.

**Code Reference:**
```java
// analytics/InventoryAnalytics.java
public List<Product> deadStock(List<Product> products, List<Order> orders) {
    LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

    // Step 1: Collect recently ordered product IDs into a Set
    Set<Long> recentlyOrderedIds = orders.stream()
        .filter(order -> order.getCreatedAt().isAfter(thirtyDaysAgo))
        .flatMap(order -> order.getItems().stream())
        .map(item -> item.getProduct().getId())
        .collect(Collectors.toSet());  // HashSet — O(1) contains()

    // Step 2: Filter products NOT in the set
    return products.stream()
        .filter(product -> !recentlyOrderedIds.contains(product.getId()))  // O(1) per check
        .collect(Collectors.toList());
}
```

**Why this approach:**
- Without Set: nested loop → for each product, scan all orders → O(products × orders × items)
- With Set: build Set O(orders × items) + filter O(products) → O(orders × items + products)
- `Collectors.toSet()` returns `HashSet` → O(1) `contains()`

**Production Mapping:**
- SQL: `SELECT * FROM products WHERE id NOT IN (SELECT DISTINCT product_id FROM order_items WHERE created_at > ?)`
- SQL with JOIN: `LEFT JOIN order_items ... WHERE order_items.id IS NULL`
