package com.example.ecommerce.chainOfResponsibility;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Concrete validator: Transaction Limit Validator (third in chain)
 */
public class TransactionLimitValidator extends AbstractOrderValidator {
    
    private static final Money DAILY_TRANSACTION_LIMIT = new Money(50000, Money.Currency.USD);

    @Override
    protected boolean performValidation(Order order) {
        logger.info("Checking transaction limit for customer: {}", order.getCustomerId());
        
        // In production: Would check customer's daily transaction total
        Money dailyTotal = calculateDailyTransactionTotal(order.getCustomerId());
        Money proposedTotal = dailyTotal.add(order.getTotalAmount());
        
        if (proposedTotal.isGreaterThan(DAILY_TRANSACTION_LIMIT)) {
            logger.warn("Daily transaction limit exceeded for customer: {}. Limit: {}, Proposed: {}",
                        order.getCustomerId(), DAILY_TRANSACTION_LIMIT, proposedTotal);
            return false;
        }
        
        logger.info("Transaction limit check passed for order: {}", order.getOrderId());
        return true;
    }

    @Override
    public String getValidatorName() {
        return "TRANSACTION_LIMIT_VALIDATOR";
    }

    private Money calculateDailyTransactionTotal(String customerId) {
        // In production: Would query actual daily transaction total from database
        // For now, return a simple simulated value
        return new Money(10000, Money.Currency.USD);
    }
}
