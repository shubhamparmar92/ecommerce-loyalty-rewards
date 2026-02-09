package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionResponse {
    private UUID orderId;
    private UUID userId;
    private Integer pointsRedeemed;
    private BigDecimal discountApplied;
    private BigDecimal originalTotal;
    private BigDecimal remainingBalance;
    private Boolean requiresAdditionalPayment;
    private UUID transactionId;
    private LocalDateTime timestamp;
}