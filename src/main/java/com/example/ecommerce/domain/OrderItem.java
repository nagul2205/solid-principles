package com.example.ecommerce.domain;

import java.util.Objects;

/**
 * Domain entity representing an item in an order.
 * SRP: Focuses only on item-specific domain logic.
 */
public class OrderItem {
    private String productId;
    private String productName;
    private int quantity;
    private Money unitPrice;
    private Money subtotal;

    public OrderItem(String productId, String productName, int quantity, Money unitPrice) {
        this.productId = Objects.requireNonNull(productId, "Product ID cannot be null");
        this.productName = Objects.requireNonNull(productName, "Product name cannot be null");
        
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
        
        this.unitPrice = Objects.requireNonNull(unitPrice, "Unit price cannot be null");
        this.subtotal = unitPrice.multiply(quantity);
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Money getSubtotal() {
        return subtotal;
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "productId='" + productId + '\'' +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice +
                ", subtotal=" + subtotal +
                '}';
    }
}
