package com.example.ecommerce.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete Observer implementation for sending notifications.
 * Demonstrates Observer Pattern - receives updates when order events occur.
 * SRP: Focused only on notification responsibility.
 */
public class NotificationObserver implements OrderObserver {
    private static final Logger logger = LoggerFactory.getLogger(NotificationObserver.class);
    private static final String OBSERVER_ID = "NOTIFICATION_SERVICE";

    @Override
    public void update(OrderEvent event) {
        logger.info("OrderEvent received: {}", event);
        
        switch (event.getEventType().toUpperCase()) {
            case "ORDER_CREATED":
                sendOrderConfirmation(event);
                break;
            case "PAYMENT_SUCCESSFUL":
                sendPaymentConfirmation(event);
                break;
            case "ORDER_COMPLETED":
                sendDeliveryNotification(event);
                break;
            case "PAYMENT_FAILED":
                sendPaymentFailureAlert(event);
                break;
            default:
                logger.warn("Unknown event type: {}", event.getEventType());
        }
    }

    private void sendOrderConfirmation(OrderEvent event) {
        logger.info("Sending order confirmation email for order: {}", event.getOrder().getOrderId());
        // In production: send email via SMTP, SMS, push notification, etc.
    }

    private void sendPaymentConfirmation(OrderEvent event) {
        logger.info("Sending payment confirmation for order: {}", event.getOrder().getOrderId());
    }

    private void sendDeliveryNotification(OrderEvent event) {
        logger.info("Sending delivery notification for order: {}", event.getOrder().getOrderId());
    }

    private void sendPaymentFailureAlert(OrderEvent event) {
        logger.warn("Sending payment failure alert for order: {}", event.getOrder().getOrderId());
    }

    @Override
    public String getObserverId() {
        return OBSERVER_ID;
    }
}
