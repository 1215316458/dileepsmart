package com.ecommerce.dileepsmart.concurrency;

import java.util.ArrayList;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class OrderCounterTest {

    private OrderCounter counter;

    @Before
    public void setUp() {
        counter = new OrderCounter();
    }

    @Test
    public void testIncrement() {
        counter.increment();
        assertEquals(1, counter.getCount());
    }

    @Test
    public void testReset() {
        counter.increment();
        counter.increment();
        counter.reset();
        assertEquals(0, counter.getCount());
    }

    @Test
    public void testConcurrentIncrement() throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            Thread t = new Thread(() -> counter.increment());
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join();
        }
        assertEquals(1000, counter.getCount());
    }
}
