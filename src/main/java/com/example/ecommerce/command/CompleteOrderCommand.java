package com.example.ecommerce.command;

import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete command for completing an order after successful payment.
 */
public class CompleteOrderCommand implements OrderCommand {
    private static final Logger logger = LoggerFactory.getLogger(CompleteOrderCommand.class);
    
    private final Order order;

    public CompleteOrderCommand(Order order) {
        this.order = order;
    }

    @Override
    public boolean execute() {
        logger.info("Executing CompleteOrderCommand for order: {}", order.getOrderId());
        
        if (order.getStatus() != OrderStatus.PAID) {
            logger.error("Cannot complete order {} in status: {}", order.getOrderId(), order.getStatus());
            return false;
        }
        
        if (!order.isPaymentProcessed()) {
            logger.error("Payment not processed for order: {}", order.getOrderId());
            return false;
        }
        
        try {
            order.markAsCompleted();
            logger.info("Order {} moved to COMPLETED status", order.getOrderId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to complete order: {}", order.getOrderId(), e);
            return false;
        }
    }

    @Override
    public boolean undo() {
        logger.info("Undoing CompleteOrderCommand for order: {}", order.getOrderId());
        // Complex to undo - would require reverting to PAID state
        return false;
    }

    @Override
    public String getDescription() {
        return String.format("Complete Order Command - Order ID: %s", order.getOrderId());
    }
}
