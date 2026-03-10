package com.example.ecommerce.observer;

/**
 * Observer interface for Order events.
 * Demonstrates Observer Pattern - Behavioral design pattern.
 * Enables:
 * - Loose coupling between Order and event listeners
 * - Multiple listeners can react to same event independently
 * - Listeners can be added/removed at runtime
 */
public interface OrderObserver {
    /**
     * Called when an order event occurs
     * @param event The order event details
     */
    void update(OrderEvent event);

    /**
     * Unique identifier for this observer
     */
    String getObserverId();
}
