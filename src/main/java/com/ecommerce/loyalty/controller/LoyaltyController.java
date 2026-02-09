package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.model.PointTransaction;
import com.ecommerce.loyalty.service.LoyaltyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Loyalty Rewards", description = "E-Commerce Loyalty Point Redemption API")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    @GetMapping("/users/{userId}/loyalty/eligibility")
    @Operation(summary = "Check user eligibility for point redemption")
    public ResponseEntity<EligibilityResponse> checkEligibility(@PathVariable UUID userId) {
        return ResponseEntity.ok(loyaltyService.checkEligibility(userId));
    }

    @GetMapping("/users/{userId}/loyalty/balance")
    @Operation(summary = "Get user's current loyalty point balance")
    public ResponseEntity<PointBalanceResponse> getPointBalance(@PathVariable UUID userId) {
        return ResponseEntity.ok(loyaltyService.getPointBalance(userId));
    }

    @PostMapping("/loyalty/convert")
    @Operation(summary = "Convert loyalty points to currency")
    public ResponseEntity<ConversionResponse> convertPoints(@Valid @RequestBody ConversionRequest request) {
        return ResponseEntity.ok(loyaltyService.convertPoints(request));
    }

    @PostMapping("/carts/{cartId}/validate-minimum")
    @Operation(summary = "Validate cart meets minimum for point redemption")
    public ResponseEntity<CartValidationResponse> validateCartMinimum(@PathVariable UUID cartId) {
        return ResponseEntity.ok(loyaltyService.validateCartMinimum(cartId));
    }

    @PostMapping("/orders/{orderId}/redeem-points")
    @Operation(summary = "Apply loyalty points to an order")
    public ResponseEntity<RedemptionResponse> redeemPoints(
            @PathVariable UUID orderId,
            @Valid @RequestBody RedemptionRequest request) {
        return ResponseEntity.ok(loyaltyService.redeemPoints(orderId, request));
    }

    @PostMapping("/orders/{orderId}/payments/partial")
    @Operation(summary = "Process partial payment for remaining balance")
    public ResponseEntity<PartialPaymentResponse> processPartialPayment(
            @PathVariable UUID orderId,
            @Valid @RequestBody PartialPaymentRequest request) {
        return ResponseEntity.ok(loyaltyService.processPartialPayment(orderId, request));
    }

    @PostMapping("/orders/{orderId}/cancel")
    @Operation(summary = "Cancel order and initiate point refund")
    public ResponseEntity<CancelOrderResponse> cancelOrder(
            @PathVariable UUID orderId,
            @Valid @RequestBody CancelOrderRequest request) {
        return ResponseEntity.ok(loyaltyService.cancelOrder(orderId, request));
    }

    @GetMapping("/users/{userId}/loyalty/refunds")
    @Operation(summary = "Get point refund history")
    public ResponseEntity<RefundHistoryResponse> getRefundHistory(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset) {
        return ResponseEntity.ok(loyaltyService.getRefundHistory(userId, limit, offset));
    }

    @GetMapping("/users/{userId}/loyalty/transactions")
    @Operation(summary = "Get loyalty point transaction history")
    public ResponseEntity<TransactionHistoryResponse> getTransactionHistory(
            @PathVariable UUID userId,
            @RequestParam(required = false) PointTransaction.TransactionType transactionType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset) {
        return ResponseEntity.ok(loyaltyService.getTransactionHistory(
                userId, transactionType, startDate, endDate, limit, offset));
    }

    @GetMapping("/loyalty/business-rules")
    @Operation(summary = "Get current business rules and constraints")
    public ResponseEntity<BusinessRulesResponse> getBusinessRules() {
        return ResponseEntity.ok(loyaltyService.getBusinessRules());
    }
}