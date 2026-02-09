package com.ecommerce.loyalty.exception;

public class InsufficientPointsException extends RuntimeException {
    private final Integer requested;
    private final Integer available;

    public InsufficientPointsException(Integer requested, Integer available) {
        super(String.format("Insufficient points. Requested: %d, Available: %d", requested, available));
        this.requested = requested;
        this.available = available;
    }

    public Integer getRequested() {
        return requested;
    }

    public Integer getAvailable() {
        return available;
    }
}