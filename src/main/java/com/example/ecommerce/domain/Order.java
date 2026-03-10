package com.example.ecommerce.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Domain entity representing an Order.
 * Demonstrates Single Responsibility Principle - focuses only on domain state.
 * State management follows the State Pattern.
 */
public class Order {
    private String orderId;
    private String customerId;
    private List<OrderItem> items;
    private Money totalAmount;
    private Money discountAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private int fraudScore;
    private boolean paymentProcessed;

    // Private constructor for Builder Pattern
    private Order(Builder builder) {
        this.orderId = builder.orderId;
        this.customerId = builder.customerId;
        this.items = new ArrayList<>(builder.items);
        this.totalAmount = builder.totalAmount;
        this.discountAmount = builder.discountAmount;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.fraudScore = builder.fraudScore;
        this.paymentProcessed = builder.paymentProcessed;
    }

    // State transition methods - Strategy Pattern
    public void markAsProcessing() {
        if (this.status == OrderStatus.CREATED) {
            this.status = OrderStatus.PROCESSING;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void markAsPaid() {
        if (this.status == OrderStatus.PROCESSING) {
            this.status = OrderStatus.PAID;
            this.paymentProcessed = true;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void markAsCompleted() {
        if (this.status == OrderStatus.PAID) {
            this.status = OrderStatus.COMPLETED;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void markAsFailed() {
        this.status = OrderStatus.FAILED;
        this.updatedAt = LocalDateTime.now();
    }

    public void applyDiscount(Money discount) {
        Objects.requireNonNull(discount, "Discount cannot be null");
        this.discountAmount = discount;
        this.totalAmount = this.totalAmount.subtract(discount);
    }

    // Getters
    public String getOrderId() {
        return orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public List<OrderItem> getItems() {
        return new ArrayList<>(items);
    }

    public Money getTotalAmount() {
        return totalAmount;
    }

    public Money getDiscountAmount() {
        return discountAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public int getFraudScore() {
        return fraudScore;
    }

    public void setFraudScore(int fraudScore) {
        this.fraudScore = fraudScore;
    }

    public boolean isPaymentProcessed() {
        return paymentProcessed;
    }

    /**
     * Builder Pattern - Demonstrates creational pattern for complex object construction.
     * Ensures immutability and clear object creation.
     */
    public static class Builder {
        private String orderId;
        private String customerId;
        private List<OrderItem> items = new ArrayList<>();
        private Money totalAmount;
        private Money discountAmount = Money.ZERO;
        private OrderStatus status = OrderStatus.CREATED;
        private LocalDateTime createdAt = LocalDateTime.now();
        private LocalDateTime updatedAt = LocalDateTime.now();
        private int fraudScore = 0;
        private boolean paymentProcessed = false;

        public Builder orderId(String orderId) {
            this.orderId = Objects.requireNonNull(orderId, "Order ID cannot be null");
            return this;
        }

        public Builder customerId(String customerId) {
            this.customerId = Objects.requireNonNull(customerId, "Customer ID cannot be null");
            return this;
        }

        public Builder addItem(OrderItem item) {
            this.items.add(Objects.requireNonNull(item, "Item cannot be null"));
            return this;
        }

        public Builder addItems(List<OrderItem> items) {
            this.items.addAll(Objects.requireNonNull(items, "Items cannot be null"));
            return this;
        }

        public Builder totalAmount(Money amount) {
            this.totalAmount = Objects.requireNonNull(amount, "Amount cannot be null");
            return this;
        }

        public Builder discountAmount(Money discount) {
            this.discountAmount = Objects.requireNonNull(discount, "Discount cannot be null");
            return this;
        }

        public Builder status(OrderStatus status) {
            this.status = Objects.requireNonNull(status, "Status cannot be null");
            return this;
        }

        public Order build() {
            if (orderId == null || customerId == null || totalAmount == null) {
                throw new IllegalStateException("Order must have orderId, customerId, and totalAmount");
            }
            return new Order(this);
        }
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                ", fraudScore=" + fraudScore +
                '}';
    }
}
