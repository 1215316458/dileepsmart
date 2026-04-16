package com.ecommerce.dileepsmart.concurrency;

public class JavaMemoryModelDemo {

    // --- 1. Visibility Problem WITHOUT volatile ---
    // Thread may cache 'running' in CPU register and never see the update
    private static boolean running = true;

    public static void demonstrateVisibilityProblem() throws InterruptedException {
        Thread worker = new Thread(() -> {
            int count = 0;
            while (running) {
                count++;
                // Worker might NEVER see running = false
                // because it reads from CPU cache, not main memory
            }
            System.out.println("[No Volatile] Worker stopped after count: " + count);
        });

        worker.start();
        Thread.sleep(100);
        running = false; // Main thread sets to false
        System.out.println("[No Volatile] Main thread set running = false");
        // Worker thread might still be running — it cached running = true!

        worker.join(2000); // Wait max 2 seconds
        if (worker.isAlive()) {
            System.out.println("[No Volatile] Worker is STILL RUNNING — visibility problem!");
            worker.interrupt(); // Force stop for demo
        }
    }

    // --- 2. Visibility FIX with volatile ---
    // volatile forces reads/writes to go through main memory
    private static volatile boolean runningFixed = true;

    public static void demonstrateVolatileFix() throws InterruptedException {
        Thread worker = new Thread(() -> {
            int count = 0;
            while (runningFixed) {
                count++;
            }
            System.out.println("[Volatile] Worker stopped after count: " + count);
        });

        worker.start();
        Thread.sleep(100);
        runningFixed = false;
        System.out.println("[Volatile] Main thread set runningFixed = false");

        worker.join(2000);
        if (!worker.isAlive()) {
            System.out.println("[Volatile] Worker stopped correctly — volatile works!");
        }
    }

    // --- 3. Stack vs Heap ---
    // Demonstrates where different types of data live in memory
    public static void demonstrateStackVsHeap() {
        // STACK (per thread, fast, auto-cleaned):
        int quantity = 5;              // primitive → stack
        long productId = 100L;         // primitive → stack
        boolean inStock = true;        // primitive → stack

        // HEAP (shared, GC-managed):
        String name = new String("Laptop");  // object → heap, reference → stack
        int[] prices = {100, 200, 300};      // array object → heap, reference → stack

        // When this method returns:
        // - Stack variables (quantity, productId, inStock, name ref, prices ref) → gone instantly
        // - Heap objects (String "Laptop", int[] array) → eligible for GC if no other references

        System.out.println("[Memory] Stack: primitives and references (quantity=" + quantity + ")");
        System.out.println("[Memory] Heap: objects (name=" + name + ", prices length=" + prices.length + ")");
        System.out.println("[Memory] Each thread has its own stack, but heap is shared");
    }

    // --- 4. GC Basics — why short-lived stream objects are efficient ---
    public static void demonstrateGCBasics() {
        // Young Generation (Eden Space):
        // - New objects are created here
        // - Short-lived objects (stream intermediates, lambdas) die here
        // - Minor GC cleans Eden frequently — very fast

        // Old Generation (Tenured Space):
        // - Objects that survive multiple GC cycles get promoted here
        // - Long-lived objects (repositories, services, caches)
        // - Major GC cleans here — slower, less frequent

        System.out.println("[GC] Young Gen: short-lived objects (stream results, temp variables)");
        System.out.println("[GC] Old Gen: long-lived objects (repositories, caches, singletons)");
        System.out.println("[GC] Streams are efficient: intermediate objects die in Young Gen");
        System.out.println("[GC] Minor GC (Young Gen) is fast, Major GC (Old Gen) is slow");

        // Example: this stream creates many short-lived objects
        // All intermediate objects (filtered list, mapped list) die in Young Gen
        long count = java.util.stream.IntStream.range(0, 10000)
                .filter(i -> i % 2 == 0)
                .mapToObj(i -> "item-" + i)  // 5000 String objects created
                .count();
        // After this line, all 5000 strings are eligible for GC in Young Gen
        System.out.println("[GC] Processed " + count + " items — temp objects already eligible for GC");
    }

    // --- 5. Happens-Before Relationships ---
    // These guarantee visibility between threads:
    //
    // 1. synchronized: unlock happens-before next lock on same monitor
    //    Thread 1: synchronized(lock) { x = 1; }
    //    Thread 2: synchronized(lock) { print(x); }  → guaranteed to see 1
    //
    // 2. volatile: write happens-before next read of same variable
    //    Thread 1: volatileFlag = true;
    //    Thread 2: if (volatileFlag) → guaranteed to see true
    //
    // 3. Thread.start(): everything before start() is visible to the new thread
    //    x = 42;
    //    thread.start();  → new thread sees x = 42
    //
    // 4. Thread.join(): everything in the thread is visible after join()
    //    thread.join();
    //    print(result);  → sees whatever the thread wrote

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Stack vs Heap ===");
        demonstrateStackVsHeap();

        System.out.println("\n=== GC Basics ===");
        demonstrateGCBasics();

        System.out.println("\n=== Volatile Fix ===");
        demonstrateVolatileFix();

        // Uncomment to see visibility problem (may hang):
        // System.out.println("\n=== Visibility Problem ===");
        // demonstrateVisibilityProblem();
    }
}
