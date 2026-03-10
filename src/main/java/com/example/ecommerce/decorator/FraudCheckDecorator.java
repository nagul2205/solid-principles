package com.example.ecommerce.decorator;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.payment.PaymentProcessor;
import com.example.ecommerce.payment.PaymentResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Decorator Pattern implementation: Fraud Check Decorator.
 * Demonstrates:
 * - Decorator Pattern: Adds fraud checking behavior without modifying PaymentProcessor
 * - Composition over inheritance: Wraps PaymentProcessor
 * - SRP: Focused only on fraud detection
 * - OCP: Can be combined with other decorators
 * 
 * Chain multiple decorators: 
 * PaymentProcessor -> FraudCheckDecorator -> LoggingDecorator -> BasePayment
 */
public class FraudCheckDecorator implements PaymentProcessor {
    private static final Logger logger = LoggerFactory.getLogger(FraudCheckDecorator.class);
    
    private final PaymentProcessor wrappedProcessor;
    private static final int FRAUD_SCORE_THRESHOLD = 70;

    public FraudCheckDecorator(PaymentProcessor wrappedProcessor) {
        this.wrappedProcessor = wrappedProcessor;
    }

    @Override
    public PaymentResult processPayment(Order order, Money amount) {
        logger.info("Performing fraud check for order: {}", order.getOrderId());
        
        // Perform fraud detection
        int fraudScore = calculateFraudScore(order);
        order.setFraudScore(fraudScore);
        
        if (fraudScore >= FRAUD_SCORE_THRESHOLD) {
            logger.warn("High fraud risk detected for order: {} with score: {}", 
                        order.getOrderId(), fraudScore);
            return PaymentResult.failure(
                    "Payment rejected due to high fraud risk",
                    wrappedProcessor.getPaymentMethodName(),
                    null
            );
        }
        
        logger.info("Fraud check passed for order: {} with score: {}", order.getOrderId(), fraudScore);
        
        // Delegate to wrapped processor if fraud check passes
        return wrappedProcessor.processPayment(order, amount);
    }

    @Override
    public boolean canProcess(Order order, Money amount) {
        // Check fraud score first
        if (calculateFraudScore(order) >= FRAUD_SCORE_THRESHOLD) {
            return false;
        }
        // Then delegate to wrapped processor
        return wrappedProcessor.canProcess(order, amount);
    }

    @Override
    public String getPaymentMethodName() {
        return "FRAUD_CHECK_" + wrappedProcessor.getPaymentMethodName();
    }

    private int calculateFraudScore(Order order) {
        // Simplified fraud detection logic
        int score = 0;
        
        // Factor 1: Order amount too high
        if (order.getTotalAmount().getAmount() > 10000) {
            score += 30;
        }
        
        // Factor 2: Multiple orders in short time (would need order history)
        score += 10;
        
        // Factor 3: Unusual customer behavior (would need customer history analysis)
        score += 15;
        
        return score;
    }
}
