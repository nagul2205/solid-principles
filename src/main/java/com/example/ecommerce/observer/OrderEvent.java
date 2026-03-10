package com.example.ecommerce.observer;

import com.example.ecommerce.domain.Order;

import java.time.LocalDateTime;

/**
 * Value object representing an order event.
 * Used by Observable to notify Observers.
 */
public class OrderEvent {
    private final String eventType;
    private final Order order;
    private final LocalDateTime timestamp;
    private final String description;

    public OrderEvent(String eventType, Order order, String description) {
        this.eventType = eventType;
        this.order = order;
        this.description = description;
        this.timestamp = LocalDateTime.now();
    }

    public String getEventType() {
        return eventType;
    }

    public Order getOrder() {
        return order;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "OrderEvent{" +
                "eventType='" + eventType + '\'' +
                ", orderId='" + order.getOrderId() + '\'' +
                ", timestamp=" + timestamp +
                ", description='" + description + '\'' +
                '}';
    }
}
