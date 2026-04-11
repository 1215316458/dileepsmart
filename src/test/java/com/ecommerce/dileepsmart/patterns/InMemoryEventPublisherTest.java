package com.ecommerce.dileepsmart.patterns;

import java.util.ArrayList;
import java.util.List;
import com.ecommerce.dileepsmart.enums.EventType;
import com.ecommerce.dileepsmart.models.Event;
import org.junit.Test;
import static org.junit.Assert.*;

public class InMemoryEventPublisherTest {

    @Test
    public void testSubscribeAndPublish() {
        InMemoryEventPublisher publisher = new InMemoryEventPublisher();
        List<String> received = new ArrayList<>();

        publisher.subscribe(EventType.ORDER_PLACED, event -> received.add("got it"));
        publisher.publish(new Event(EventType.ORDER_PLACED, "Order #1"));

        assertEquals(1, received.size());
        assertEquals("got it", received.get(0));
    }

    @Test
    public void testMultipleListeners() {
        InMemoryEventPublisher publisher = new InMemoryEventPublisher();
        List<String> received = new ArrayList<>();

        publisher.subscribe(EventType.ORDER_PLACED, event -> received.add("listener1"));
        publisher.subscribe(EventType.ORDER_PLACED, event -> received.add("listener2"));
        publisher.publish(new Event(EventType.ORDER_PLACED, "Order #1"));

        assertEquals(2, received.size());
        assertTrue(received.contains("listener1"));
        assertTrue(received.contains("listener2"));
    }

    @Test
    public void testDifferentEventTypes() {
        InMemoryEventPublisher publisher = new InMemoryEventPublisher();
        List<String> received = new ArrayList<>();

        publisher.subscribe(EventType.ORDER_PLACED, event -> received.add("order"));
        publisher.subscribe(EventType.STOCK_LOW, event -> received.add("stock"));

        publisher.publish(new Event(EventType.ORDER_PLACED, "data"));

        assertEquals(1, received.size());
        assertEquals("order", received.get(0));
    }

    @Test
    public void testPublishWithNoSubscribers() {
        InMemoryEventPublisher publisher = new InMemoryEventPublisher();
        // Should not throw
        publisher.publish(new Event(EventType.USER_REGISTERED, "data"));
    }

    @Test
    public void testEventDataPassedToListener() {
        InMemoryEventPublisher publisher = new InMemoryEventPublisher();
        List<Object> receivedData = new ArrayList<>();

        publisher.subscribe(EventType.ORDER_SHIPPED, event -> receivedData.add(event.getData()));
        publisher.publish(new Event(EventType.ORDER_SHIPPED, "Order #99"));

        assertEquals(1, receivedData.size());
        assertEquals("Order #99", receivedData.get(0));
    }
}
