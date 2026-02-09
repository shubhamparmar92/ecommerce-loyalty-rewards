package com.ecommerce.loyalty.dto;

import com.ecommerce.loyalty.model.PointTransaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryResponse {
    private UUID userId;
    private List<TransactionRecord> transactions;
    private Integer totalCount;
    private Integer limit;
    private Integer offset;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionRecord {
        private UUID transactionId;
        private PointTransaction.TransactionType type;
        private Integer points;
        private LocalDateTime timestamp;
        private String description;
        private UUID orderId;
        private LocalDateTime expirationDate;
    }
}