package com.example.ecommerce.factory;

import com.example.ecommerce.payment.*;

/**
 * Factory Pattern Implementation.
 * Demonstrates:
 * - Creational design pattern for object creation
 * - Dependency Inversion: Clients depend on factory interface, not concrete classes
 * - Open/Closed Principle: New payment methods can be added without modifying this class
 *   (though in practice we'd use a configuration or registry)
 * - SRP: Focused only on payment processor creation
 */
public class PaymentProcessorFactory {
    
    /**
     * PaymentMethod enum for supported payment types.
     */
    public enum PaymentMethod {
        CREDIT_CARD("CreditCard"),
        UPI("UPI"),
        NET_BANKING("NetBanking");

        private final String name;

        PaymentMethod(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * Create a PaymentProcessor based on the payment method.
     * This is the factory method that creates appropriate payment processor.
     * 
     * Benefits:
     * - Clients don't need to know about concrete payment classes
     * - Easy to add new payment methods (though would need registry in production)
     * - Centralized creation logic
     * 
     * @param method The payment method
     * @return PaymentProcessor implementation for the given method
     * @throws IllegalArgumentException if method is not supported
     */
    public static PaymentProcessor createPaymentProcessor(PaymentMethod method) {
        switch (method) {
            case CREDIT_CARD:
                return new CreditCardPayment();
            case UPI:
                return new UpiPayment();
            case NET_BANKING:
                return new NetBankingPayment();
            default:
                throw new IllegalArgumentException("Unsupported payment method: " + method);
        }
    }

    /**
     * Alternative factory method using String (useful for configuration-driven creation)
     */
    public static PaymentProcessor createPaymentProcessor(String methodName) {
        try {
            PaymentMethod method = PaymentMethod.valueOf(methodName.toUpperCase());
            return createPaymentProcessor(method);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown payment method: " + methodName, e);
        }
    }
}
