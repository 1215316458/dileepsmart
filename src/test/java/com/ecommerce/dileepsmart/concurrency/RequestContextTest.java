package com.ecommerce.dileepsmart.concurrency;

import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;

public class RequestContextTest {

    @After
    public void cleanup() {
        RequestContext.clear();
    }

    @Test
    public void testSetAndGetUserId() {
        RequestContext.setUserId(1L);
        assertEquals(Long.valueOf(1L), RequestContext.getUserId());
    }

    @Test
    public void testClear() {
        RequestContext.setUserId(1L);
        RequestContext.clear();
        assertNull(RequestContext.getUserId());
    }

    @Test
    public void testThreadIsolation() throws InterruptedException {
        RequestContext.setUserId(1L);

        Thread other = new Thread(() -> {
            // Other thread should NOT see main thread's userId
            assertNull(RequestContext.getUserId());
            RequestContext.setUserId(2L);
            assertEquals(Long.valueOf(2L), RequestContext.getUserId());
            RequestContext.clear();
        });
        other.start();
        other.join();

        // Main thread's value should be unchanged
        assertEquals(Long.valueOf(1L), RequestContext.getUserId());
    }
}
