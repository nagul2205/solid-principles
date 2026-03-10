package com.example.ecommerce.observer;

/**
 * Observable interface for Order events.
 * Demonstrates Observable pattern - Behavioral design pattern.
 * Allows registration and notification of observers without tight coupling.
 */
public interface OrderObservable {
    /**
     * Register an observer to receive order events
     */
    void registerObserver(OrderObserver observer);

    /**
     * Unregister an observer
     */
    void unregisterObserver(OrderObserver observer);

    /**
     * Notify all observers of an event
     */
    void notifyObservers(OrderEvent event);
}
