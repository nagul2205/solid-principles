package com.example.ecommerce;

import com.example.ecommerce.chainOfResponsibility.*;
import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderItem;
import com.example.ecommerce.factory.PaymentProcessorFactory;
import com.example.ecommerce.facade.OrderProcessingFacade;
import com.example.ecommerce.observer.AuditObserver;
import com.example.ecommerce.observer.NotificationObserver;
import com.example.ecommerce.strategy.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

/**
 * Main application demonstrating SOLID principles and design patterns in action.
 * 
 * This class demonstrates a complete order processing workflow:
 * 1. Create an order with items (Builder Pattern)
 * 2. Apply discounts using appropriate strategy (Strategy Pattern)
 * 3. Validate order through chain of validators (Chain of Responsibility Pattern)
 * 4. Process payment with decorators (Decorator Pattern)
 * 5. Notify observers of events (Observer Pattern)
 * 6. Log audit information (Observer Pattern)
 * 
 * Architecture demonstrates:
 * - Single Responsibility Principle: Each class has one reason to change
 * - Open/Closed Principle: New behavior can be added without modifying existing code
 * - Liskov Substitution Principle: Implementations can be substituted for their interfaces
 * - Interface Segregation Principle: Segregated interfaces (PaymentProcessor, RefundProcessor, etc.)
 * - Dependency Inversion Principle: Depends on abstractions, not concrete classes
 */
public class ECommerceOrderProcessingApplication {
    private static final Logger logger = LoggerFactory.getLogger(ECommerceOrderProcessingApplication.class);

    public static void main(String[] args) {
        logger.info("========================================");
        logger.info("E-Commerce Order Processing System");
        logger.info("Demonstrating SOLID Principles & Design Patterns");
        logger.info("========================================\n");

        // ============= SETUP: Create dependencies =============
        
        // Setup validators for Chain of Responsibility Pattern
        OrderValidator fraudValidator = new FraudCheckValidator();
        OrderValidator balanceValidator = new BalanceCheckValidator(
                customerId -> new Money(50000, Money.Currency.USD) // Mock: all customers have 50k balance
        );
        OrderValidator limitValidator = new TransactionLimitValidator();
        
        // Chain them together
        fraudValidator.setNextValidator(balanceValidator);
        balanceValidator.setNextValidator(limitValidator);
        
        // Setup discount strategies
        List<DiscountStrategy> discountStrategies = Arrays.asList(
                new FestivalDiscount(),
                new LoyaltyDiscount(customerId -> true), // Mock: all customers are loyal
                new CouponDiscount("WELCOME10", 0.10, new Money(20, Money.Currency.USD))
        );
        
        // Create facade to manage complexity
        OrderProcessingFacade facade = new OrderProcessingFacade(fraudValidator, discountStrategies);
        
        // Register observers for notifications and audit (Observer Pattern)
        facade.registerObserver(new NotificationObserver());
        facade.registerObserver(new AuditObserver());
        
        // ============= DEMO 1: Successful Order Processing =============
        demonstrateSuccessfulOrderProcessing(facade);
        
        // ============= DEMO 2: Order with Invalid Balance =============
        logger.info("\n\n========================================");
        logger.info("DEMO 2: Order Processing with Validation Failure");
        logger.info("========================================\n");
        demonstrateOrderWithValidationFailure(facade);
    }

    /**
     * Demonstrates a successful end-to-end order processing workflow.
     */
    private static void demonstrateSuccessfulOrderProcessing(OrderProcessingFacade facade) {
        logger.info("DEMO 1: Successful Order Processing");
        logger.info("===================================\n");
        
        // Builder Pattern: Construct complex Order object
        Order order = new Order.Builder()
                .orderId("ORD-001")
                .customerId("CUST-100")
                .addItem(new OrderItem("PROD-001", "Laptop", 1, new Money(1000, Money.Currency.USD)))
                .addItem(new OrderItem("PROD-002", "Mouse", 2, new Money(25, Money.Currency.USD)))
                .totalAmount(new Money(1050, Money.Currency.USD))
                .build();

        logger.info("Order created: {}\n", facade.getOrderDetails(order));

        // Factory Pattern: Get appropriate payment processor
        PaymentProcessorFactory.PaymentMethod paymentMethod = PaymentProcessorFactory.PaymentMethod.CREDIT_CARD;

        // Process order through facade (orchestrates all patterns)
        boolean success = facade.processOrder(order, paymentMethod);

        if (success) {
            logger.info("\n✓ Order processing completed successfully!");
            logger.info("Final order state: {}\n", facade.getOrderDetails(order));
        } else {
            logger.error("\n✗ Order processing failed!");
        }
    }

    /**
     * Demonstrates order processing with validation failure.
     */
    private static void demonstrateOrderWithValidationFailure(OrderProcessingFacade facade) {
        // Builder Pattern
        Order order = new Order.Builder()
                .orderId("ORD-002")
                .customerId("CUST-200")
                .addItem(new OrderItem("PROD-003", "Gaming PC", 1, new Money(3000, Money.Currency.USD)))
                .totalAmount(new Money(3000, Money.Currency.USD))
                .build();

        logger.info("Order created: {}\n", facade.getOrderDetails(order));

        // Set high fraud score to trigger validation failure
        order.setFraudScore(85); // Above threshold of 80

        // Try to process order
        PaymentProcessorFactory.PaymentMethod paymentMethod = PaymentProcessorFactory.PaymentMethod.UPI;
        boolean success = facade.processOrder(order, paymentMethod);

        if (!success) {
            logger.info("\n✓ Order correctly rejected due to fraud detection!");
            logger.info("Final order state: {}\n", facade.getOrderDetails(order));
        }
    }
}
