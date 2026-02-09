package com.ecommerce.loyalty.exception;

import java.math.BigDecimal;

public class CartBelowMinimumException extends RuntimeException {
    private final BigDecimal currentSubtotal;
    private final BigDecimal minimumRequired;

    public CartBelowMinimumException(BigDecimal currentSubtotal, BigDecimal minimumRequired) {
        super(String.format("Cart subtotal must be at least $%.2f to redeem points. Current: $%.2f", 
                minimumRequired, currentSubtotal));
        this.currentSubtotal = currentSubtotal;
        this.minimumRequired = minimumRequired;
    }

    public BigDecimal getCurrentSubtotal() {
        return currentSubtotal;
    }

    public BigDecimal getMinimumRequired() {
        return minimumRequired;
    }
}