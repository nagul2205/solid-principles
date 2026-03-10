package com.example.ecommerce.strategy;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Concrete Strategy implementation: Loyalty Discount.
 * Demonstrates Strategy Pattern with customer loyalty-based discount.
 * In production: Would query customer repository for loyalty information.
 */
public class LoyaltyDiscount implements DiscountStrategy {
    
    private static final double LOYALTY_DISCOUNT_PERCENTAGE = 0.10; // 10% discount
    private static final Money MINIMUM_ORDER_VALUE = new Money(30, Money.Currency.USD);
    
    // In production: this would come from customer service/repository
    private final LoyaltyCustomerService loyaltyService;

    public LoyaltyDiscount(LoyaltyCustomerService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    @Override
    public Money calculateDiscount(Order order) {
        if (!isApplicable(order)) {
            return Money.ZERO;
        }
        
        // Apply loyalty discount
        return order.getTotalAmount().multiply(LOYALTY_DISCOUNT_PERCENTAGE);
    }

    @Override
    public boolean isApplicable(Order order) {
        boolean isLoyalCustomer = loyaltyService.isLoyalCustomer(order.getCustomerId());
        boolean meetsMinimumAmount = order.getTotalAmount().isGreaterThanOrEqual(MINIMUM_ORDER_VALUE);
        
        return isLoyalCustomer && meetsMinimumAmount;
    }

    @Override
    public String getStrategyName() {
        return "LOYALTY_DISCOUNT";
    }

    /**
     * Interface to check if customer is loyal.
     * Demonstrates dependency injection - injected rather than hardcoded.
     */
    public interface LoyaltyCustomerService {
        boolean isLoyalCustomer(String customerId);
    }
}
