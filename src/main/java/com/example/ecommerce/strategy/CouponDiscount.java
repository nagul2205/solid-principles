package com.example.ecommerce.strategy;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Concrete Strategy implementation: Coupon Discount.
 * Demonstrates Strategy Pattern with coupon-based discount.
 */
public class CouponDiscount implements DiscountStrategy {
    
    private final String couponCode;
    private final double discountPercentage;
    private final Money minimumOrderValue;
    private final int maxUses;
    private int timesUsed;

    public CouponDiscount(String couponCode, double discountPercentage, Money minimumOrderValue) {
        this(couponCode, discountPercentage, minimumOrderValue, Integer.MAX_VALUE);
    }

    public CouponDiscount(String couponCode, double discountPercentage, Money minimumOrderValue, int maxUses) {
        this.couponCode = couponCode;
        this.discountPercentage = discountPercentage;
        this.minimumOrderValue = minimumOrderValue;
        this.maxUses = maxUses;
        this.timesUsed = 0;
    }

    @Override
    public Money calculateDiscount(Order order) {
        if (!isApplicable(order)) {
            return Money.ZERO;
        }
        
        // Apply coupon discount
        timesUsed++;
        return order.getTotalAmount().multiply(discountPercentage);
    }

    @Override
    public boolean isApplicable(Order order) {
        boolean hasNotExceededMaxUses = timesUsed < maxUses;
        boolean meetsMinimumAmount = order.getTotalAmount().isGreaterThanOrEqual(minimumOrderValue);
        
        return hasNotExceededMaxUses && meetsMinimumAmount;
    }

    @Override
    public String getStrategyName() {
        return "COUPON_DISCOUNT: " + couponCode;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public int getTimesUsed() {
        return timesUsed;
    }
}
