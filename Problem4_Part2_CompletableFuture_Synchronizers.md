# Problem 4 — Part 2: CompletableFuture, Synchronizers & Deadlock

---

## Q5. CompletableFuture Pipeline — How does OrderProcessingService chain async stages?

**One-line**: CompletableFuture enables non-blocking async pipelines where each stage runs on a thread pool and passes its result to the next stage via `thenCompose`/`thenApply`.

**Detailed Explanation**:
- `thenApply(fn)` — transforms result synchronously (like `map`)
- `thenCompose(fn)` — chains another async operation (like `flatMap`) — avoids `CompletableFuture<CompletableFuture<T>>`
- `thenAccept(fn)` — consumes result, returns `CompletableFuture<Void>`
- `exceptionally(fn)` — catches exceptions, provides fallback (like catch block)
- `allOf(cf1, cf2, cf3)` — completes when ALL futures complete
- `anyOf(cf1, cf2, cf3)` — completes when FIRST future completes (racing)

**JVM Internals**:
- Default executor: `ForkJoinPool.commonPool()` (shared across JVM, size = CPU cores - 1)
- `*Async` variants (e.g., `thenApplyAsync`) submit to executor; non-async runs on completing thread
- Internally uses a Treiber stack (lock-free) of dependent actions
- When a stage completes, it pops and triggers all dependent stages
- `exceptionally` only catches from upstream stages — not downstream

**Code Reference** — `OrderProcessingService.java`:
```java
// 5-stage pipeline: validate → reserve → payment → confirm → notify
public CompletableFuture<Order> processOrder(Order order) {
    return CompletableFuture.supplyAsync(() -> validateOrder(order))
        .thenCompose(validated -> reserveInventory(validated))
        .thenCompose(reserved -> processPayment(reserved))
        .thenApply(paid -> confirmOrder(paid))
        .thenAccept(confirmed -> sendNotification(confirmed))
        .exceptionally(ex -> {
            compensate(order);  // Rollback on any failure
            return null;
        });
}

// allOf — batch processing
CompletableFuture.allOf(future1, future2, future3)
    .thenRun(() -> System.out.println("All orders processed"));

// anyOf — fastest payment provider wins
CompletableFuture.anyOf(paypal, stripe, razorpay)
    .thenAccept(result -> System.out.println("Fastest: " + result));
```

**What Breaks**:
- Not using `*Async` variant → long-running stage blocks the completing thread (steals ForkJoinPool thread)
- `allOf` returns `CompletableFuture<Void>` — you must manually get results from individual futures
- `anyOf` returns `CompletableFuture<Object>` — type safety lost, need casting
- `exceptionally` returns a value — if you return null for `CompletableFuture<Order>`, downstream `thenApply` gets null → NPE
- Common pool exhaustion: if all threads are blocked (I/O), entire JVM slows down. Fix: use custom executor `Executors.newFixedThreadPool(20)`
- No built-in timeout before Java 9. Java 9+ has `orTimeout(5, SECONDS)` and `completeOnTimeout(default, 5, SECONDS)`

**Production / Spring Mapping**:
- Spring `@Async` returns `CompletableFuture<T>` — Spring wraps method in async proxy
- Spring WebFlux `Mono`/`Flux` is the reactive equivalent (non-blocking all the way)
- Saga pattern for distributed transactions = `exceptionally` compensation at scale
- Circuit breaker (Resilience4j) wraps CompletableFuture stages

---

## Q6. CountDownLatch, Semaphore, CyclicBarrier — Explain FlashSaleManager's 3 synchronizers

**One-line**: CountDownLatch gates threads until N events occur (one-shot), Semaphore limits concurrent access to N permits, CyclicBarrier synchronizes N threads at a common point (reusable).

**Detailed Explanation**:

**CountDownLatch(3)** — "Wait until 3 services are ready":
- `countDown()` decrements count (non-blocking)
- `await()` blocks until count reaches 0
- One-shot — cannot be reset after reaching 0

**Semaphore(100)** — "Only 100 concurrent users in flash sale":
- `acquire()` takes a permit (blocks if none available)
- `release()` returns a permit
- NOT reentrant — same thread acquiring twice needs 2 permits

**CyclicBarrier(10)** — "Process orders in batches of 10":
- `await()` blocks until 10 threads all call `await()`
- Then all 10 are released simultaneously
- "Cyclic" — automatically resets, can be reused for next batch

**JVM Internals**:
- CountDownLatch: built on AQS shared mode. `state` = count. `countDown()` CAS decrements. `await()` parks if state > 0
- Semaphore: built on AQS shared mode. `state` = available permits. `acquire()` CAS decrements, parks if < 0
- CyclicBarrier: uses `ReentrantLock` + `Condition`. Maintains generation count. Last arriving thread signals all waiters and resets

**Code Reference** — `FlashSaleManager.java`:
```java
private final CountDownLatch servicesReady = new CountDownLatch(3);
private final Semaphore concurrentLimit = new Semaphore(100);
private final CyclicBarrier batchBarrier = new CyclicBarrier(10, () -> {
    System.out.println("Batch of 10 ready — processing!");
});

// Service startup
public void serviceInitialized() {
    servicesReady.countDown();  // 3 → 2 → 1 → 0
}

// Flash sale entry
public boolean attemptPurchase(Long userId) throws InterruptedException {
    servicesReady.await();           // Block until all 3 services ready
    concurrentLimit.acquire();       // Block if 100 users already in
    try {
        // CAS loop for stock
        return tryDecrementStock();
    } finally {
        concurrentLimit.release();   // Always release permit
    }
}

// Batch processing
public void addToBatch() throws Exception {
    batchBarrier.await();  // Blocks until 10 threads arrive
    // All 10 released here simultaneously
}
```

**What Breaks**:
- CountDownLatch: calling `countDown()` more than N times → no effect (count stays 0), but `await()` without timeout → hangs forever if a service crashes before counting down
- Semaphore: forgetting `release()` in finally → permit leak → eventually no one can acquire → system freezes
- Semaphore: `release()` without `acquire()` → permits exceed initial count → more concurrent users than intended
- CyclicBarrier: if one thread throws exception during `await()` → barrier is "broken" → all other waiting threads get `BrokenBarrierException`
- CyclicBarrier: if thread count doesn't divide evenly (e.g., 25 threads, barrier=10) → last 5 threads wait forever

**Production / Spring Mapping**:
- CountDownLatch: Spring Boot `ApplicationReadyEvent` — app waits until all beans initialized
- Semaphore: API rate limiting (Resilience4j `RateLimiter` / `Bulkhead`)
- CyclicBarrier: batch processing in data pipelines, parallel test execution
- AWS: SQS batch receive (up to 10 messages) is conceptually similar to CyclicBarrier batching

---

## Q7. Deadlock — Explain DeadlockDemo and the fix

**One-line**: Deadlock occurs when two threads each hold a lock the other needs; fix by always acquiring locks in a consistent global order.

**Detailed Explanation**:
- 4 conditions for deadlock (ALL must be true):
  1. Mutual exclusion — locks are exclusive
  2. Hold and wait — thread holds one lock while waiting for another
  3. No preemption — locks can't be forcibly taken
  4. Circular wait — Thread A waits for B's lock, B waits for A's lock

**Code Reference** — `DeadlockDemo.java`:
```java
// DEADLOCK scenario
private final Object inventoryLock = new Object();
private final Object paymentLock = new Object();

// Thread 1: locks inventory → waits for payment
synchronized(inventoryLock) {
    Thread.sleep(100);
    synchronized(paymentLock) { /* never reaches here */ }
}

// Thread 2: locks payment → waits for inventory
synchronized(paymentLock) {
    Thread.sleep(100);
    synchronized(inventoryLock) { /* never reaches here */ }
}

// FIX: Consistent lock ordering — ALWAYS inventory first, then payment
// Thread 1:
synchronized(inventoryLock) { synchronized(paymentLock) { /* works */ } }
// Thread 2:
synchronized(inventoryLock) { synchronized(paymentLock) { /* works */ } }
```

**JVM Internals**:
- JVM does NOT detect or prevent deadlocks automatically
- `jstack <pid>` or `jcmd <pid> Thread.dump` shows "Found one Java-level deadlock" with thread dump
- `ThreadMXBean.findDeadlockedThreads()` programmatic detection
- Each object's monitor has an owner thread and a wait set (EntryList)
- When deadlocked, both threads are in BLOCKED state permanently

**What Breaks**:
- Deadlock is silent — no exception thrown, threads just freeze
- In production: request threads deadlock → thread pool exhausted → entire service unresponsive → cascading failure
- `tryLock(timeout)` with `ReentrantLock` is better than `synchronized` — allows timeout and avoidance
- Lock ordering must be documented and enforced project-wide — one violation anywhere causes deadlock

**Production / Spring Mapping**:
- Database deadlocks: DB detects and kills one transaction (`DeadlockLoserDataAccessException` in Spring)
- Distributed deadlocks: service A calls B, B calls A with locks → use timeouts + circuit breakers
- Spring `@Transactional` with multiple table locks → ensure consistent table access order
- Monitoring: thread dump analysis tools (VisualVM, JFR, Datadog APM)

---

## Q8. ScheduledExecutorService — scheduleAtFixedRate vs scheduleWithFixedDelay

**One-line**: `scheduleAtFixedRate` runs at fixed intervals regardless of task duration; `scheduleWithFixedDelay` waits a fixed delay AFTER each task completes.

**Detailed Explanation**:
- `scheduleAtFixedRate(task, 0, 5, SECONDS)` — runs at t=0, t=5, t=10... even if task takes 3s
- If task takes longer than period (e.g., 7s with 5s rate) → next execution starts immediately after (no overlap, but drift)
- `scheduleWithFixedDelay(task, 0, 5, SECONDS)` — if task takes 3s, next starts at t=8 (3+5), then t=16 (3+5+3+5)
- Fixed rate = consistent frequency (metrics collection). Fixed delay = consistent gap (polling)

**Code Reference** — `ScheduledTaskManager.java`:
```java
private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

// Fixed rate — inventory check every 30 seconds
scheduler.scheduleAtFixedRate(() -> checkInventoryLevels(), 0, 30, TimeUnit.SECONDS);

// Fixed delay — 10 second gap between order cleanups
scheduler.scheduleWithFixedDelay(() -> cleanupAbandonedOrders(), 0, 10, TimeUnit.SECONDS);

// Graceful shutdown
public void shutdown() {
    scheduler.shutdown();                          // No new tasks
    if (!scheduler.awaitTermination(60, SECONDS)) {
        scheduler.shutdownNow();                   // Interrupt running tasks
    }
}
```

**What Breaks**:
- Exception in scheduled task → task silently stops, no future executions. Always wrap in try-catch!
- `Executors.newScheduledThreadPool(1)` with slow task → all other scheduled tasks delayed (single thread)
- `shutdownNow()` without `shutdown()` first → tasks interrupted abruptly, data corruption possible
- Not calling shutdown at all → JVM won't exit (non-daemon threads keep it alive)

**Production / Spring Mapping**:
- Spring `@Scheduled(fixedRate=5000)` = `scheduleAtFixedRate`
- Spring `@Scheduled(fixedDelay=5000)` = `scheduleWithFixedDelay`
- Spring `@Scheduled(cron="0 */5 * * * *")` = cron-based (more flexible)
- AWS: CloudWatch Events / EventBridge rules = distributed scheduled tasks
- For distributed scheduling: Quartz Scheduler, Spring Cloud Task, AWS Step Functions
