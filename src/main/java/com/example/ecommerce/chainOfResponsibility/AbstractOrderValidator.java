package com.example.ecommerce.chainOfResponsibility;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Abstract base class for validators in the chain.
 * Implements common chain of responsibility logic.
 */
public abstract class AbstractOrderValidator implements OrderValidator {
    protected static final Logger logger = LoggerFactory.getLogger(AbstractOrderValidator.class);
    
    protected OrderValidator nextValidator;

    @Override
    public boolean validate(com.example.ecommerce.domain.Order order) {
        logger.info("Validating order {} with {}", order.getOrderId(), getValidatorName());
        
        // Perform this validator's validation
        if (!performValidation(order)) {
            logger.warn("Validation failed at {}", getValidatorName());
            return false;
        }
        
        // Pass to next validator in chain
        if (nextValidator != null) {
            return nextValidator.validate(order);
        }
        
        // All validators passed
        logger.info("All validations passed for order: {}", order.getOrderId());
        return true;
    }

    @Override
    public void setNextValidator(OrderValidator nextValidator) {
        this.nextValidator = nextValidator;
    }

    /**
     * Abstract method for concrete validators to implement their validation logic
     */
    protected abstract boolean performValidation(com.example.ecommerce.domain.Order order);
}
