package com.ecommerce.loyalty.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionRequest {
    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotNull(message = "Points to redeem are required")
    @Min(value = 100, message = "Minimum 100 points required")
    @Max(value = 5000, message = "Maximum 5000 points allowed per transaction")
    private Integer pointsToRedeem;
}