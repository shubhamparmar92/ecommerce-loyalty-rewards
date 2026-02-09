package com.ecommerce.loyalty.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartValidationResponse {
    private UUID cartId;
    private BigDecimal subtotal;
    private BigDecimal minimumRequired;
    private Boolean isValid;
    private String message;
}