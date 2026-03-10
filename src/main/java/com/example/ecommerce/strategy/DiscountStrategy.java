package com.example.ecommerce.strategy;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Strategy Pattern interface for applying discounts.
 * Demonstrates:
 * - Strategy Pattern: Behavioral design pattern for algorithm selection
 * - DIP: Depend on abstraction (DiscountStrategy), not concrete discount implementations
 * - OCP: New discount strategies can be added without modifying order processing
 * - SRP: Each strategy focused on one discount calculation approach
 * 
 * Different discount strategies can be applied based on:
 * - Customer type (loyal, new, VIP)
 * - Time period (festival, holiday, seasonal)
 * - Promotional campaign (coupon, bulk discount)
 */
public interface DiscountStrategy {
    /**
     * Calculate discount for an order
     * @param order The order to calculate discount for
     * @return The discount amount (as Money)
     */
    Money calculateDiscount(Order order);

    /**
     * Check if this strategy is applicable to the order
     */
    boolean isApplicable(Order order);

    /**
     * Get the discount strategy name for logging/reporting
     */
    String getStrategyName();
}
