# Problem 4 — Part 3: Concurrent Collections, ForkJoin, JMM & GC

---

## Q9. ConcurrentHashMap — How does merge() work and why is it better than synchronized HashMap?

**One-line**: ConcurrentHashMap uses fine-grained locking per bucket (not whole map), and `merge()` atomically combines old and new values.

**Detailed Explanation**:
- Java 8+: ConcurrentHashMap uses CAS + `synchronized` on individual bin/bucket (node-level locking)
- Pre-Java 8: used `Segment` locks (16 segments by default) — coarser granularity
- `merge(key, value, remappingFunction)` — if key absent, puts value; if present, applies function to old+new
- This is atomic per-key — no external synchronization needed

**JVM Internals**:
- Internal array of `Node<K,V>` — each bucket is a linked list or tree (like HashMap)
- `put()`: hash → find bucket → CAS if empty, `synchronized(node)` if collision
- When bucket exceeds 8 entries → converts to red-black tree (TREEIFY_THRESHOLD)
- `size()` uses `CounterCell[]` array (like LongAdder) — distributed counting, not a single counter
- `null` keys and values are FORBIDDEN (unlike HashMap) — because `get()` returning null is ambiguous (absent vs null value)

**Code Reference** — `ConcurrentCollectionsDemo.java`:
```java
ConcurrentHashMap<String, Integer> productViews = new ConcurrentHashMap<>();

// merge — atomic increment
productViews.merge("laptop", 1, Integer::sum);
// If "laptop" absent → put 1
// If "laptop" = 5 → apply sum(5, 1) → put 6

// compute — atomic conditional update
productViews.compute("laptop", (key, val) -> val == null ? 1 : val + 1);
```

**What Breaks**:
- `Collections.synchronizedMap(new HashMap<>())` locks entire map for every operation → terrible concurrency
- Check-then-act with ConcurrentHashMap is NOT atomic: `if (!map.containsKey(k)) map.put(k, v)` → race condition. Use `putIfAbsent()` or `computeIfAbsent()`
- Iterators are weakly consistent — may not reflect concurrent modifications (no `ConcurrentModificationException` though)
- `size()` is an estimate under concurrent modification — don't rely on it for business logic

**Production / Spring Mapping**:
- Spring bean caches use ConcurrentHashMap internally
- Hibernate second-level cache (Caffeine/EhCache) built on ConcurrentHashMap
- Redis is the distributed equivalent — atomic operations like `INCR`, `HSET`

---

## Q10. CopyOnWriteArrayList & ConcurrentLinkedQueue — When to use each?

**One-line**: CopyOnWriteArrayList copies the entire array on every write (ideal for read-heavy, rare writes); ConcurrentLinkedQueue is a lock-free queue for high-throughput producer-consumer.

**Detailed Explanation**:

**CopyOnWriteArrayList**:
- Every `add()`/`set()`/`remove()` creates a NEW copy of the internal array
- Reads (`get()`, iteration) are lock-free — read from the current snapshot
- Iterators never throw `ConcurrentModificationException` — they iterate over the snapshot at creation time
- O(n) for every write — only use when reads >>> writes

**ConcurrentLinkedQueue**:
- Lock-free, unbounded queue using CAS on linked nodes
- `offer()` and `poll()` are non-blocking
- Uses Michael-Scott algorithm — CAS on tail for offer, CAS on head for poll
- `size()` is O(n) — traverses entire list (don't call in hot path)

**Code Reference** — `ConcurrentCollectionsDemo.java`:
```java
// CopyOnWriteArrayList — event listeners (rarely modified, frequently iterated)
CopyOnWriteArrayList<EventListener> listeners = new CopyOnWriteArrayList<>();
listeners.add(listener);  // Copies entire array
for (EventListener l : listeners) { l.onEvent(event); }  // No lock needed

// ConcurrentLinkedQueue — safe parallel stream collection
ConcurrentLinkedQueue<Product> results = new ConcurrentLinkedQueue<>();
products.parallelStream().filter(p -> p.getPrice().compareTo(limit) < 0)
    .forEach(results::add);  // Thread-safe add
```

**What Breaks**:
- CopyOnWriteArrayList with frequent writes → excessive GC pressure (new array every write), O(n) per write
- ConcurrentLinkedQueue: `size()` in a loop → O(n) each call → performance disaster
- Using `ArrayList` in parallel stream `forEach` → `ArrayIndexOutOfBoundsException` or corrupted data (as shown in `ParallelStreamExamples.java`)

**Production / Spring Mapping**:
- Spring `ApplicationEventMulticaster` uses CopyOnWriteArrayList for listener list
- ConcurrentLinkedQueue: Netty's event loop task queue, Akka actor mailbox
- For bounded queue needs: use `LinkedBlockingQueue` instead of ConcurrentLinkedQueue

---

## Q11. ForkJoinPool & RecursiveTask — How does InventoryValueTask divide work?

**One-line**: ForkJoinPool uses work-stealing where idle threads steal tasks from busy threads' deques; RecursiveTask splits work until below a threshold then computes directly.

**Detailed Explanation**:
- Divide-and-conquer: split large task → fork subtasks → join results
- `RecursiveTask<V>` returns a value; `RecursiveAction` returns void
- `fork()` — submits subtask to pool asynchronously
- `join()` — waits for subtask result
- Work-stealing: each thread has a double-ended queue (deque). Threads push/pop from their own deque's tail, steal from other threads' deque's head

**JVM Internals**:
- `ForkJoinPool.commonPool()` — shared pool, size = `Runtime.availableProcessors() - 1`
- Each worker thread has a `WorkQueue` (array-based deque)
- LIFO for own tasks (cache-friendly, smaller subtasks first)
- FIFO stealing (larger tasks, better load balancing)
- `ManagedBlocker` interface for blocking operations inside ForkJoinPool — signals pool to compensate with extra threads

**Code Reference** — `ConcurrentCollectionsDemo.java`:
```java
class InventoryValueTask extends RecursiveTask<BigDecimal> {
    private static final int THRESHOLD = 10;
    private final List<Product> products;
    private final int start, end;

    @Override
    protected BigDecimal compute() {
        if (end - start <= THRESHOLD) {
            // Base case — compute directly
            return products.subList(start, end).stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        // Recursive case — split
        int mid = (start + end) / 2;
        InventoryValueTask left = new InventoryValueTask(products, start, mid);
        InventoryValueTask right = new InventoryValueTask(products, mid, end);
        left.fork();              // Submit left to pool
        BigDecimal rightResult = right.compute();  // Compute right in current thread
        BigDecimal leftResult = left.join();        // Wait for left
        return leftResult.add(rightResult);
    }
}

// Usage
ForkJoinPool pool = new ForkJoinPool();
BigDecimal total = pool.invoke(new InventoryValueTask(products, 0, products.size()));
```

**What Breaks**:
- `left.fork(); right.fork(); left.join(); right.join();` → wastes current thread (should compute one side directly)
- THRESHOLD too small (e.g., 1) → overhead of task creation exceeds computation → slower than sequential
- THRESHOLD too large → no parallelism benefit
- Blocking I/O inside ForkJoinPool → thread starvation (common pool shared with parallel streams!)
- `join()` before `fork()` → sequential execution, no parallelism

**Production / Spring Mapping**:
- `parallelStream()` uses `ForkJoinPool.commonPool()` internally
- Custom pool: `new ForkJoinPool(4).submit(() -> stream.parallel()...)` — isolates from common pool
- MapReduce (Hadoop/Spark) is the distributed equivalent of fork/join
- AWS Lambda parallel invocations = serverless fork/join

---

## Q12. volatile & Java Memory Model — Explain visibility, happens-before, and the double-check locking problem

**One-line**: `volatile` guarantees visibility (writes are immediately visible to all threads) and prevents instruction reordering, establishing happens-before relationships.

**Detailed Explanation**:
- Without `volatile`: thread may read a stale cached value from CPU register/L1 cache
- `volatile` write → flushes to main memory. `volatile` read → reads from main memory
- Prevents compiler and CPU from reordering instructions around volatile access
- `volatile` does NOT provide atomicity — `volatile int count; count++` is still not thread-safe (read-modify-write)

**JVM Internals — Java Memory Model (JMM)**:
- Each thread has a working memory (CPU cache/registers) — may hold copies of shared variables
- JMM defines happens-before rules that guarantee visibility:
  1. Program order: each action in a thread happens-before the next action
  2. Monitor lock: unlock happens-before subsequent lock of same monitor
  3. Volatile: write to volatile happens-before subsequent read of same volatile
  4. Thread start: `thread.start()` happens-before any action in started thread
  5. Thread join: all actions in thread happen-before `join()` returns
  6. Transitivity: if A happens-before B, and B happens-before C, then A happens-before C

**Code Reference** — `JavaMemoryModelDemo.java`:
```java
// BROKEN — visibility problem
private boolean running = true;  // Non-volatile
// Thread 1: while(running) { work(); }
// Thread 2: running = false;
// Thread 1 may NEVER see running=false (cached in register)

// FIXED
private volatile boolean running = true;
// Thread 2's write is immediately visible to Thread 1

// Also in OrderConsumer.java:
private volatile boolean running = true;  // Ensures visibility of shutdown signal
```

**Stack vs Heap**:
- Stack: per-thread, stores local variables and method frames. Auto-cleaned on method return. Fixed size (`-Xss`, default 512KB-1MB)
- Heap: shared across threads, stores objects. Managed by GC. Configured with `-Xms` (initial) and `-Xmx` (max)
- Local primitives → stack. Objects → heap (reference on stack, object on heap)
- `StackOverflowError` → too deep recursion. `OutOfMemoryError: Java heap space` → too many objects

**Garbage Collection Basics**:
- Young Generation: Eden + Survivor (S0, S1). New objects go to Eden. Minor GC copies survivors
- Old Generation (Tenured): objects surviving multiple minor GCs get promoted. Major GC (Full GC) is expensive
- GC Roots: stack variables, static fields, JNI references — anything reachable from roots is alive
- G1GC (default Java 9+): divides heap into regions, collects regions with most garbage first
- ZGC / Shenandoah: sub-millisecond pause times for large heaps

**What Breaks**:
- Double-checked locking without volatile:
  ```java
  // BROKEN
  if (instance == null) {
      synchronized(lock) {
          if (instance == null) {
              instance = new Singleton(); // Reordering: reference assigned before constructor completes!
          }
      }
  }
  // FIX: private static volatile Singleton instance;
  ```
- `volatile long` / `volatile double` — on 32-bit JVMs, non-volatile 64-bit reads/writes are NOT atomic (two 32-bit operations). `volatile` fixes this
- Relying on `volatile` for compound operations (check-then-act) → still need synchronization or atomics

**Production / Spring Mapping**:
- Spring singleton beans: created in synchronized block during startup, published via volatile/final fields
- `@Lazy` beans use double-checked locking internally (with volatile)
- JVM flags: `-Xmx4g -Xms4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200`
- Monitoring: JFR (Java Flight Recorder), VisualVM, Prometheus + Micrometer for GC metrics
- AWS: CloudWatch Container Insights for ECS/EKS JVM metrics

---

## Q13. Volatile boolean in OrderConsumer vs AtomicBoolean — When to use which?

**One-line**: `volatile boolean` is sufficient for simple flags (read/write only); `AtomicBoolean` is needed for compound operations like `compareAndSet`.

**Detailed Explanation**:
- `volatile boolean running = true` → Thread A writes `false`, Thread B sees it immediately. This is enough for a shutdown flag
- `AtomicBoolean` adds `compareAndSet(expected, new)` — atomic check-and-update
- If you only do `running = false` (simple write) and `if (running)` (simple read) → `volatile` is simpler and sufficient
- If you need `if (flag == false) flag = true` atomically → need `AtomicBoolean.compareAndSet(false, true)`

**Code Reference** — `OrderConsumer.java`:
```java
private volatile boolean running = true;  // Simple flag — volatile is enough

public void run() {
    while (running) {
        Order order = orderQueue.takeOrder();
        if (order.getUserId() == -1) break;  // Poison pill
        processOrder(order);
    }
}

public void stop() {
    running = false;  // Simple write — visible to consumer thread immediately
}
```

**What Breaks**:
- Using plain `boolean` (non-volatile) → JIT compiler may hoist the read out of the loop: `if (running) while(true) { ... }` → infinite loop
- Using `AtomicBoolean` for a simple flag → unnecessary overhead (object allocation, CAS machinery)
- Using `volatile` for a counter (`volatile int count; count++`) → lost updates (read-modify-write not atomic)

---

## Q14. Thread Pool Sizing & Graceful Shutdown — How to configure for CPU-bound vs I/O-bound?

**One-line**: CPU-bound tasks need pool size = number of cores; I/O-bound tasks need larger pools (cores × (1 + wait/compute ratio)) to keep CPUs busy during I/O waits.

**Detailed Explanation**:
- CPU-bound (computation): threads = `Runtime.getRuntime().availableProcessors()`. More threads = context switching overhead
- I/O-bound (DB calls, HTTP, file I/O): threads = cores × (1 + waitTime/computeTime). E.g., 4 cores, 80% wait → 4 × (1 + 4) = 20 threads
- Mixed workloads: separate pools for CPU and I/O tasks

**Code Reference** — `ScheduledTaskManager.java` (graceful shutdown):
```java
public void shutdown() {
    scheduler.shutdown();           // 1. Stop accepting new tasks
    try {
        if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {  // 2. Wait for running tasks
            scheduler.shutdownNow();  // 3. Force interrupt if still running
            scheduler.awaitTermination(10, TimeUnit.SECONDS);     // 4. Wait for interrupted tasks
        }
    } catch (InterruptedException e) {
        scheduler.shutdownNow();
        Thread.currentThread().interrupt();  // Preserve interrupt status
    }
}
```

**What Breaks**:
- `Executors.newCachedThreadPool()` → unbounded thread creation under load → OOM (thousands of threads)
- `Executors.newFixedThreadPool(200)` with `LinkedBlockingQueue()` (unbounded) → queue grows to millions → OOM
- Not calling `shutdown()` → JVM won't exit (non-daemon threads)
- Swallowing `InterruptedException` → thread doesn't know it should stop → resource leak

**Production / Spring Mapping**:
- Spring `ThreadPoolTaskExecutor`: set `corePoolSize`, `maxPoolSize`, `queueCapacity`, `rejectedExecutionHandler`
- Spring Boot graceful shutdown: `server.shutdown=graceful` + `spring.lifecycle.timeout-per-shutdown-phase=30s`
- AWS ECS: `stopTimeout` in task definition = time before SIGKILL after SIGTERM
- Kubernetes: `terminationGracePeriodSeconds` = same concept
