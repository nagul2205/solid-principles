package com.example.ecommerce.payment;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

/**
 * Concrete implementation for Net Banking payment processing.
 * Demonstrates Liskov Substitution Principle - can be substituted for PaymentProcessor.
 */
public class NetBankingPayment implements PaymentProcessor {
    private static final Logger logger = LoggerFactory.getLogger(NetBankingPayment.class);
    
    private static final Money MAX_TRANSACTION_LIMIT = new Money(500000, Money.Currency.USD);
    private static final Money MIN_TRANSACTION_LIMIT = new Money(5, Money.Currency.USD);

    @Override
    public PaymentResult processPayment(Order order, Money amount) {
        logger.info("Processing Net Banking payment for order: {} with amount: {}", 
                    order.getOrderId(), amount);
        
        try {
            if (!isValidBankingTransaction(amount)) {
                return PaymentResult.failure(
                        "Net Banking transaction limit exceeded or invalid amount",
                        getPaymentMethodName(),
                        null
                );
            }

            // Simulate bank gateway integration
            String transactionId = "NB-TXN-" + UUID.randomUUID().toString();
            logger.info("Net Banking payment successful. Transaction ID: {}", transactionId);
            
            return PaymentResult.success(
                    transactionId,
                    "Net Banking payment processed successfully",
                    getPaymentMethodName()
            );
        } catch (Exception e) {
            logger.error("Net Banking payment failed for order: {}", order.getOrderId(), e);
            return PaymentResult.failure(
                    "Net Banking payment gateway error",
                    getPaymentMethodName(),
                    e
            );
        }
    }

    @Override
    public boolean canProcess(Order order, Money amount) {
        return isValidBankingTransaction(amount) && amount.isGreaterThanOrEqual(MIN_TRANSACTION_LIMIT);
    }

    @Override
    public String getPaymentMethodName() {
        return "NET_BANKING";
    }

    private boolean isValidBankingTransaction(Money amount) {
        return amount.isGreaterThanOrEqual(MIN_TRANSACTION_LIMIT) && 
               amount.isGreaterThanOrEqual(Money.ZERO) &&
               !amount.isGreaterThan(MAX_TRANSACTION_LIMIT);
    }
}
