package com.example.ecommerce.facade;

import com.example.ecommerce.chainOfResponsibility.OrderValidator;
import com.example.ecommerce.command.OrderCommand;
import com.example.ecommerce.decorator.FraudCheckDecorator;
import com.example.ecommerce.decorator.LoggingDecorator;
import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderStatus;
import com.example.ecommerce.factory.PaymentProcessorFactory;
import com.example.ecommerce.observer.OrderObservable;
import com.example.ecommerce.observer.OrderEvent;
import com.example.ecommerce.observer.OrderObserver;
import com.example.ecommerce.payment.PaymentProcessor;
import com.example.ecommerce.payment.PaymentResult;
import com.example.ecommerce.strategy.DiscountStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Facade Pattern Implementation.
 * Demonstrates:
 * - Facade Pattern: Provides unified interface to complex subsystems
 * - Hiding complexity: Clients don't need to understand individual components
 * - High-level workflow: Orchestrates multiple patterns (Strategy, Observer, Command, etc.)
 * - DIP: Depends on abstractions, not concrete implementations
 *
 * Goal:
 * - Abstract complex order processing into simple methods
 * - Coordinate between multiple subsystems (payment, validation, notification, etc.)
 */
public class OrderProcessingFacade implements OrderObservable {
    private static final Logger logger = LoggerFactory.getLogger(OrderProcessingFacade.class);
    
    // Dependencies for subsystems
    private final PaymentProcessorFactory paymentProcessorFactory;
    private final List<OrderObserver> observers = new ArrayList<>();
    private final OrderValidator orderValidator;
    private final List<DiscountStrategy> discountStrategies;

    public OrderProcessingFacade(OrderValidator orderValidator, List<DiscountStrategy> discountStrategies) {
        this.paymentProcessorFactory = new PaymentProcessorFactory();
        this.orderValidator = orderValidator;
        this.discountStrategies = discountStrategies;
    }

    /**
     * High-level method: Process complete order
     * Orchestrates: validation → discount → payment → notification
     */
    public boolean processOrder(Order order, PaymentProcessorFactory.PaymentMethod paymentMethod) {
        logger.info("Starting order processing for order: {}", order.getOrderId());
        
        try {
            // Step 1: Create and move to processing
            notifyObservers(new OrderEvent("ORDER_CREATED", order, "Order created in system"));
            order.markAsProcessing();
            
            // Step 2: Apply discounts
            applyBestDiscount(order);
            
            // Step 3: Validate order
            if (!orderValidator.validate(order)) {
                logger.error("Order validation failed for order: {}", order.getOrderId());
                order.markAsFailed();
                notifyObservers(new OrderEvent("VALIDATION_FAILED", order, "Order validation failed"));
                return false;
            }
            
            // Step 4: Process payment with decorators (fraud check + logging)
            PaymentProcessor baseProcessor = paymentProcessorFactory.createPaymentProcessor(paymentMethod);
            PaymentProcessor decoratedProcessor = new LoggingDecorator(
                    new FraudCheckDecorator(baseProcessor)
            );
            
            PaymentResult paymentResult = decoratedProcessor.processPayment(order, order.getTotalAmount());
            
            if (!paymentResult.isSuccess()) {
                logger.error("Payment failed for order: {}", order.getOrderId());
                order.markAsFailed();
                notifyObservers(new OrderEvent("PAYMENT_FAILED", order, 
                        "Payment failed: " + paymentResult.getMessage()));
                return false;
            }
            
            // Step 5: Mark order as paid
            order.markAsPaid();
            notifyObservers(new OrderEvent("PAYMENT_SUCCESSFUL", order, 
                    "Payment completed with ID: " + paymentResult.getTransactionId()));
            
            // Step 6: Complete order
            order.markAsCompleted();
            notifyObservers(new OrderEvent("ORDER_COMPLETED", order, "Order processing completed"));
            
            logger.info("Order {} processed successfully", order.getOrderId());
            return true;
            
        } catch (Exception e) {
            logger.error("Unexpected error during order processing", e);
            order.markAsFailed();
            notifyObservers(new OrderEvent("ORDER_ERROR", order, "Error: " + e.getMessage()));
            return false;
        }
    }

    private void applyBestDiscount(Order order) {
        // Apply first applicable discount strategy (could be enhanced to apply best discount)
        for (DiscountStrategy strategy : discountStrategies) {
            if (strategy.isApplicable(order)) {
                Money discount = strategy.calculateDiscount(order);
                order.applyDiscount(discount);
                logger.info("Applied discount {} of {} to order: {}",
                            strategy.getStrategyName(), discount, order.getOrderId());
                break;
            }
        }
    }

    /**
     * Execute a command with error handling
     */
    public boolean executeCommand(OrderCommand command) {
        logger.info("Executing command: {}", command.getDescription());
        return command.execute();
    }

    /**
     * Get order current status
     */
    public OrderStatus getOrderStatus(Order order) {
        return order.getStatus();
    }

    /**
     * Get order details as string
     */
    public String getOrderDetails(Order order) {
        return String.format("Order: %s, Status: %s, Amount: %s, Discount: %s",
                            order.getOrderId(),
                            order.getStatus(),
                            order.getTotalAmount(),
                            order.getDiscountAmount());
    }

    @Override
    public void registerObserver(OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            logger.info("Observer registered: {}", observer.getObserverId());
        }
    }

    @Override
    public void unregisterObserver(OrderObserver observer) {
        observers.remove(observer);
        logger.info("Observer unregistered: {}", observer.getObserverId());
    }

    @Override
    public void notifyObservers(OrderEvent event) {
        logger.debug("Notifying {} observers of event: {}", observers.size(), event.getEventType());
        for (OrderObserver observer : observers) {
            observer.update(event);
        }
    }
}
