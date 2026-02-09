package com.ecommerce.loyalty.dto;

import com.ecommerce.loyalty.model.Order;
import com.ecommerce.loyalty.model.Refund;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CancelOrderResponse {
    private UUID orderId;
    private Order.OrderStatus status;
    private Integer pointsToRefund;
    private Refund.RefundStatus refundStatus;
    private LocalDateTime estimatedRefundTime;
    private UUID refundTransactionId;
}