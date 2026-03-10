package com.example.ecommerce.strategy;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

import java.time.LocalDate;
import java.time.Month;

/**
 * Concrete Strategy implementation: Festival Discount.
 * Demonstrates:
 * - Strategy Pattern: Encapsulates festival discount algorithm
 * - Liskov Substitution: Can be used wherever DiscountStrategy is expected
 * - OCP: Can be extended for specific festivals without modifying existing code
 */
public class FestivalDiscount implements DiscountStrategy {
    
    private static final double DISCOUNT_PERCENTAGE = 0.15; // 15% discount
    private static final Money MINIMUM_ORDER_VALUE = new Money(50, Money.Currency.USD);

    @Override
    public Money calculateDiscount(Order order) {
        if (!isApplicable(order)) {
            return Money.ZERO;
        }
        
        // Apply 15% discount
        return order.getTotalAmount().multiply(DISCOUNT_PERCENTAGE);
    }

    @Override
    public boolean isApplicable(Order order) {
        // Check if order qualifies for festival discount
        LocalDate today = LocalDate.now();
        boolean isFestivalPeriod = isFestivalTime(today);
        boolean meetsMinimumAmount = order.getTotalAmount().isGreaterThanOrEqual(MINIMUM_ORDER_VALUE);
        
        return isFestivalPeriod && meetsMinimumAmount;
    }

    private boolean isFestivalTime(LocalDate date) {
        // Simplified: offer discounts during December (holidays) and specific months
        // In production: would be based on configurable festival dates
        Month month = date.getMonth();
        return month == Month.DECEMBER || month == Month.NOVEMBER;
    }

    @Override
    public String getStrategyName() {
        return "FESTIVAL_DISCOUNT";
    }
}
