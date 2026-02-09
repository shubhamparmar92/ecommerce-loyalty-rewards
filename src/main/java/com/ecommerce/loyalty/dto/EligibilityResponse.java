package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityResponse {
    private UUID userId;
    private Boolean isEligible;
    private Integer currentBalance;
    private Integer minimumRequired;
    private String message;
}