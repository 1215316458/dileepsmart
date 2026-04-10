package com.ecommerce.dileepsmart.util;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerator {
    private static final IdGenerator INSTANCE = new IdGenerator();
    private AtomicLong id = new AtomicLong(1L);

    private IdGenerator() {

    }

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public long nextId() {
        return id.getAndIncrement();
    }
}
