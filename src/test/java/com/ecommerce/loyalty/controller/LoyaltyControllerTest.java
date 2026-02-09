package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.model.Order;
import com.ecommerce.loyalty.model.PointTransaction;
import com.ecommerce.loyalty.service.LoyaltyService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoyaltyController.class)
class LoyaltyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private LoyaltyService loyaltyService;

    private UUID testUserId;
    private UUID testOrderId;
    private UUID testCartId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
        testOrderId = UUID.randomUUID();
        testCartId = UUID.randomUUID();
    }

    @Test
    @DisplayName("GET /users/{userId}/loyalty/eligibility - Eligible user")
    void testCheckEligibility_Success() throws Exception {
        EligibilityResponse response = new EligibilityResponse(
                testUserId, true, 1500, 500, "User is eligible to redeem loyalty points"
        );

        when(loyaltyService.checkEligibility(testUserId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{userId}/loyalty/eligibility", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUserId.toString()))
                .andExpect(jsonPath("$.isEligible").value(true))
                .andExpect(jsonPath("$.currentBalance").value(1500))
                .andExpect(jsonPath("$.minimumRequired").value(500));
    }

    @Test
    @DisplayName("GET /users/{userId}/loyalty/balance - Get point balance")
    void testGetPointBalance_Success() throws Exception {
        PointBalanceResponse response = new PointBalanceResponse(
                testUserId, 2500, 2500, new ArrayList<>()
        );

        when(loyaltyService.getPointBalance(testUserId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{userId}/loyalty/balance", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUserId.toString()))
                .andExpect(jsonPath("$.totalBalance").value(2500))
                .andExpect(jsonPath("$.availableBalance").value(2500));
    }

    @Test
    @DisplayName("POST /loyalty/convert - Convert points to currency")
    void testConvertPoints_Success() throws Exception {
        ConversionRequest request = new ConversionRequest(2500, testUserId);
        ConversionResponse response = new ConversionResponse(
                2500, new BigDecimal("25.00"), "USD", 100, 5000, new BigDecimal("50.00")
        );

        when(loyaltyService.convertPoints(any(ConversionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/loyalty/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.points").value(2500))
                .andExpect(jsonPath("$.currencyValue").value(25.00))
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    @DisplayName("POST /loyalty/convert - Validation error for invalid points")
    void testConvertPoints_ValidationError() throws Exception {
        ConversionRequest request = new ConversionRequest(50, testUserId); // Below minimum

        mockMvc.perform(post("/api/v1/loyalty/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /carts/{cartId}/validate-minimum - Valid cart")
    void testValidateCartMinimum_Success() throws Exception {
        CartValidationResponse response = new CartValidationResponse(
                testCartId, new BigDecimal("45.99"), new BigDecimal("20.00"), 
                true, "Cart meets minimum requirement for point redemption"
        );

        when(loyaltyService.validateCartMinimum(testCartId)).thenReturn(response);

        mockMvc.perform(post("/api/v1/carts/{cartId}/validate-minimum", testCartId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isValid").value(true))
                .andExpect(jsonPath("$.subtotal").value(45.99));
    }

    @Test
    @DisplayName("POST /orders/{orderId}/redeem-points - Successful redemption")
    void testRedeemPoints_Success() throws Exception {
        RedemptionRequest request = new RedemptionRequest(testUserId, 2000);
        RedemptionResponse response = new RedemptionResponse(
                testOrderId, testUserId, 2000, new BigDecimal("20.00"),
                new BigDecimal("75.99"), new BigDecimal("55.99"),
                true, UUID.randomUUID(), LocalDateTime.now()
        );

        when(loyaltyService.redeemPoints(eq(testOrderId), any(RedemptionRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/{orderId}/redeem-points", testOrderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pointsRedeemed").value(2000))
                .andExpect(jsonPath("$.discountApplied").value(20.00))
                .andExpect(jsonPath("$.requiresAdditionalPayment").value(true));
    }

    @Test
    @DisplayName("POST /orders/{orderId}/payments/partial - Process partial payment")
    void testProcessPartialPayment_Success() throws Exception {
        Map<String, String> paymentDetails = new HashMap<>();
        paymentDetails.put("cardToken", "tok_visa_4242");
        paymentDetails.put("cardLast4", "4242");
        
        PartialPaymentRequest request = new PartialPaymentRequest(
                testUserId, new BigDecimal("55.99"), Order.PaymentMethod.CREDIT_CARD, paymentDetails
        );
        
        PartialPaymentResponse response = new PartialPaymentResponse(
                testOrderId, testUserId, PartialPaymentResponse.PaymentStatus.SUCCESS,
                new BigDecimal("55.99"), Order.PaymentMethod.CREDIT_CARD,
                UUID.randomUUID(), LocalDateTime.now(), "https://example.com/receipt"
        );

        when(loyaltyService.processPartialPayment(eq(testOrderId), any(PartialPaymentRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/{orderId}/payments/partial", testOrderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("SUCCESS"))
                .andExpect(jsonPath("$.amountCharged").value(55.99));
    }

    @Test
    @DisplayName("POST /orders/{orderId}/cancel - Cancel order and refund points")
    void testCancelOrder_Success() throws Exception {
        CancelOrderRequest request = new CancelOrderRequest(testUserId, "Changed mind");
        CancelOrderResponse response = new CancelOrderResponse(
                testOrderId, Order.OrderStatus.CANCELED, 3000,
                com.ecommerce.loyalty.model.Refund.RefundStatus.PENDING,
                LocalDateTime.now().plusHours(24), UUID.randomUUID()
        );

        when(loyaltyService.cancelOrder(eq(testOrderId), any(CancelOrderRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/{orderId}/cancel", testOrderId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELED"))
                .andExpect(jsonPath("$.pointsToRefund").value(3000));
    }

    @Test
    @DisplayName("GET /users/{userId}/loyalty/refunds - Get refund history")
    void testGetRefundHistory_Success() throws Exception {
        List<RefundHistoryResponse.RefundRecord> records = Arrays.asList(
                new RefundHistoryResponse.RefundRecord(
                        UUID.randomUUID(), testOrderId, 3000,
                        com.ecommerce.loyalty.model.Refund.RefundStatus.COMPLETED,
                        LocalDateTime.now().minusDays(1), LocalDateTime.now()
                )
        );
        
        RefundHistoryResponse response = new RefundHistoryResponse(
                testUserId, records, 1, 20, 0
        );

        when(loyaltyService.getRefundHistory(testUserId, 20, 0)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{userId}/loyalty/refunds", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUserId.toString()))
                .andExpect(jsonPath("$.totalCount").value(1));
    }

    @Test
    @DisplayName("GET /users/{userId}/loyalty/transactions - Get transaction history")
    void testGetTransactionHistory_Success() throws Exception {
        List<TransactionHistoryResponse.TransactionRecord> records = Arrays.asList(
                new TransactionHistoryResponse.TransactionRecord(
                        UUID.randomUUID(), PointTransaction.TransactionType.REDEEMED,
                        -2000, LocalDateTime.now(), "Points redeemed",
                        testOrderId, null
                )
        );
        
        TransactionHistoryResponse response = new TransactionHistoryResponse(
                testUserId, records, 1, 20, 0
        );

        when(loyaltyService.getTransactionHistory(testUserId, null, null, null, 20, 0))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{userId}/loyalty/transactions", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(testUserId.toString()))
                .andExpect(jsonPath("$.totalCount").value(1));
    }

    @Test
    @DisplayName("GET /loyalty/business-rules - Get business rules")
    void testGetBusinessRules_Success() throws Exception {
        BusinessRulesResponse response = new BusinessRulesResponse(
                new BusinessRulesResponse.ConversionRateInfo(100, "100 points = $1.00 USD"),
                500,
                new BusinessRulesResponse.MaximumRedemptionInfo(5000, new BigDecimal("50.00"), "USD"),
                new BusinessRulesResponse.CartMinimumInfo(new BigDecimal("20.00"), "USD", "Cart minimum $20"),
                new BusinessRulesResponse.PointExpirationInfo(12, "12 months"),
                new BusinessRulesResponse.ExclusionsInfo(true, true, true),
                new BusinessRulesResponse.RefundPolicyInfo("24 hours", "Refund within 24 hours")
        );

        when(loyaltyService.getBusinessRules()).thenReturn(response);

        mockMvc.perform(get("/api/v1/loyalty/business-rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversionRate.pointsPerDollar").value(100))
                .andExpect(jsonPath("$.minimumBalance").value(500))
                .andExpect(jsonPath("$.maximumRedemption.points").value(5000));
    }
}