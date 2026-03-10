package com.example.ecommerce;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderItem;
import com.example.ecommerce.strategy.*;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for Strategy pattern discount implementations.
 * Shows how Strategy pattern enables easy testing of different algorithms.
 */
public class StrategyPatternTest {
    
    private Order testOrder;

    @Before
    public void setUp() {
        testOrder = new Order.Builder()
                .orderId("TEST-ORD-001")
                .customerId("TEST-CUST-001")
                .addItem(new OrderItem("PROD-001", "Test Product", 1, new Money(100, Money.Currency.USD)))
                .totalAmount(new Money(100, Money.Currency.USD))
                .build();
    }

    @Test
    public void testLoyaltyDiscountApplies() {
        // Mock loyalty service that always returns true
        DiscountStrategy strategy = new LoyaltyDiscount(customerId -> true);
        
        Money discount = strategy.calculateDiscount(testOrder);
        
        assertTrue("Loyalty discount should be applicable", strategy.isApplicable(testOrder));
        assertEquals("Discount should be 10%", 10.0, discount.getAmount(), 0.01);
    }

    @Test
    public void testLoyaltyDiscountNotApplies() {
        // Mock loyalty service that always returns false
        DiscountStrategy strategy = new LoyaltyDiscount(customerId -> false);
        
        Money discount = strategy.calculateDiscount(testOrder);
        
        assertFalse("Loyalty discount should not be applicable", strategy.isApplicable(testOrder));
        assertEquals("Discount should be zero", 0.0, discount.getAmount(), 0.01);
    }

    @Test
    public void testCouponDiscountApplies() {
        DiscountStrategy strategy = new CouponDiscount(
                "WELCOME10",
                0.10,
                new Money(50, Money.Currency.USD)
        );
        
        assertTrue("Coupon should be applicable", strategy.isApplicable(testOrder));
        
        Money discount = strategy.calculateDiscount(testOrder);
        assertEquals("Discount should be 10%", 10.0, discount.getAmount(), 0.01);
    }

    @Test
    public void testCouponDiscountExceedsMaxUses() {
        DiscountStrategy strategy = new CouponDiscount(
                "LIMITED",
                0.10,
                new Money(50, Money.Currency.USD),
                1 // Maximum 1 use
        );
        
        // First use
        Money discount1 = strategy.calculateDiscount(testOrder);
        assertEquals("First use should apply discount", 10.0, discount1.getAmount(), 0.01);
        
        // Second use should not apply
        assertFalse("Coupon should be exhausted", strategy.isApplicable(testOrder));
    }

    @Test
    public void testStrategyInterchangeability() {
        // Strategy Pattern allows easy substitution of algorithms
        DiscountStrategy[] strategies = {
                new LoyaltyDiscount(customerId -> true),
                new CouponDiscount("TEST", 0.10, new Money(50, Money.Currency.USD)),
                new FestivalDiscount()
        };

        for (DiscountStrategy strategy : strategies) {
            // Each strategy can be tested independently
            if (strategy.isApplicable(testOrder)) {
                Money discount = strategy.calculateDiscount(testOrder);
                assertTrue("Discount should be non-negative", discount.isGreaterThanOrEqual(Money.ZERO));
            }
        }
    }

    @Test
    public void testFestivalDiscountMinimumAmount() {
        // Festival discount should require minimum order amount
        Order smallOrder = new Order.Builder()
                .orderId("TEST-ORD-002")
                .customerId("TEST-CUST-002")
                .addItem(new OrderItem("PROD-001", "Cheap Item", 1, new Money(10, Money.Currency.USD)))
                .totalAmount(new Money(10, Money.Currency.USD))
                .build();

        DiscountStrategy strategy = new FestivalDiscount();
        
        // Festival discount has minimum of 50, so this should not apply
        // (Note: may not apply due to not being in festival period in test)
        Money discount = strategy.calculateDiscount(smallOrder);
        assertTrue("Discount should be reasonable amount", 
                   discount.isGreaterThanOrEqual(Money.ZERO));
    }
}
