package com.example.ecommerce;

import com.example.ecommerce.chainOfResponsibility.*;
import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderItem;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for Chain of Responsibility pattern validators.
 * Demonstrates how proper design enables flexible testing.
 */
public class ChainOfResponsibilityTest {
    
    private Order testOrder;
    private FraudCheckValidator fraudValidator;

    @Before
    public void setUp() {
        testOrder = new Order.Builder()
                .orderId("TEST-ORD-001")
                .customerId("TEST-CUST-001")
                .addItem(new OrderItem("PROD-001", "Test Product", 1, new Money(100, Money.Currency.USD)))
                .totalAmount(new Money(100, Money.Currency.USD))
                .build();

        fraudValidator = new FraudCheckValidator();
    }

    @Test
    public void testFraudCheckValidatorPassesLowScore() {
        // Order with low fraud score should pass
        testOrder.setFraudScore(20);
        
        assertTrue("Low fraud score should pass validation", fraudValidator.validate(testOrder));
    }

    @Test
    public void testFraudCheckValidatorFailsHighScore() {
        // Order with high fraud score should fail
        testOrder.setFraudScore(90);
        
        assertFalse("High fraud score should fail validation", fraudValidator.validate(testOrder));
    }

    @Test
    public void testChainOfResponsibilityMultipleValidators() {
        // Setup chain
        FraudCheckValidator fraud = new FraudCheckValidator();
        BalanceCheckValidator balance = new BalanceCheckValidator(
                customerId -> new Money(1000, Money.Currency.USD)
        );
        TransactionLimitValidator limit = new TransactionLimitValidator();
        
        fraud.setNextValidator(balance);
        balance.setNextValidator(limit);

        testOrder.setFraudScore(20); // Set low fraud score
        
        // All validators should pass
        boolean result = fraud.validate(testOrder);
        assertTrue("Chain should pass all validations", result);
    }

    @Test
    public void testValidationStopsAtFirstFailure() {
        // Setup chain
        FraudCheckValidator fraud = new FraudCheckValidator();
        BalanceCheckValidator balance = new BalanceCheckValidator(
                customerId -> new Money(1000, Money.Currency.USD)
        );
        
        fraud.setNextValidator(balance);

        testOrder.setFraudScore(90); // High fraud score - should fail at first validator
        
        assertFalse("Should stop at fraud validator", fraud.validate(testOrder));
    }

    @Test
    public void testBalanceValidatorWithInsufficientBalance() {
        BalanceCheckValidator validator = new BalanceCheckValidator(
                customerId -> new Money(50, Money.Currency.USD) // Only 50 available
        );

        testOrder.setFraudScore(20); // Valid fraud score
        assertFalse("Should fail with insufficient balance", validator.validate(testOrder));
    }
}
