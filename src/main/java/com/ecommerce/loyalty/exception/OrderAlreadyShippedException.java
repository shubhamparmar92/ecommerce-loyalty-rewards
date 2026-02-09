package com.ecommerce.loyalty.exception;

import java.util.UUID;

public class OrderAlreadyShippedException extends RuntimeException {
    private final UUID orderId;

    public OrderAlreadyShippedException(UUID orderId) {
        super(String.format("Cannot cancel order %s that has already been shipped", orderId));
        this.orderId = orderId;
    }

    public UUID getOrderId() {
        return orderId;
    }
}