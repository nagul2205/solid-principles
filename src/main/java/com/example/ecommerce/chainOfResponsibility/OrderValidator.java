package com.example.ecommerce.chainOfResponsibility;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Chain of Responsibility Pattern interface.
 * Demonstrates:
 * - Chain of Responsibility Pattern: Behavioral pattern for processing pipeline
 * - Loose coupling: Each handler independent, can be composed in any order
 * - SRP: Each handler focused on one validation concern
 * 
 * Example chain:
 * FraudCheckValidator -> BalanceCheckValidator -> LimitCheckValidator
 */
public interface OrderValidator {
    /**
     * Validate order and pass to next validator in chain
     * @param order The order to validate
     * @return true if validation passes, false if it fails
     */
    boolean validate(Order order);

    /**
     * Pass control to next validator in chain
     */
    void setNextValidator(OrderValidator nextValidator);

    /**
     * Get validator name for logging
     */
    String getValidatorName();
}
