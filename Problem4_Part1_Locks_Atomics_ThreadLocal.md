# Problem 4 — Part 1: Locks, Atomics, ThreadLocal & BlockingQueue

---

## Q1. ReentrantReadWriteLock — Why does InventoryManager use ReadWriteLock instead of synchronized?

**One-line**: ReadWriteLock allows multiple concurrent readers but exclusive writers, maximizing throughput for read-heavy inventory checks.

**Detailed Explanation**:
- `synchronized` is a mutual-exclusion lock — only ONE thread at a time, even for reads
- `ReentrantReadWriteLock` splits into `readLock()` and `writeLock()`
- Multiple threads can hold the read lock simultaneously (shared lock)
- Write lock is exclusive — blocks all readers AND other writers
- "Reentrant" means same thread can acquire the lock again without deadlocking (lock hold count increments)

**JVM Internals**:
- Built on `AbstractQueuedSynchronizer` (AQS) — uses a single `int state` field
- Upper 16 bits = shared read lock count, Lower 16 bits = exclusive write lock count
- Waiting threads park in a CLH queue (Craig, Landin, Hagersten) — doubly-linked list
- Read lock acquisition: CAS on state to increment upper 16 bits
- Write lock acquisition: CAS on state to set lower 16 bits, fails if any reader holds lock
- Default is non-fair — barging allowed (better throughput). Fair mode = strict FIFO from queue

**Code Reference** — `InventoryManager.java`:
```java
private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

public int getStock(Long productId) {
    lock.readLock().lock();       // Multiple threads can enter here simultaneously
    try {
        return inventory.getOrDefault(productId, 0);
    } finally {
        lock.readLock().unlock(); // Always unlock in finally
    }
}

public boolean reserveStock(Long productId, int quantity) {
    lock.writeLock().lock();      // Exclusive — blocks all readers and writers
    try {
        int current = inventory.getOrDefault(productId, 0);
        if (current >= quantity) {
            inventory.put(productId, current - quantity);
            return true;
        }
        return false;
    } finally {
        lock.writeLock().unlock();
    }
}
```

**What Breaks**:
- If you use `readLock` for `reserveStock` → race condition, two threads both see stock=5, both reserve 5, stock goes to -5
- If you use `writeLock` for `getStock` → no concurrency benefit, same as synchronized
- Forgetting `unlock()` in finally → thread holds lock forever, all other threads starve
- Read lock cannot be upgraded to write lock (causes deadlock) — must release read first

**Production / Spring Mapping**:
- Spring `@Transactional(readOnly=true)` is conceptually similar — DB uses shared locks for reads
- In microservices: distributed read-write locks via Redis (`Redisson RReadWriteLock`)
- Real inventory systems use optimistic locking (`@Version` in JPA) instead of pessimistic locks for better scalability

---

## Q2. AtomicInteger & CAS — How does OrderCounter achieve thread-safety without locks?

**One-line**: AtomicInteger uses CPU-level Compare-And-Swap (CAS) instructions to atomically update values without blocking.

**Detailed Explanation**:
- `AtomicInteger.incrementAndGet()` does NOT use synchronized or locks
- Uses CAS loop: read current value → compute new value → atomically swap if current hasn't changed
- If another thread changed the value between read and swap, CAS fails → retry (spin)
- This is "lock-free" — no thread can block another thread indefinitely

**JVM Internals**:
- `AtomicInteger` stores value in a `volatile int` field
- Uses `Unsafe.compareAndSwapInt()` which maps to CPU instruction `CMPXCHG` (x86) or `LL/SC` (ARM)
- CAS is a single atomic CPU instruction — cannot be interrupted
- Under low contention: CAS succeeds on first try (faster than lock acquire/release)
- Under high contention: CAS spins repeatedly (wastes CPU) — this is when `LongAdder` is better

**Code Reference** — `OrderCounter.java`:
```java
private final AtomicInteger counter = new AtomicInteger(0);

public int incrementAndGet() {
    return counter.incrementAndGet();
    // Internally: do { current = get(); next = current + 1; } while (!CAS(current, next));
}
```

**Code Reference** — `FlashSaleManager.java` (CAS loop):
```java
private final AtomicInteger availableStock = new AtomicInteger(0);

// Manual CAS loop for conditional decrement
int current;
do {
    current = availableStock.get();
    if (current <= 0) return false;
} while (!availableStock.compareAndSet(current, current - 1));
return true;
```

**What Breaks**:
- Using `counter++` instead of `AtomicInteger` → lost updates (read-modify-write is 3 steps, not atomic)
- ABA problem: value changes A→B→A, CAS thinks nothing changed. Fix: `AtomicStampedReference` adds version stamp
- High contention (1000+ threads): CAS spin wastes CPU → use `LongAdder` (stripes across cells, sums on read)

**Production / Spring Mapping**:
- Spring Boot Actuator metrics use `LongAdder` for counters (not AtomicInteger)
- Database sequences use similar atomic increment (Oracle `SELECT seq.NEXTVAL`)
- Redis `INCR` command is the distributed equivalent of AtomicInteger

---

## Q3. ThreadLocal — Why does RequestContext use ThreadLocal and what's the memory leak risk?

**One-line**: ThreadLocal gives each thread its own isolated copy of a variable, avoiding synchronization entirely.

**Detailed Explanation**:
- Each `Thread` object has a `ThreadLocalMap` (hash map) stored as an instance field
- `ThreadLocal.get()` → gets current thread → looks up value in THAT thread's map
- No sharing between threads = no synchronization needed
- Perfect for per-request context (user ID, transaction ID, locale)

**JVM Internals**:
- `Thread.threadLocals` is a `ThreadLocal.ThreadLocalMap` — custom hash map using open addressing (linear probing)
- Keys are `WeakReference<ThreadLocal>` — allows GC of ThreadLocal object
- Values are strong references — NOT automatically GC'd even if ThreadLocal key is collected
- This creates "stale entries" — key is null but value still referenced → memory leak
- `ThreadLocalMap` does "expunge stale entries" lazily during get/set, but not guaranteed

**Code Reference** — `RequestContext.java`:
```java
private static final ThreadLocal<Long> currentUserId = new ThreadLocal<>();

public static void setCurrentUserId(Long userId) {
    currentUserId.set(userId);
}

public static Long getCurrentUserId() {
    return currentUserId.get();
}

public static void clear() {
    currentUserId.remove();  // CRITICAL — must call this
}
```

**What Breaks**:
- Not calling `remove()` in thread pools → thread is reused, old user ID leaks to next request → security vulnerability (user A sees user B's data)
- In Tomcat/Spring Boot: threads are pooled (200 threads default). Without `remove()`, ThreadLocal values accumulate across requests → OOM
- Using `ThreadLocal` with `@Async` or `CompletableFuture` → value is NOT propagated to child thread. Fix: `InheritableThreadLocal` or manually pass context

**Production / Spring Mapping**:
- Spring `RequestContextHolder` uses ThreadLocal to store `HttpServletRequest`
- Spring Security `SecurityContextHolder` stores authentication in ThreadLocal (default strategy)
- Spring `@Transactional` stores DB connection in ThreadLocal via `TransactionSynchronizationManager`
- Always use `try-finally` with `remove()`, or Spring's `RequestContextFilter` handles cleanup

---

## Q4. LinkedBlockingQueue & Producer-Consumer — Explain the OrderQueue pattern

**One-line**: LinkedBlockingQueue is a thread-safe bounded queue where `put()` blocks when full and `take()` blocks when empty, enabling backpressure.

**Detailed Explanation**:
- Producer-Consumer decouples production rate from consumption rate
- `put()` — adds element, blocks if queue is at capacity (backpressure)
- `take()` — removes element, blocks if queue is empty (waits for work)
- Bounded capacity (50 in your code) prevents OOM from unbounded growth

**JVM Internals**:
- `LinkedBlockingQueue` uses TWO separate `ReentrantLock`s — `putLock` and `takeLock`
- This allows concurrent put AND take (unlike `ArrayBlockingQueue` which uses single lock)
- Uses `Condition` variables: `notFull.await()` for put, `notEmpty.await()` for take
- `await()` releases lock and parks thread (via `LockSupport.park()`) — no CPU spin
- `signal()` unparks one waiting thread
- Internal structure: singly-linked list of nodes

**Code Reference** — `OrderQueue.java`:
```java
private final BlockingQueue<Order> queue = new LinkedBlockingQueue<>(50);

public void addOrder(Order order) throws InterruptedException {
    queue.put(order);  // Blocks if 50 orders already queued
}

public Order takeOrder() throws InterruptedException {
    return queue.take();  // Blocks until an order is available
}
```

**Code Reference** — `OrderProducer.java` / `OrderConsumer.java`:
```java
// Producer — Runnable
public void run() {
    for (Order order : orders) {
        orderQueue.addOrder(order);
        Thread.sleep(100);  // Simulate production delay
    }
}

// Consumer — Runnable with poison pill
private volatile boolean running = true;

public void run() {
    while (running) {
        Order order = orderQueue.takeOrder();
        if (order.getUserId() == -1) break;  // Poison pill — shutdown signal
    }
}
```

**What Breaks**:
- Unbounded queue (`new LinkedBlockingQueue<>()` no capacity) → producer faster than consumer → OOM
- Using `add()` instead of `put()` → throws `IllegalStateException` when full instead of blocking
- Not handling `InterruptedException` properly → swallowing it loses the interrupt signal, thread won't shut down
- Poison pill with wrong sentinel value → consumer never terminates
- `volatile boolean running` without poison pill → consumer stuck in `take()` forever even after `running=false`

**Production / Spring Mapping**:
- `ThreadPoolExecutor` uses `BlockingQueue` internally for task queuing
- Spring `@Async` default uses `SimpleAsyncTaskExecutor` (unbounded!) — configure `ThreadPoolTaskExecutor` with queue capacity
- Kafka/SQS are distributed versions of this pattern — bounded partitions, consumer groups
- RabbitMQ `prefetchCount` = bounded queue capacity equivalent
