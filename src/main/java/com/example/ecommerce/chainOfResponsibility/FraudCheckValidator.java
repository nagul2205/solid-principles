package com.example.ecommerce.chainOfResponsibility;

import com.example.ecommerce.domain.Order;

/**
 * Concrete validator: Fraud Check Validator (first in chain)
 * Demonstrates chain of responsibility - processes then passes to next
 */
public class FraudCheckValidator extends AbstractOrderValidator {
    private static final int FRAUD_THRESHOLD = 80;

    @Override
    protected boolean performValidation(Order order) {
        logger.info("Checking fraud score for order: {}", order.getOrderId());
        
        int fraudScore = order.getFraudScore();
        if (fraudScore >= FRAUD_THRESHOLD) {
            logger.warn("Order {} marked as fraudulent with score: {}", order.getOrderId(), fraudScore);
            return false;
        }
        
        logger.info("Fraud check passed for order: {}", order.getOrderId());
        return true;
    }

    @Override
    public String getValidatorName() {
        return "FRAUD_CHECK_VALIDATOR";
    }
}
