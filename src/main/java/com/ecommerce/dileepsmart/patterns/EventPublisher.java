package com.ecommerce.dileepsmart.patterns;

import com.ecommerce.dileepsmart.models.Event;
import com.ecommerce.dileepsmart.enums.EventType;

public interface EventPublisher {
    void publish(Event event);
    void subscribe(EventType eventType, EventListener listener);
}
