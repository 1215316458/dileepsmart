package com.ecommerce.dileepsmart.concurrency;

public class DeadlockDemo {

    private final Object inventoryLock = new Object();
    private final Object paymentLock = new Object();

    // --- DEADLOCK SCENARIO ---
    // Thread 1 locks inventory first, then tries payment
    // Thread 2 locks payment first, then tries inventory
    // Both stuck waiting for each other

    public void demonstrateDeadlock() {
        Thread thread1 = new Thread(() -> {
            synchronized (inventoryLock) {
                System.out.println("Thread 1: locked inventory");
                simulateDelay(100);
                System.out.println("Thread 1: trying to lock payment...");
                synchronized (paymentLock) {
                    System.out.println("Thread 1: locked payment");
                }
            }
        }, "Thread-1");

        Thread thread2 = new Thread(() -> {
            synchronized (paymentLock) {
                System.out.println("Thread 2: locked payment");
                simulateDelay(100);
                System.out.println("Thread 2: trying to lock inventory...");
                synchronized (inventoryLock) {
                    System.out.println("Thread 2: locked inventory");
                }
            }
        }, "Thread-2");

        thread1.start();
        thread2.start();

        // Both threads will hang — deadlock!
        // Thread 1 holds inventoryLock, waits for paymentLock
        // Thread 2 holds paymentLock, waits for inventoryLock
    }

    // --- FIX: Consistent Lock Ordering ---
    // Both threads lock in the SAME order: inventory first, then payment

    public void demonstrateFixed() {
        Thread thread1 = new Thread(() -> {
            synchronized (inventoryLock) {
                System.out.println("Thread 1: locked inventory");
                simulateDelay(100);
                synchronized (paymentLock) {
                    System.out.println("Thread 1: locked payment");
                    System.out.println("Thread 1: processing...");
                }
            }
        }, "Thread-1");

        Thread thread2 = new Thread(() -> {
            synchronized (inventoryLock) {  // same order as Thread 1
                System.out.println("Thread 2: locked inventory");
                simulateDelay(100);
                synchronized (paymentLock) {
                    System.out.println("Thread 2: locked payment");
                    System.out.println("Thread 2: processing...");
                }
            }
        }, "Thread-2");

        thread1.start();
        thread2.start();

        // No deadlock — both threads acquire locks in same order
        // Thread 2 waits for Thread 1 to release inventoryLock, then proceeds
    }

    private void simulateDelay(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
