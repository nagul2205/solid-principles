package com.example.ecommerce;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderItem;
import com.example.ecommerce.domain.OrderStatus;
import com.example.ecommerce.factory.PaymentProcessorFactory;
import com.example.ecommerce.payment.*;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests demonstrating SOLID principles in testing:
 * - SRP: Each test focuses on one behavior
 * - DIP: Dependencies are injected, not hardcoded
 * - ISP: Use only necessary interfaces
 * 
 * Shows how proper architecture makes testing easier.
 */
public class PaymentProcessorTest {
    
    private Order testOrder;

    @Before
    public void setUp() {
        // Builder Pattern for test setup
        testOrder = new Order.Builder()
                .orderId("TEST-ORD-001")
                .customerId("TEST-CUST-001")
                .addItem(new OrderItem("PROD-001", "Test Product", 1, new Money(100, Money.Currency.USD)))
                .totalAmount(new Money(100, Money.Currency.USD))
                .build();
    }

    @Test
    public void testCreditCardPaymentSuccess() {
        // Factory Pattern in action
        PaymentProcessor processor = PaymentProcessorFactory.createPaymentProcessor(
                PaymentProcessorFactory.PaymentMethod.CREDIT_CARD
        );

        PaymentResult result = processor.processPayment(testOrder, testOrder.getTotalAmount());

        assertTrue("Credit card payment should succeed", result.isSuccess());
        assertNotNull("Transaction ID should be generated", result.getTransactionId());
        assertEquals("Payment method should be CREDIT_CARD", "CREDIT_CARD", result.getPaymentMethod());
    }

    @Test
    public void testUpiPaymentSuccess() {
        PaymentProcessor processor = PaymentProcessorFactory.createPaymentProcessor(
                PaymentProcessorFactory.PaymentMethod.UPI
        );

        PaymentResult result = processor.processPayment(
                testOrder, 
                testOrder.getTotalAmount()
        );

        assertTrue("UPI payment should succeed", result.isSuccess());
        assertEquals("Payment method should be UPI", "UPI", result.getPaymentMethod());
    }

    @Test
    public void testNetBankingPaymentSuccess() {
        PaymentProcessor processor = PaymentProcessorFactory.createPaymentProcessor(
                PaymentProcessorFactory.PaymentMethod.NET_BANKING
        );

        PaymentResult result = processor.processPayment(testOrder, testOrder.getTotalAmount());

        assertTrue("Net banking payment should succeed", result.isSuccess());
        assertEquals("Payment method should be NET_BANKING", "NET_BANKING", result.getPaymentMethod());
    }

    @Test
    public void testPaymentProcessorSubstitutability() {
        // Liskov Substitution Principle test
        // Different implementations should work interchangeably
        PaymentProcessor[] processors = {
                new CreditCardPayment(),
                new UpiPayment(),
                new NetBankingPayment()
        };

        for (PaymentProcessor processor : processors) {
            assertTrue("All processors should be able to process valid payment",
                    processor.canProcess(testOrder, testOrder.getTotalAmount()));
            
            PaymentResult result = processor.processPayment(testOrder, testOrder.getTotalAmount());
            assertTrue("Payment should succeed for: " + processor.getPaymentMethodName(),
                    result.isSuccess());
        }
    }

    @Test
    public void testPaymentWithInvalidAmount() {
        PaymentProcessor processor = new CreditCardPayment();
        
        Money negativeAmount = null;
        try {
            negativeAmount = new Money(-100, Money.Currency.USD);
            fail("Should not allow negative money");
        } catch (IllegalArgumentException e) {
            assertTrue("Negative amount should be rejected", true);
        }
    }

    @Test
    public void testPaymentProcessorFactory() {
        // Factory Pattern test
        PaymentProcessor creditCard = PaymentProcessorFactory.createPaymentProcessor(
                PaymentProcessorFactory.PaymentMethod.CREDIT_CARD
        );
        
        PaymentProcessor upi = PaymentProcessorFactory.createPaymentProcessor(
                PaymentProcessorFactory.PaymentMethod.UPI
        );

        assertNotEquals("Different factories should return different types",
                creditCard.getClass(), upi.getClass());
    }

    @Test
    public void testPaymentResultBuilding() {
        // Builder Pattern for complex PaymentResult
        PaymentResult successResult = PaymentResult.success(
                "TXN-123",
                "Payment successful",
                "CREDIT_CARD"
        );

        assertTrue("Result should be successful", successResult.isSuccess());
        assertEquals("Transaction ID should match", "TXN-123", successResult.getTransactionId());
    }
}
