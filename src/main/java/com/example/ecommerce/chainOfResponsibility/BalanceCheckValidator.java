package com.example.ecommerce.chainOfResponsibility;

import com.example.ecommerce.domain.Money;
import com.example.ecommerce.domain.Order;

/**
 * Concrete validator: Balance Check Validator (second in chain)
 */
public class BalanceCheckValidator extends AbstractOrderValidator {

    // In production: Would query account service
    private final AccountBalanceService balanceService;

    public BalanceCheckValidator(AccountBalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @Override
    protected boolean performValidation(Order order) {
        logger.info("Checking account balance for customer: {}", order.getCustomerId());
        
        Money accountBalance = balanceService.getAccountBalance(order.getCustomerId());
        
        if (!accountBalance.isGreaterThanOrEqual(order.getTotalAmount())) {
            logger.warn("Insufficient balance for order: {}. Required: {}, Available: {}",
                        order.getOrderId(), order.getTotalAmount(), accountBalance);
            return false;
        }
        
        logger.info("Balance check passed for order: {}", order.getOrderId());
        return true;
    }

    @Override
    public String getValidatorName() {
        return "BALANCE_CHECK_VALIDATOR";
    }

    /**
     * Service interface for checking account balance.
     * Demonstrates dependency injection.
     */
    public interface AccountBalanceService {
        Money getAccountBalance(String customerId);
    }
}
