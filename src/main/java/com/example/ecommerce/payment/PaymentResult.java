package com.example.ecommerce.payment;

import java.time.LocalDateTime;

/**
 * Value object representing the result of a payment transaction.
 * Immutable and follows Value Object pattern.
 */
public class PaymentResult {
    private final boolean success;
    private final String transactionId;
    private final String message;
    private final LocalDateTime timestamp;
    private final String paymentMethod;
    private final Exception error;

    private PaymentResult(Builder builder) {
        this.success = builder.success;
        this.transactionId = builder.transactionId;
        this.message = builder.message;
        this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now();
        this.paymentMethod = builder.paymentMethod;
        this.error = builder.error;
    }

    public static PaymentResult success(String transactionId, String message, String paymentMethod) {
        return new Builder()
                .success(true)
                .transactionId(transactionId)
                .message(message)
                .paymentMethod(paymentMethod)
                .build();
    }

    public static PaymentResult failure(String message, String paymentMethod, Exception error) {
        return new Builder()
                .success(false)
                .message(message)
                .paymentMethod(paymentMethod)
                .error(error)
                .build();
    }

    public boolean isSuccess() {
        return success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public Exception getError() {
        return error;
    }

    /**
     * Builder Pattern for creating complex PaymentResult objects.
     */
    public static class Builder {
        private boolean success;
        private String transactionId;
        private String message;
        private LocalDateTime timestamp;
        private String paymentMethod;
        private Exception error;

        public Builder success(boolean success) {
            this.success = success;
            return this;
        }

        public Builder transactionId(String transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder paymentMethod(String paymentMethod) {
            this.paymentMethod = paymentMethod;
            return this;
        }

        public Builder error(Exception error) {
            this.error = error;
            return this;
        }

        public PaymentResult build() {
            return new PaymentResult(this);
        }
    }

    @Override
    public String toString() {
        return "PaymentResult{" +
                "success=" + success +
                ", transactionId='" + transactionId + '\'' +
                ", message='" + message + '\'' +
                ", paymentMethod='" + paymentMethod + '\'' +
                '}';
    }
}
