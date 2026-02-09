package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResponse {
    private Integer points;
    private BigDecimal currencyValue;
    private String currency;
    private Integer conversionRate;
    private Integer maxPointsAllowed;
    private BigDecimal maxCurrencyValue;
}