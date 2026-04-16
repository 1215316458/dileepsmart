package com.ecommerce.dileepsmart.concurrency;

public class RequestContext {
    private static final ThreadLocal<Long> currentUserId = new ThreadLocal<>();
    
    public static void setUserId(Long id) {
        currentUserId.set(id);
    }

    public static Long getUserId() {
        return currentUserId.get();
    }

    public static void clear() {
        currentUserId.remove();
    }
}
