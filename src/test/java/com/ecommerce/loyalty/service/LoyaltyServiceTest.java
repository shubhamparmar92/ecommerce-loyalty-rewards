package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.exception.*;
import com.ecommerce.loyalty.model.*;
import com.ecommerce.loyalty.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PointTransactionRepository pointTransactionRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private RefundRepository refundRepository;

    @InjectMocks
    private LoyaltyService loyaltyService;

    private User testUser;
    private UUID testUserId;
    private Order testOrder;
    private UUID testOrderId;
    private Cart testCart;
    private UUID testCartId;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testUser = new User();
        testUser.setId(testUserId);
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
        testUser.setLoyaltyPoints(1500);
        testUser.setTransactions(new ArrayList<>());

        testOrderId = UUID.randomUUID();
        testOrder = new Order();
        testOrder.setId(testOrderId);
        testOrder.setUser(testUser);
        testOrder.setSubtotal(new BigDecimal("50.00"));
        testOrder.setShippingCost(new BigDecimal("5.00"));
        testOrder.setTax(new BigDecimal("4.00"));
        testOrder.setDiscountApplied(BigDecimal.ZERO);
        testOrder.setPointsRedeemed(0);
        testOrder.setTotalAmount(new BigDecimal("59.00"));
        testOrder.setStatus(Order.OrderStatus.PENDING);

        testCartId = UUID.randomUUID();
        testCart = new Cart();
        testCart.setId(testCartId);
        testCart.setUser(testUser);
        testCart.setSubtotal(new BigDecimal("30.00"));
    }

    // TC-LR-001: Verify Redeem Points Option Visibility for Eligible User
    @Test
    @DisplayName("TC-LR-001: User with >= 500 points should be eligible")
    void testCheckEligibility_EligibleUser() {
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        EligibilityResponse response = loyaltyService.checkEligibility(testUserId);

        assertTrue(response.getIsEligible());
        assertEquals(1500, response.getCurrentBalance());
        assertEquals(500, response.getMinimumRequired());
        assertEquals("User is eligible to redeem loyalty points", response.getMessage());
    }

    // TC-LR-010: Verify Redeem Points Option Hidden for Users with < 500 Points
    @Test
    @DisplayName("TC-LR-010: User with < 500 points should not be eligible")
    void testCheckEligibility_IneligibleUser() {
        testUser.setLoyaltyPoints(450);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        EligibilityResponse response = loyaltyService.checkEligibility(testUserId);

        assertFalse(response.getIsEligible());
        assertEquals(450, response.getCurrentBalance());
        assertEquals("Insufficient points. Minimum 500 points required.", response.getMessage());
    }

    // TC-LR-019: Verify Boundary - Exactly 500 Points (Minimum Eligibility)
    @Test
    @DisplayName("TC-LR-019: User with exactly 500 points should be eligible")
    void testCheckEligibility_ExactlyMinimumPoints() {
        testUser.setLoyaltyPoints(500);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        EligibilityResponse response = loyaltyService.checkEligibility(testUserId);

        assertTrue(response.getIsEligible());
        assertEquals(500, response.getCurrentBalance());
    }

    // TC-LR-002: Verify Points to Dollar Conversion Rate
    @Test
    @DisplayName("TC-LR-002: 1000 points should convert to $10.00")
    void testConvertPoints_ValidConversion() {
        ConversionRequest request = new ConversionRequest(1000, testUserId);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        ConversionResponse response = loyaltyService.convertPoints(request);

        assertEquals(1000, response.getPoints());
        assertEquals(new BigDecimal("10.00"), response.getCurrencyValue());
        assertEquals("USD", response.getCurrency());
        assertEquals(100, response.getConversionRate());
    }

    // TC-LR-003: Verify Maximum Redemption Limit (5,000 Points)
    @Test
    @DisplayName("TC-LR-003: 5000 points should convert to $50.00")
    void testConvertPoints_MaximumRedemption() {
        ConversionRequest request = new ConversionRequest(5000, testUserId);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        ConversionResponse response = loyaltyService.convertPoints(request);

        assertEquals(5000, response.getPoints());
        assertEquals(new BigDecimal("50.00"), response.getCurrencyValue());
        assertEquals(5000, response.getMaxPointsAllowed());
    }

    // TC-LR-011: Verify System Prevents Redemption Exceeding 5,000 Points
    @Test
    @DisplayName("TC-LR-011: Attempting to convert > 5000 points should throw exception")
    void testConvertPoints_ExceedsMaximum() {
        ConversionRequest request = new ConversionRequest(6000, testUserId);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        assertThrows(ExceedsMaximumRedemptionException.class, () -> {
            loyaltyService.convertPoints(request);
        });
    }

    // TC-LR-006: Verify Minimum Cart Subtotal Requirement ($20)
    @Test
    @DisplayName("TC-LR-006: Cart with exactly $20.00 should be valid")
    void testValidateCartMinimum_ExactlyMinimum() {
        testCart.setSubtotal(new BigDecimal("20.00"));
        when(cartRepository.findById(testCartId)).thenReturn(Optional.of(testCart));

        CartValidationResponse response = loyaltyService.validateCartMinimum(testCartId);

        assertTrue(response.getIsValid());
        assertEquals(new BigDecimal("20.00"), response.getSubtotal());
        assertEquals("Cart meets minimum requirement for point redemption", response.getMessage());
    }

    // TC-LR-013: Verify Points Cannot Be Applied with Cart Subtotal < $20
    @Test
    @DisplayName("TC-LR-013: Cart below $20.00 should be invalid")
    void testValidateCartMinimum_BelowMinimum() {
        testCart.setSubtotal(new BigDecimal("19.99"));
        when(cartRepository.findById(testCartId)).thenReturn(Optional.of(testCart));

        CartValidationResponse response = loyaltyService.validateCartMinimum(testCartId);

        assertFalse(response.getIsValid());
        assertEquals("Cart subtotal must be at least $20.00 to redeem points", response.getMessage());
    }

    // TC-LR-004: Verify Partial Payment with Secondary Method
    @Test
    @DisplayName("TC-LR-004: Redeeming 2000 points on $50 order should require additional payment")
    void testRedeemPoints_RequiresPartialPayment() {
        RedemptionRequest request = new RedemptionRequest(testUserId, 2000);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
        when(pointTransactionRepository.save(any())).thenReturn(new PointTransaction());

        RedemptionResponse response = loyaltyService.redeemPoints(testOrderId, request);

        assertEquals(2000, response.getPointsRedeemed());
        assertEquals(new BigDecimal("20.00"), response.getDiscountApplied());
        assertEquals(new BigDecimal("30.00"), response.getRemainingBalance());
        assertTrue(response.getRequiresAdditionalPayment());
    }

    // TC-LR-012: Verify System Prevents Redemption Exceeding Available Balance
    @Test
    @DisplayName("TC-LR-012: Attempting to redeem more points than available should throw exception")
    void testRedeemPoints_InsufficientPoints() {
        testUser.setLoyaltyPoints(1000);
        RedemptionRequest request = new RedemptionRequest(testUserId, 1500);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

        assertThrows(InsufficientPointsException.class, () -> {
            loyaltyService.redeemPoints(testOrderId, request);
        });
    }

    // TC-LR-018: Verify Exact Balance Redemption
    @Test
    @DisplayName("TC-LR-018: Redeeming all available points should succeed")
    void testRedeemPoints_ExactBalance() {
        testUser.setLoyaltyPoints(1000);
        RedemptionRequest request = new RedemptionRequest(testUserId, 1000);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
        when(pointTransactionRepository.save(any())).thenReturn(new PointTransaction());

        RedemptionResponse response = loyaltyService.redeemPoints(testOrderId, request);

        assertEquals(1000, response.getPointsRedeemed());
        assertEquals(new BigDecimal("10.00"), response.getDiscountApplied());
        verify(userRepository).save(argThat(user -> user.getLoyaltyPoints() == 0));
    }

    // TC-LR-005: Verify Points Refund on Order Cancellation
    @Test
    @DisplayName("TC-LR-005: Canceling order should initiate point refund")
    void testCancelOrder_WithPointsRedeemed() {
        testOrder.setPointsRedeemed(3000);
        testOrder.setStatus(Order.OrderStatus.CONFIRMED);
        CancelOrderRequest request = new CancelOrderRequest(testUserId, "Changed mind");
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
        when(refundRepository.save(any())).thenAnswer(invocation -> {
            Refund refund = invocation.getArgument(0);
            refund.setId(UUID.randomUUID());
            return refund;
        });
        when(pointTransactionRepository.save(any())).thenReturn(new PointTransaction());

        CancelOrderResponse response = loyaltyService.cancelOrder(testOrderId, request);

        assertEquals(Order.OrderStatus.CANCELED, response.getStatus());
        assertEquals(3000, response.getPointsToRefund());
        assertNotNull(response.getRefundTransactionId());
        verify(orderRepository).save(argThat(order -> 
            order.getStatus() == Order.OrderStatus.CANCELED
        ));
    }

    // TC-LR-007: Verify Points Cannot Pay for Shipping or Taxes
    @Test
    @DisplayName("TC-LR-007: Points should only apply to subtotal, not shipping or taxes")
    void testRedeemPoints_DoesNotCoverShippingOrTax() {
        testOrder.setSubtotal(new BigDecimal("50.00"));
        testOrder.setShippingCost(new BigDecimal("10.00"));
        testOrder.setTax(new BigDecimal("5.00"));
        
        testUser.setLoyaltyPoints(5000);
        RedemptionRequest request = new RedemptionRequest(testUserId, 5000);
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));
        when(pointTransactionRepository.save(any())).thenReturn(new PointTransaction());

        RedemptionResponse response = loyaltyService.redeemPoints(testOrderId, request);

        // $50 discount applied to $50 subtotal = $0 subtotal
        // But shipping ($10) and tax ($5) still apply
        assertEquals(new BigDecimal("50.00"), response.getDiscountApplied());
        assertEquals(new BigDecimal("0.00"), response.getRemainingBalance());
        
        // Verify total amount includes shipping and tax
        verify(orderRepository).save(argThat(order -> 
            order.getTotalAmount().compareTo(new BigDecimal("15.00")) == 0
        ));
    }

    // Test for order already shipped exception
    @Test
    @DisplayName("Cannot cancel shipped order")
    void testCancelOrder_AlreadyShipped() {
        testOrder.setStatus(Order.OrderStatus.SHIPPED);
        CancelOrderRequest request = new CancelOrderRequest(testUserId, "Changed mind");
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

        assertThrows(OrderAlreadyShippedException.class, () -> {
            loyaltyService.cancelOrder(testOrderId, request);
        });
    }

    // Test business rules endpoint
    @Test
    @DisplayName("Get business rules should return all constraints")
    void testGetBusinessRules() {
        BusinessRulesResponse response = loyaltyService.getBusinessRules();

        assertNotNull(response);
        assertEquals(100, response.getConversionRate().getPointsPerDollar());
        assertEquals(500, response.getMinimumBalance());
        assertEquals(5000, response.getMaximumRedemption().getPoints());
        assertEquals(new BigDecimal("20.00"), response.getCartMinimum().getAmount());
        assertEquals(12, response.getPointExpiration().getExpirationPeriod());
        assertTrue(response.getExclusions().getCannotPayForShipping());
        assertTrue(response.getExclusions().getCannotPayForTaxes());
    }

    // Test resource not found
    @Test
    @DisplayName("Should throw exception when user not found")
    void testCheckEligibility_UserNotFound() {
        when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            loyaltyService.checkEligibility(testUserId);
        });
    }

    // Test cart below minimum during redemption
    @Test
    @DisplayName("Should throw exception when cart below minimum during redemption")
    void testRedeemPoints_CartBelowMinimum() {
        testOrder.setSubtotal(new BigDecimal("15.00"));
        RedemptionRequest request = new RedemptionRequest(testUserId, 1000);
        
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(orderRepository.findById(testOrderId)).thenReturn(Optional.of(testOrder));

        assertThrows(CartBelowMinimumException.class, () -> {
            loyaltyService.redeemPoints(testOrderId, request);
        });
    }
}