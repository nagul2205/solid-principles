package com.example.ecommerce.command;

import com.example.ecommerce.domain.Order;

/**
 * Command Pattern interface.
 * Demonstrates:
 * - Command Pattern: Behavioral design pattern for encapsulating requests
 * - Decoupling: Invoker doesn't need to know command details
 * - Extensibility: New commands can be added without modifying existing code
 * - Undo/Redo support: Commands can store state and implement undo
 *
 * Examples:
 * - CreateOrderCommand
 * - CancelOrderCommand
 * - RefundCommand
 * - ApplyDiscountCommand
 */
public interface OrderCommand {
    /**
     * Execute the command
     * @return true if execution was successful
     */
    boolean execute();

    /**
     * Undo the command (optional)
     * @return true if undo was successful
     */
    boolean undo();

    /**
     * Get command description
     */
    String getDescription();
}
