package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.exception.*;
import com.ecommerce.loyalty.model.*;
import com.ecommerce.loyalty.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoyaltyService {
    private static final Integer MINIMUM_POINTS_REQUIRED = 500;
    private static final Integer MAXIMUM_POINTS_PER_TRANSACTION = 5000;
    private static final Integer POINTS_PER_DOLLAR = 100;
    private static final BigDecimal CART_MINIMUM = new BigDecimal("20.00");
    private static final Integer POINT_EXPIRATION_MONTHS = 12;

    private final UserRepository userRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final RefundRepository refundRepository;

    public EligibilityResponse checkEligibility(UUID userId) {
        User user = findUserById(userId);
        boolean isEligible = user.getLoyaltyPoints() >= MINIMUM_POINTS_REQUIRED;
        String message = isEligible 
                ? "User is eligible to redeem loyalty points" 
                : "Insufficient points. Minimum 500 points required.";

        return new EligibilityResponse(
                userId,
                isEligible,
                user.getLoyaltyPoints(),
                MINIMUM_POINTS_REQUIRED,
                message
        );
    }

    public PointBalanceResponse getPointBalance(UUID userId) {
        User user = findUserById(userId);
        
        // Calculate pending expirations
        List<PointBalanceResponse.PendingExpiration> pendingExpirations = 
                pointTransactionRepository.findExpiredPoints(user, LocalDateTime.now().plusMonths(1))
                .stream()
                .map(pt -> new PointBalanceResponse.PendingExpiration(
                        pt.getPoints(),
                        pt.getExpirationDate()
                ))
                .collect(Collectors.toList());

        return new PointBalanceResponse(
                userId,
                user.getLoyaltyPoints(),
                user.getLoyaltyPoints(),
                pendingExpirations
        );
    }

    public ConversionResponse convertPoints(ConversionRequest request) {
        User user = findUserById(request.getUserId());
        
        // Validate maximum redemption
        if (request.getPoints() > MAXIMUM_POINTS_PER_TRANSACTION) {
            throw new ExceedsMaximumRedemptionException(request.getPoints(), MAXIMUM_POINTS_PER_TRANSACTION);
        }

        BigDecimal currencyValue = BigDecimal.valueOf(request.getPoints())
                .divide(BigDecimal.valueOf(POINTS_PER_DOLLAR), 2, RoundingMode.HALF_UP);

        BigDecimal maxCurrencyValue = BigDecimal.valueOf(MAXIMUM_POINTS_PER_TRANSACTION)
                .divide(BigDecimal.valueOf(POINTS_PER_DOLLAR), 2, RoundingMode.HALF_UP);

        return new ConversionResponse(
                request.getPoints(),
                currencyValue,
                "USD",
                POINTS_PER_DOLLAR,
                MAXIMUM_POINTS_PER_TRANSACTION,
                maxCurrencyValue
        );
    }

    public CartValidationResponse validateCartMinimum(UUID cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", cartId));

        boolean isValid = cart.getSubtotal().compareTo(CART_MINIMUM) >= 0;
        String message = isValid
                ? "Cart meets minimum requirement for point redemption"
                : "Cart subtotal must be at least $20.00 to redeem points";

        return new CartValidationResponse(
                cartId,
                cart.getSubtotal(),
                CART_MINIMUM,
                isValid,
                message
        );
    }

    @Transactional
    public RedemptionResponse redeemPoints(UUID orderId, RedemptionRequest request) {
        User user = findUserById(request.getUserId());
        Order order = findOrderById(orderId);

        // Validate eligibility
        if (user.getLoyaltyPoints() < MINIMUM_POINTS_REQUIRED) {
            throw new InsufficientPointsException(request.getPointsToRedeem(), user.getLoyaltyPoints());
        }

        // Validate sufficient points
        if (user.getLoyaltyPoints() < request.getPointsToRedeem()) {
            throw new InsufficientPointsException(request.getPointsToRedeem(), user.getLoyaltyPoints());
        }

        // Validate maximum redemption
        if (request.getPointsToRedeem() > MAXIMUM_POINTS_PER_TRANSACTION) {
            throw new ExceedsMaximumRedemptionException(request.getPointsToRedeem(), MAXIMUM_POINTS_PER_TRANSACTION);
        }

        // Validate cart minimum
        if (order.getSubtotal().compareTo(CART_MINIMUM) < 0) {
            throw new CartBelowMinimumException(order.getSubtotal(), CART_MINIMUM);
        }

        // Calculate discount
        BigDecimal discountApplied = BigDecimal.valueOf(request.getPointsToRedeem())
                .divide(BigDecimal.valueOf(POINTS_PER_DOLLAR), 2, RoundingMode.HALF_UP);

        // Deduct points
        user.setLoyaltyPoints(user.getLoyaltyPoints() - request.getPointsToRedeem());
        userRepository.save(user);

        // Create transaction record
        PointTransaction transaction = new PointTransaction();
        transaction.setUser(user);
        transaction.setType(PointTransaction.TransactionType.REDEEMED);
        transaction.setPoints(-request.getPointsToRedeem());
        transaction.setDescription("Points redeemed for order " + orderId);
        transaction.setOrder(order);
        transaction.setTimestamp(LocalDateTime.now());
        PointTransaction savedTransaction = pointTransactionRepository.save(transaction);

        // Update order
        order.setPointsRedeemed(request.getPointsToRedeem());
        order.setDiscountApplied(discountApplied);
        BigDecimal remainingBalance = order.getSubtotal().subtract(discountApplied);
        order.setTotalAmount(remainingBalance.add(order.getShippingCost()).add(order.getTax()));
        orderRepository.save(order);

        return new RedemptionResponse(
                orderId,
                request.getUserId(),
                request.getPointsToRedeem(),
                discountApplied,
                order.getSubtotal(),
                remainingBalance,
                remainingBalance.compareTo(BigDecimal.ZERO) > 0,
                savedTransaction.getId(),
                LocalDateTime.now()
        );
    }

    @Transactional
    public PartialPaymentResponse processPartialPayment(UUID orderId, PartialPaymentRequest request) {
        User user = findUserById(request.getUserId());
        Order order = findOrderById(orderId);

        // Simulate payment processing (in real scenario, integrate with payment gateway)
        boolean paymentSuccess = simulatePaymentProcessing(request);

        if (!paymentSuccess) {
            throw new PaymentDeclinedException("Insufficient funds");
        }

        // Update order
        order.setPaymentMethod(Order.PaymentMethod.PARTIAL);
        order.setStatus(Order.OrderStatus.CONFIRMED);
        orderRepository.save(order);

        UUID transactionId = UUID.randomUUID();
        String receiptUrl = "https://api.ecommerce.example.com/receipts/" + transactionId;

        return new PartialPaymentResponse(
                orderId,
                request.getUserId(),
                PartialPaymentResponse.PaymentStatus.SUCCESS,
                request.getAmount(),
                request.getPaymentMethod(),
                transactionId,
                LocalDateTime.now(),
                receiptUrl
        );
    }

    @Transactional
    public CancelOrderResponse cancelOrder(UUID orderId, CancelOrderRequest request) {
        User user = findUserById(request.getUserId());
        Order order = findOrderById(orderId);

        // Validate order can be canceled
        if (order.getStatus() == Order.OrderStatus.SHIPPED || 
            order.getStatus() == Order.OrderStatus.DELIVERED) {
            throw new OrderAlreadyShippedException(orderId);
        }

        // Update order status
        order.setStatus(Order.OrderStatus.CANCELED);
        order.setCanceledAt(LocalDateTime.now());
        order.setCancellationReason(request.getReason());
        orderRepository.save(order);

        // Create refund if points were redeemed
        Integer pointsToRefund = order.getPointsRedeemed();
        Refund refund = null;
        
        if (pointsToRefund > 0) {
            refund = new Refund();
            refund.setUser(user);
            refund.setOrder(order);
            refund.setPointsRefunded(pointsToRefund);
            refund.setStatus(Refund.RefundStatus.PENDING);
            refund.setRequestedAt(LocalDateTime.now());
            refund.setEstimatedRefundTime(LocalDateTime.now().plusHours(24));
            refund = refundRepository.save(refund);

            // Process refund asynchronously (simulated here)
            processRefund(refund, user);
        }

        return new CancelOrderResponse(
                orderId,
                Order.OrderStatus.CANCELED,
                pointsToRefund,
                refund != null ? refund.getStatus() : null,
                refund != null ? refund.getEstimatedRefundTime() : null,
                refund != null ? refund.getId() : null
        );
    }

    @Transactional
    protected void processRefund(Refund refund, User user) {
        // Refund points to user
        user.setLoyaltyPoints(user.getLoyaltyPoints() + refund.getPointsRefunded());
        userRepository.save(user);

        // Create refund transaction
        PointTransaction transaction = new PointTransaction();
        transaction.setUser(user);
        transaction.setType(PointTransaction.TransactionType.REFUNDED);
        transaction.setPoints(refund.getPointsRefunded());
        transaction.setDescription("Points refunded for canceled order " + refund.getOrder().getId());
        transaction.setOrder(refund.getOrder());
        transaction.setTimestamp(LocalDateTime.now());
        pointTransactionRepository.save(transaction);

        // Update refund status
        refund.setStatus(Refund.RefundStatus.COMPLETED);
        refund.setCompletedAt(LocalDateTime.now());
        refundRepository.save(refund);

        log.info("Refund processed: {} points refunded to user {}", 
                refund.getPointsRefunded(), user.getId());
    }

    public RefundHistoryResponse getRefundHistory(UUID userId, Integer limit, Integer offset) {
        User user = findUserById(userId);
        Pageable pageable = PageRequest.of(offset / limit, limit);
        Page<Refund> refundPage = refundRepository.findByUserOrderByRequestedAtDesc(user, pageable);

        List<RefundHistoryResponse.RefundRecord> records = refundPage.getContent().stream()
                .map(r -> new RefundHistoryResponse.RefundRecord(
                        r.getId(),
                        r.getOrder().getId(),
                        r.getPointsRefunded(),
                        r.getStatus(),
                        r.getRequestedAt(),
                        r.getCompletedAt()
                ))
                .collect(Collectors.toList());

        return new RefundHistoryResponse(
                userId,
                records,
                (int) refundPage.getTotalElements(),
                limit,
                offset
        );
    }

    public TransactionHistoryResponse getTransactionHistory(
            UUID userId, 
            PointTransaction.TransactionType type,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Integer limit, 
            Integer offset) {
        User user = findUserById(userId);
        Pageable pageable = PageRequest.of(offset / limit, limit);
        
        Page<PointTransaction> transactionPage;
        if (type != null) {
            transactionPage = pointTransactionRepository.findByUserAndTypeOrderByTimestampDesc(user, type, pageable);
        } else if (startDate != null && endDate != null) {
            transactionPage = pointTransactionRepository.findByUserAndTimestampBetweenOrderByTimestampDesc(
                    user, startDate, endDate, pageable);
        } else {
            transactionPage = pointTransactionRepository.findByUserOrderByTimestampDesc(user, pageable);
        }

        List<TransactionHistoryResponse.TransactionRecord> records = transactionPage.getContent().stream()
                .map(t -> new TransactionHistoryResponse.TransactionRecord(
                        t.getId(),
                        t.getType(),
                        t.getPoints(),
                        t.getTimestamp(),
                        t.getDescription(),
                        t.getOrder() != null ? t.getOrder().getId() : null,
                        t.getExpirationDate()
                ))
                .collect(Collectors.toList());

        return new TransactionHistoryResponse(
                userId,
                records,
                (int) transactionPage.getTotalElements(),
                limit,
                offset
        );
    }

    public BusinessRulesResponse getBusinessRules() {
        return new BusinessRulesResponse(
                new BusinessRulesResponse.ConversionRateInfo(
                        POINTS_PER_DOLLAR,
                        "100 points = $1.00 USD"
                ),
                MINIMUM_POINTS_REQUIRED,
                new BusinessRulesResponse.MaximumRedemptionInfo(
                        MAXIMUM_POINTS_PER_TRANSACTION,
                        new BigDecimal("50.00"),
                        "USD"
                ),
                new BusinessRulesResponse.CartMinimumInfo(
                        CART_MINIMUM,
                        "USD",
                        "Cart subtotal (before taxes and shipping) must be at least $20.00"
                ),
                new BusinessRulesResponse.PointExpirationInfo(
                        POINT_EXPIRATION_MONTHS,
                        "Points expire 12 months after earning date"
                ),
                new BusinessRulesResponse.ExclusionsInfo(
                        true,
                        true,
                        true
                ),
                new BusinessRulesResponse.RefundPolicyInfo(
                        "24 hours",
                        "Points are refunded within 24 hours of order cancellation"
                )
        );
    }

    private User findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private Order findOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    }

    private boolean simulatePaymentProcessing(PartialPaymentRequest request) {
        // Simulate payment gateway processing
        // In real scenario, integrate with Stripe, PayPal, etc.
        return true;
    }
}