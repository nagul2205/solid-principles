package com.example.ecommerce.payment;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Interface for processing payments.
 * Demonstrates:
 * - Dependency Inversion Principle (DIP): Depend on abstractions, not concretions
 * - Interface Segregation Principle (ISP): Segregated payment processing capability
 * - Open/Closed Principle (OCP): New payment methods can be added without modifying existing code
 */
public interface PaymentProcessor {
    /**
     * Process payment for an order.
     * @param order The order to process payment for
     * @param amount The amount to process
     * @return PaymentResult with status and details
     */
    PaymentResult processPayment(Order order, Money amount);

    /**
     * Verify if payment can be processed (e.g., check account balance, limits)
     * @param order The order to verify
     * @param amount The amount to verify
     * @return true if payment can be processed
     */
    boolean canProcess(Order order, Money amount);

    /**
     * Get a human-readable name for this payment method
     */
    String getPaymentMethodName();
}
