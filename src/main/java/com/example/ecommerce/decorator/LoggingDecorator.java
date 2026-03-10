package com.example.ecommerce.decorator;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.payment.PaymentProcessor;
import com.example.ecommerce.payment.PaymentResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Decorator Pattern implementation: Logging Decorator.
 * Demonstrates:
 * - Decorator Pattern: Adds logging behavior without modifying PaymentProcessor
 * - Cross-cutting concerns: Logging applied to any payment processor
 * - SRP: Focused only on logging
 * 
 * Can be stacked with other decorators:
 * new LoggingDecorator(new FraudCheckDecorator(new CreditCardPayment()))
 */
public class LoggingDecorator implements PaymentProcessor {
    private static final Logger logger = LoggerFactory.getLogger(LoggingDecorator.class);
    
    private final PaymentProcessor wrappedProcessor;

    public LoggingDecorator(PaymentProcessor wrappedProcessor) {
        this.wrappedProcessor = wrappedProcessor;
    }

    @Override
    public PaymentResult processPayment(Order order, Money amount) {
        long startTime = System.currentTimeMillis();
        
        logger.info("=== PAYMENT PROCESS START ===");
        logger.info("Order ID: {}", order.getOrderId());
        logger.info("Customer ID: {}", order.getCustomerId());
        logger.info("Amount: {}", amount);
        logger.info("Payment Method: {}", wrappedProcessor.getPaymentMethodName());
        
        try {
            // Delegate to wrapped processor
            PaymentResult result = wrappedProcessor.processPayment(order, amount);
            
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Payment processing completed in {} ms", duration);
            logger.info("Payment Result: {}", result);
            logger.info("=== PAYMENT PROCESS END ===");
            
            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            logger.error("Payment processing failed after {} ms", duration, e);
            logger.error("=== PAYMENT PROCESS END (WITH ERROR) ===");
            throw e;
        }
    }

    @Override
    public boolean canProcess(Order order, Money amount) {
        logger.debug("Checking if order {} can be processed", order.getOrderId());
        boolean canProcess = wrappedProcessor.canProcess(order, amount);
        logger.debug("Can process result: {}", canProcess);
        return canProcess;
    }

    @Override
    public String getPaymentMethodName() {
        return "LOGGED_" + wrappedProcessor.getPaymentMethodName();
    }
}
