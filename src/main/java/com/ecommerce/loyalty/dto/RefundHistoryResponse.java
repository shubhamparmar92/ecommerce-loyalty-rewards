package com.ecommerce.loyalty.dto;

import com.ecommerce.loyalty.model.Refund;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefundHistoryResponse {
    private UUID userId;
    private List<RefundRecord> refunds;
    private Integer totalCount;
    private Integer limit;
    private Integer offset;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefundRecord {
        private UUID refundId;
        private UUID orderId;
        private Integer pointsRefunded;
        private Refund.RefundStatus status;
        private LocalDateTime requestedAt;
        private LocalDateTime completedAt;
    }
}