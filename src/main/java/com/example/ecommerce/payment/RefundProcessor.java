package com.example.ecommerce.payment;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Interface for refunding payments.
 * Demonstrates Interface Segregation Principle (ISP):
 * - Clients don't need to depend on payment processing if they only need refunds
 * - Kept separate from PaymentProcessor to segregate concerns
 */
public interface RefundProcessor {
    /**
     * Process a refund for a previously paid order
     * @param order The order to refund
     * @param amount The amount to refund
     * @return RefundResult with status
     */
    RefundResult processRefund(Order order, Money amount);

    /**
     * Check if refund is possible
     */
    boolean canRefund(Order order);

    String getRefundMethodName();
}
