package com.example.ecommerce.payment;

import java.time.LocalDateTime;

/**
 * Value object representing refund result.
 */
public class RefundResult {
    private final boolean success;
    private final String refundId;
    private final String message;
    private final LocalDateTime timestamp;

    private RefundResult(boolean success, String refundId, String message) {
        this.success = success;
        this.refundId = refundId;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public static RefundResult success(String refundId, String message) {
        return new RefundResult(true, refundId, message);
    }

    public static RefundResult failure(String message) {
        return new RefundResult(false, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getRefundId() {
        return refundId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "RefundResult{" +
                "success=" + success +
                ", refundId='" + refundId + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
