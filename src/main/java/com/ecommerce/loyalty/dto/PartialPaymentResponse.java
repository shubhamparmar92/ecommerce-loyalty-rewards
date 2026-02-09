package com.ecommerce.loyalty.dto;

import com.ecommerce.loyalty.model.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartialPaymentResponse {
    private UUID orderId;
    private UUID userId;
    private PaymentStatus paymentStatus;
    private BigDecimal amountCharged;
    private Order.PaymentMethod paymentMethod;
    private UUID transactionId;
    private LocalDateTime timestamp;
    private String receiptUrl;

    public enum PaymentStatus {
        SUCCESS, FAILED, PENDING
    }
}