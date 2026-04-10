package com.ecommerce.dileepsmart.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class IdGeneratorTest {

    @Test
    public void testSingletonInstance() {
        IdGenerator a = IdGenerator.getInstance();
        IdGenerator b = IdGenerator.getInstance();
        assertSame(a, b);
    }

    @Test
    public void testNextIdIsSequential() {
        IdGenerator generator = IdGenerator.getInstance();
        long first = generator.nextId();
        long second = generator.nextId();
        assertEquals(first + 1, second);
    }

    @Test
    public void testNextIdIsAlwaysIncreasing() {
        IdGenerator generator = IdGenerator.getInstance();
        long prev = generator.nextId();
        for (int i = 0; i < 5; i++) {
            long next = generator.nextId();
            assertTrue(next > prev);
            prev = next;
        }
    }
}
