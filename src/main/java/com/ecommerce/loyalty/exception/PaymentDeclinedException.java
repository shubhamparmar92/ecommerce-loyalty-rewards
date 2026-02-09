package com.ecommerce.loyalty.exception;

public class PaymentDeclinedException extends RuntimeException {
    private final String reason;

    public PaymentDeclinedException(String reason) {
        super(String.format("Payment was declined: %s", reason));
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}