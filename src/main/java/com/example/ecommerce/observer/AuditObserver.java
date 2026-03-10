package com.example.ecommerce.observer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Concrete Observer implementation for audit logging.
 * Demonstrates Observer Pattern - records all order events for compliance and debugging.
 * SRP: Focused only on audit logging responsibility.
 */
public class AuditObserver implements OrderObserver {
    private static final Logger logger = LoggerFactory.getLogger(AuditObserver.class);
    private static final String OBSERVER_ID = "AUDIT_SERVICE";

    @Override
    public void update(OrderEvent event) {
        logAuditEvent(event);
    }

    private void logAuditEvent(OrderEvent event) {
        logger.info("AUDIT LOG - Event: {}, Order: {}, Description: {}", 
                    event.getEventType(),
                    event.getOrder().getOrderId(),
                    event.getDescription());
        
        // In production: persist to audit database, compliance systems, etc.
        persistToAuditDatabase(event);
    }

    private void persistToAuditDatabase(OrderEvent event) {
        // In production: Insert into audit log table with full details
        logger.debug("Persisting audit record to database for event: {}", event.getEventType());
    }

    @Override
    public String getObserverId() {
        return OBSERVER_ID;
    }
}
