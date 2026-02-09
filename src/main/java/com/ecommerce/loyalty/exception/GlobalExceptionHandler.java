package com.ecommerce.loyalty.exception;

import com.ecommerce.loyalty.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InsufficientPointsException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientPoints(InsufficientPointsException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("requested", ex.getRequested());
        details.put("available", ex.getAvailable());

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "INSUFFICIENT_POINTS",
                "User does not have enough points for this redemption",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(CartBelowMinimumException.class)
    public ResponseEntity<ErrorResponse> handleCartBelowMinimum(CartBelowMinimumException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("currentSubtotal", ex.getCurrentSubtotal());
        details.put("minimumRequired", ex.getMinimumRequired());

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "CART_BELOW_MINIMUM",
                "Cart subtotal must be at least $20.00 to redeem points",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(ExceedsMaximumRedemptionException.class)
    public ResponseEntity<ErrorResponse> handleExceedsMaximum(ExceedsMaximumRedemptionException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("requested", ex.getRequested());
        details.put("maximum", ex.getMaximum());

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "EXCEEDS_MAXIMUM",
                "Cannot redeem more than 5,000 points per transaction",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(OrderAlreadyShippedException.class)
    public ResponseEntity<ErrorResponse> handleOrderAlreadyShipped(OrderAlreadyShippedException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("orderId", ex.getOrderId());

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "ORDER_ALREADY_SHIPPED",
                "Cannot cancel order that has already been shipped",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(PaymentDeclinedException.class)
    public ResponseEntity<ErrorResponse> handlePaymentDeclined(PaymentDeclinedException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("reason", ex.getReason());

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "PAYMENT_DECLINED",
                "Payment method was declined by the payment processor",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        Map<String, Object> details = new HashMap<>();
        details.put("resource", ex.getResource());
        details.put("id", ex.getId());

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "NOT_FOUND",
                "Requested resource not found",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, Object> details = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            details.put(error.getField(), error.getDefaultMessage());
        }

        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "INVALID_REQUEST",
                "Invalid request parameters",
                details,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(errorDetails));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse.ErrorDetails errorDetails = new ErrorResponse.ErrorDetails(
                "INTERNAL_SERVER_ERROR",
                "An unexpected error occurred. Please try again later.",
                null,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(errorDetails));
    }
}