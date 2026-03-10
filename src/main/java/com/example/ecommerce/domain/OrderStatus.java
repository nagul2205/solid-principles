package com.example.ecommerce.domain;

/**
 * Enum representing the various states an Order can be in.
 * State Pattern demonstration.
 */
public enum OrderStatus {
    CREATED("Order created"),
    PROCESSING("Order is being processed"),
    PAID("Payment completed"),
    FAILED("Order processing failed"),
    COMPLETED("Order completed successfully");

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
