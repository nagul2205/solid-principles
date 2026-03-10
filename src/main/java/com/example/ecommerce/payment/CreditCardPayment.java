package com.example.ecommerce.payment;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Concrete implementation for Credit Card payment processing.
 * Demonstrates:
 * - Concrete implementation of PaymentProcessor interface (DIP)
 * - Liskov Substitution Principle: Can be used anywhere PaymentProcessor is expected
 * - SRP: Focuses only on credit card payment logic
 */
public class CreditCardPayment implements PaymentProcessor {
    private static final Logger logger = LoggerFactory.getLogger(CreditCardPayment.class);
    
    private static final Money MAX_TRANSACTION_LIMIT = new Money(100000, Money.Currency.USD);
    private static final Money MIN_TRANSACTION_LIMIT = new Money(1, Money.Currency.USD);

    @Override
    public PaymentResult processPayment(Order order, Money amount) {
        logger.info("Processing credit card payment for order: {} with amount: {}", 
                    order.getOrderId(), amount);
        
        try {
            // Simulate payment gateway validation
            if (!isValidCardTransaction(amount)) {
                return PaymentResult.failure(
                        "Credit card transaction limit exceeded",
                        getPaymentMethodName(),
                        null
                );
            }

            // Simulate payment processing
            String transactionId = "CC-TXN-" + UUID.randomUUID().toString();
            logger.info("Credit card payment successful. Transaction ID: {}", transactionId);
            
            return PaymentResult.success(
                    transactionId,
                    "Credit card payment processed successfully",
                    getPaymentMethodName()
            );
        } catch (Exception e) {
            logger.error("Credit card payment failed for order: {}", order.getOrderId(), e);
            return PaymentResult.failure(
                    "Credit card payment gateway error",
                    getPaymentMethodName(),
                    e
            );
        }
    }

    @Override
    public boolean canProcess(Order order, Money amount) {
        return isValidCardTransaction(amount) && amount.isGreaterThanOrEqual(MIN_TRANSACTION_LIMIT);
    }

    @Override
    public String getPaymentMethodName() {
        return "CREDIT_CARD";
    }

    private boolean isValidCardTransaction(Money amount) {
        return amount.isGreaterThanOrEqual(MIN_TRANSACTION_LIMIT) && 
               amount.isGreaterThanOrEqual(Money.ZERO) &&
               !amount.isGreaterThan(MAX_TRANSACTION_LIMIT);
    }
}
