package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PointBalanceResponse {
    private UUID userId;
    private Integer totalBalance;
    private Integer availableBalance;
    private List<PendingExpiration> pendingExpiration;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingExpiration {
        private Integer points;
        private LocalDateTime expirationDate;
    }
}