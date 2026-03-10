package com.example.ecommerce.payment;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Concrete implementation for UPI payment processing.
 * Demonstrates Liskov Substitution Principle - can be substituted for PaymentProcessor.
 */
public class UpiPayment implements PaymentProcessor {
    private static final Logger logger = LoggerFactory.getLogger(UpiPayment.class);
    
    private static final Money MAX_TRANSACTION_LIMIT = new Money(100000, Money.Currency.USD);
    private static final Money MIN_TRANSACTION_LIMIT = new Money(1, Money.Currency.USD);

    @Override
    public PaymentResult processPayment(Order order, Money amount) {
        logger.info("Processing UPI payment for order: {} with amount: {}", 
                    order.getOrderId(), amount);
        
        try {
            if (!isValidUpiTransaction(amount)) {
                return PaymentResult.failure(
                        "UPI transaction limit exceeded or invalid amount",
                        getPaymentMethodName(),
                        null
                );
            }

            // Simulate UPI payment gateway
            String transactionId = "UPI-TXN-" + UUID.randomUUID().toString();
            logger.info("UPI payment successful. Transaction ID: {}", transactionId);
            
            return PaymentResult.success(
                    transactionId,
                    "UPI payment processed successfully",
                    getPaymentMethodName()
            );
        } catch (Exception e) {
            logger.error("UPI payment failed for order: {}", order.getOrderId(), e);
            return PaymentResult.failure(
                    "UPI payment gateway error",
                    getPaymentMethodName(),
                    e
            );
        }
    }

    @Override
    public boolean canProcess(Order order, Money amount) {
        return isValidUpiTransaction(amount) && amount.isGreaterThanOrEqual(MIN_TRANSACTION_LIMIT);
    }

    @Override
    public String getPaymentMethodName() {
        return "UPI";
    }

    private boolean isValidUpiTransaction(Money amount) {
        return amount.isGreaterThanOrEqual(MIN_TRANSACTION_LIMIT) && 
               amount.isGreaterThanOrEqual(Money.ZERO) &&
               !amount.isGreaterThan(MAX_TRANSACTION_LIMIT);
    }
}
