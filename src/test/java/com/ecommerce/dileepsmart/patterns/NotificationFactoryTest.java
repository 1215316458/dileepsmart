package com.ecommerce.dileepsmart.patterns;

import com.ecommerce.dileepsmart.enums.EventType;
import org.junit.Test;
import static org.junit.Assert.*;

public class NotificationFactoryTest {

    @Test
    public void testOrderPlacedMessage() {
        String msg = NotificationFactory.create(EventType.ORDER_PLACED);
        assertNotNull(msg);
        assertTrue(msg.toLowerCase().contains("order"));
    }

    @Test
    public void testOrderShippedMessage() {
        String msg = NotificationFactory.create(EventType.ORDER_SHIPPED);
        assertNotNull(msg);
        assertTrue(msg.toLowerCase().contains("shipped"));
    }

    @Test
    public void testStockLowMessage() {
        String msg = NotificationFactory.create(EventType.STOCK_LOW);
        assertNotNull(msg);
        assertTrue(msg.toLowerCase().contains("stock"));
    }

    @Test
    public void testUserRegisteredMessage() {
        String msg = NotificationFactory.create(EventType.USER_REGISTERED);
        assertNotNull(msg);
        assertTrue(msg.toLowerCase().contains("registered"));
    }

    @Test
    public void testEachEventTypeReturnsDifferentMessage() {
        String msg1 = NotificationFactory.create(EventType.ORDER_PLACED);
        String msg2 = NotificationFactory.create(EventType.STOCK_LOW);
        assertNotEquals(msg1, msg2);
    }
}
