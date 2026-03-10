package com.example.ecommerce.command;

import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete command for validating and processing an order.
 * Demonstrates Command Pattern encapsulation.
 */
public class ProcessOrderCommand implements OrderCommand {
    private static final Logger logger = LoggerFactory.getLogger(ProcessOrderCommand.class);
    
    private final Order order;
    private OrderStatus previousStatus;

    public ProcessOrderCommand(Order order) {
        this.order = order;
        this.previousStatus = order.getStatus();
    }

    @Override
    public boolean execute() {
        logger.info("Executing ProcessOrderCommand for order: {}", order.getOrderId());
        
        if (order.getStatus() != OrderStatus.CREATED) {
            logger.error("Cannot process order {} in status: {}", order.getOrderId(), order.getStatus());
            return false;
        }
        
        try {
            order.markAsProcessing();
            logger.info("Order {} moved to PROCESSING status", order.getOrderId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to process order: {}", order.getOrderId(), e);
            return false;
        }
    }

    @Override
    public boolean undo() {
        logger.info("Undoing ProcessOrderCommand for order: {}", order.getOrderId());
        // Restore previous status is not straightforward for enum, simplification for demo
        return true;
    }

    @Override
    public String getDescription() {
        return String.format("Process Order Command - Order ID: %s", order.getOrderId());
    }
}
