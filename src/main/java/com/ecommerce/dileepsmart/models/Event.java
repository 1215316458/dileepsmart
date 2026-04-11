package com.ecommerce.dileepsmart.models;

import java.time.LocalDateTime;

import com.ecommerce.dileepsmart.enums.EventType;

public class Event {
    private EventType eventType;
    private Object data;
    private LocalDateTime timeStamp;

    public Event(EventType eventType, Object data) {
        this.eventType = eventType;
        this.data = data;
        this.timeStamp = LocalDateTime.now();
    }

    public EventType getEventType() {
        return eventType;
    }

    public Object getData() {
        return data;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }
}
