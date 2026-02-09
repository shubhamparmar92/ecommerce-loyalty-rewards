package com.ecommerce.loyalty.exception;

public class ExceedsMaximumRedemptionException extends RuntimeException {
    private final Integer requested;
    private final Integer maximum;

    public ExceedsMaximumRedemptionException(Integer requested, Integer maximum) {
        super(String.format("Cannot redeem more than %d points per transaction. Requested: %d", maximum, requested));
        this.requested = requested;
        this.maximum = maximum;
    }

    public Integer getRequested() {
        return requested;
    }

    public Integer getMaximum() {
        return maximum;
    }
}