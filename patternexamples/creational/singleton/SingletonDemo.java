package patternexamples.creational.singleton;

/**
 * SINGLETON PATTERN
 * 
 * Intent: Ensure a class has only ONE instance and provide a global access point.
 * 
 * When to use:
 * - Database connection pool (one pool shared across app)
 * - Logger, Configuration manager, Thread pool
 * - Spring beans are singletons by default (@Scope("singleton"))
 * 
 * JVM Internals:
 * - Eager: instance created at class loading time (ClassLoader guarantees thread safety)
 * - Lazy + synchronized: heavy — every get() acquires monitor lock
 * - Double-checked locking: volatile prevents instruction reordering (object published before constructor completes)
 * - Enum: JVM guarantees single instance, serialization-safe, reflection-safe
 * - Bill Pugh: inner static class loaded lazily by ClassLoader (best approach)
 */
public class SingletonDemo {

    // ========== 1. EAGER SINGLETON (like your IdGenerator.java) ==========
    static class EagerSingleton {
        private static final EagerSingleton INSTANCE = new EagerSingleton();
        private int count = 0;

        private EagerSingleton() {} // private constructor

        public static EagerSingleton getInstance() {
            return INSTANCE;
        }

        public int nextId() { return ++count; }
    }

    // ========== 2. LAZY SINGLETON (not thread-safe) ==========
    static class LazySingleton {
        private static LazySingleton instance;

        private LazySingleton() {}

        // BROKEN in multithreaded — two threads can both see instance==null
        public static LazySingleton getInstance() {
            if (instance == null) {
                instance = new LazySingleton();
            }
            return instance;
        }
    }

    // ========== 3. DOUBLE-CHECKED LOCKING (thread-safe, lazy) ==========
    static class DCLSingleton {
        // volatile is CRITICAL — prevents reordering of constructor and reference assignment
        private static volatile DCLSingleton instance;

        private DCLSingleton() {}

        public static DCLSingleton getInstance() {
            if (instance == null) {                // First check (no lock)
                synchronized (DCLSingleton.class) {
                    if (instance == null) {        // Second check (with lock)
                        instance = new DCLSingleton();
                    }
                }
            }
            return instance;
        }
    }

    // ========== 4. ENUM SINGLETON (Joshua Bloch's recommended) ==========
    enum EnumSingleton {
        INSTANCE;

        private int count = 0;

        public int nextId() { return ++count; }
        // JVM guarantees: single instance, serialization-safe, reflection-safe
        // Cannot use lazy initialization though
    }

    // ========== 5. BILL PUGH / HOLDER PATTERN (best practice) ==========
    static class BillPughSingleton {
        private BillPughSingleton() {}

        // Inner class not loaded until getInstance() called — lazy!
        // ClassLoader guarantees thread safety — no synchronized needed
        private static class Holder {
            private static final BillPughSingleton INSTANCE = new BillPughSingleton();
        }

        public static BillPughSingleton getInstance() {
            return Holder.INSTANCE;
        }
    }

    // ========== WHAT BREAKS ==========
    // 1. Reflection attack: Constructor.setAccessible(true) → creates second instance
    //    Fix: throw exception in constructor if INSTANCE != null
    // 2. Serialization: readObject() creates new instance
    //    Fix: implement readResolve() { return INSTANCE; }
    // 3. Cloning: clone() creates new instance
    //    Fix: override clone() to return INSTANCE or don't implement Cloneable

    public static void main(String[] args) {
        // Eager
        EagerSingleton e1 = EagerSingleton.getInstance();
        EagerSingleton e2 = EagerSingleton.getInstance();
        System.out.println("Eager: same instance? " + (e1 == e2)); // true
        System.out.println("Eager: id1=" + e1.nextId() + ", id2=" + e2.nextId()); // 1, 2

        // Enum
        System.out.println("Enum: id=" + EnumSingleton.INSTANCE.nextId()); // 1

        // Bill Pugh
        BillPughSingleton b1 = BillPughSingleton.getInstance();
        BillPughSingleton b2 = BillPughSingleton.getInstance();
        System.out.println("BillPugh: same? " + (b1 == b2)); // true
    }
}
