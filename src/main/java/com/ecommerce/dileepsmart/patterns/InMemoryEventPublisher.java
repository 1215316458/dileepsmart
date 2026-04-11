package com.ecommerce.dileepsmart.patterns;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.ecommerce.dileepsmart.enums.EventType;
import com.ecommerce.dileepsmart.models.Event;

public class InMemoryEventPublisher implements EventPublisher {
    private final Map<EventType, List<EventListener>> listeners = new EnumMap<>(EventType.class);

    @Override
    public void subscribe(EventType eventType, EventListener listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    @Override
    public void publish(Event event) {
        List<EventListener> subscribers = listeners.get(event.getEventType());
        if (subscribers != null) {
            for (EventListener listener : subscribers) {
                listener.onEvent(event);
            }
        }
    }
}
