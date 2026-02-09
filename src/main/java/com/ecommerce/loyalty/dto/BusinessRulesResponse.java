package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusinessRulesResponse {
    private ConversionRateInfo conversionRate;
    private Integer minimumBalance;
    private MaximumRedemptionInfo maximumRedemption;
    private CartMinimumInfo cartMinimum;
    private PointExpirationInfo pointExpiration;
    private ExclusionsInfo exclusions;
    private RefundPolicyInfo refundPolicy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConversionRateInfo {
        private Integer pointsPerDollar;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MaximumRedemptionInfo {
        private Integer points;
        private BigDecimal currencyValue;
        private String currency;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartMinimumInfo {
        private BigDecimal amount;
        private String currency;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PointExpirationInfo {
        private Integer expirationPeriod;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExclusionsInfo {
        private Boolean cannotPayForShipping;
        private Boolean cannotPayForTaxes;
        private Boolean noEarningOnRedemption;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefundPolicyInfo {
        private String refundTimeframe;
        private String description;
    }
}