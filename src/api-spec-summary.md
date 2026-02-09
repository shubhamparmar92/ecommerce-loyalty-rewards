# API Specification Summary
## E-Commerce Loyalty Rewards API

**Version:** 1.0.0  
**Format:** OpenAPI 3.0.3  
**Base URL:** `https://api.ecommerce.example.com/v1`

---

## 📋 Overview

This API specification defines the complete contract for the **Smart Loyalty Point Redemption** feature in the e-commerce checkout process. It enables registered users to redeem accumulated loyalty points for discounts during checkout, with comprehensive support for eligibility validation, conversion calculations, partial payments, and automated refunds.

---

## 🔐 Security

**Authentication Method:** Bearer Token (JWT)  
All endpoints require authentication via JWT token in the Authorization header:
```
Authorization: Bearer <jwt_token>
```

---

## 📊 API Endpoints Summary

### **1. Eligibility Management**

#### `GET /users/{userId}/loyalty/eligibility`
- **Purpose:** Check if user is eligible to redeem loyalty points
- **Requirements:** 
  - User must be authenticated
  - Minimum balance of 500 points required
- **Response:** Eligibility status with current balance
- **Maps to JIRA Story:** Implement Eligibility Check for Loyalty Point Redemption

---

### **2. Point Balance & Conversion**

#### `GET /users/{userId}/loyalty/balance`
- **Purpose:** Retrieve user's current loyalty point balance
- **Response:** Available balance and expiration details
- **Maps to JIRA Story:** Implement Points to Currency Conversion Logic

#### `POST /loyalty/convert`
- **Purpose:** Convert loyalty points to currency value
- **Conversion Rate:** 100 points = $1.00 USD
- **Maximum:** 5,000 points ($50.00) per transaction
- **Request Body:**
  ```json
  {
    "points": 2500,
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
  }
  ```
- **Response:** Currency value and conversion details
- **Maps to JIRA Story:** Implement Points to Currency Conversion Logic

---

### **3. Cart Validation**

#### `POST /carts/{cartId}/validate-minimum`
- **Purpose:** Validate cart meets minimum requirement for point redemption
- **Minimum Required:** $20.00 (subtotal before taxes/shipping)
- **Response:** Validation status and cart details
- **Maps to JIRA Story:** Implement Cart Minimum Validation

---

### **4. Point Redemption**

#### `POST /orders/{orderId}/redeem-points`
- **Purpose:** Apply loyalty points to an order
- **Validations Performed:**
  - User eligibility check
  - Cart minimum validation ($20.00)
  - Point availability verification
  - Maximum redemption limit (5,000 points)
- **Request Body:**
  ```json
  {
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "pointsToRedeem": 2000
  }
  ```
- **Response:** Redemption details including remaining balance
- **Error Codes:**
  - `INSUFFICIENT_POINTS` - User doesn't have enough points
  - `CART_BELOW_MINIMUM` - Cart subtotal below $20.00
  - `EXCEEDS_MAXIMUM` - Attempting to redeem more than 5,000 points
- **Maps to JIRA Stories:** 
  - Implement Eligibility Check for Loyalty Point Redemption
  - Implement Points to Currency Conversion Logic
  - Implement Cart Minimum Validation

---

### **5. Partial Payments**

#### `POST /orders/{orderId}/payments/partial`
- **Purpose:** Process remaining balance after point redemption
- **Supported Payment Methods:**
  - Credit Card (via tokenized card)
  - PayPal
- **Request Body (Credit Card):**
  ```json
  {
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "amount": 55.99,
    "paymentMethod": "CREDIT_CARD",
    "paymentDetails": {
      "cardToken": "tok_visa_4242",
      "cardLast4": "4242",
      "cardBrand": "Visa"
    }
  }
  ```
- **Request Body (PayPal):**
  ```json
  {
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "amount": 55.99,
    "paymentMethod": "PAYPAL",
    "paymentDetails": {
      "paypalEmail": "user@example.com",
      "paypalTransactionId": "PAY-123ABC"
    }
  }
  ```
- **Response:** Payment status and transaction details
- **Atomicity:** Both point deduction and payment must succeed together
- **Maps to JIRA Story:** Implement Partial Payment Flow

---

### **6. Order Cancellation & Refunds**

#### `POST /orders/{orderId}/cancel`
- **Purpose:** Cancel order and initiate automatic point refund
- **Refund SLA:** Points refunded within 24 hours
- **Request Body:**
  ```json
  {
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "reason": "Changed my mind"
  }
  ```
- **Response:** Cancellation confirmation and refund status
- **Error Codes:**
  - `ORDER_ALREADY_SHIPPED` - Cannot cancel shipped orders
- **Maps to JIRA Story:** Implement Point Refund Processing

#### `GET /users/{userId}/loyalty/refunds`
- **Purpose:** Retrieve point refund history
- **Query Parameters:**
  - `limit` (default: 20, max: 100)
  - `offset` (default: 0)
- **Response:** List of refund records with status
- **Maps to JIRA Story:** Implement Point Refund Processing

---

### **7. Transaction History**

#### `GET /users/{userId}/loyalty/transactions`
- **Purpose:** Get complete loyalty point transaction history
- **Transaction Types:**
  - `EARNED` - Points earned from purchases
  - `REDEEMED` - Points used for discounts
  - `EXPIRED` - Points that expired (12-month rule)
  - `REFUNDED` - Points returned from canceled orders
- **Query Parameters:**
  - `transactionType` - Filter by type
  - `startDate` - Filter from date (ISO 8601)
  - `endDate` - Filter to date (ISO 8601)
  - `limit` (default: 20, max: 100)
  - `offset` (default: 0)
- **Response:** Paginated transaction list
- **Maps to JIRA Story:** Implement Business Rules and Constraints

---

### **8. Business Rules**

#### `GET /loyalty/business-rules`
- **Purpose:** Retrieve current business rules and constraints
- **Response Includes:**
  - Conversion rate (100 points = $1 USD)
  - Minimum balance requirement (500 points)
  - Maximum redemption limit (5,000 points / $50)
  - Cart minimum ($20.00)
  - Point expiration policy (12 months)
  - Exclusions:
    - Points cannot pay for shipping
    - Points cannot pay for taxes
    - No earning points on redemption transactions
  - Refund policy (24-hour timeframe)
- **Maps to JIRA Story:** Implement Business Rules and Constraints

---

## 📐 Data Models

### **Key Schemas**

1. **EligibilityResponse** - User eligibility status
2. **PointBalanceResponse** - Current point balance with expiration details
3. **ConversionRequest/Response** - Point-to-currency conversion
4. **CartValidationResponse** - Cart minimum validation results
5. **RedemptionRequest/Response** - Point redemption transaction
6. **PartialPaymentRequest/Response** - Secondary payment processing
7. **CancelOrderRequest/Response** - Order cancellation and refund initiation
8. **RefundRecord** - Individual refund transaction details
9. **TransactionRecord** - Point transaction history entry
10. **BusinessRulesResponse** - Complete business rule configuration
11. **ErrorResponse** - Standardized error format

---

## ⚠️ Error Handling

### **Standard HTTP Status Codes**

- **200 OK** - Request successful
- **400 Bad Request** - Invalid input parameters
- **401 Unauthorized** - Authentication required or failed
- **402 Payment Required** - Payment method declined
- **404 Not Found** - Resource not found
- **422 Unprocessable Entity** - Validation failed (business rule violation)
- **500 Internal Server Error** - Unexpected server error

### **Error Response Format**

```json
{
  "error": {
    "code": "INSUFFICIENT_POINTS",
    "message": "User does not have enough points for this redemption",
    "details": {
      "requested": 3000,
      "available": 1500
    },
    "timestamp": "2026-01-15T14:30:00Z"
  }
}
```

### **Common Error Codes**

- `INSUFFICIENT_POINTS` - User doesn't have enough points
- `CART_BELOW_MINIMUM` - Cart subtotal below $20.00 threshold
- `EXCEEDS_MAXIMUM` - Redemption exceeds 5,000 point limit
- `PAYMENT_DECLINED` - Payment method was declined
- `ORDER_ALREADY_SHIPPED` - Cannot cancel shipped order
- `INVALID_REQUEST` - Invalid request parameters
- `UNAUTHORIZED` - Authentication failed
- `NOT_FOUND` - Resource not found
- `INTERNAL_SERVER_ERROR` - Unexpected error

---

## 🔄 Business Rules Enforcement

### **Conversion Rules**
- **Rate:** 100 points = $1.00 USD
- **Minimum Redemption:** 100 points ($1.00)
- **Maximum Redemption:** 5,000 points ($50.00) per transaction

### **Eligibility Rules**
- User must be authenticated (logged in)
- Minimum balance of 500 points required to redeem

### **Cart Rules**
- Cart subtotal (before taxes and shipping) must be at least $20.00
- Points apply only to product subtotal
- Points cannot be used for shipping fees
- Points cannot be used for government taxes

### **Point Lifecycle Rules**
- Points expire 12 months after earning date
- Points are automatically refunded within 24 hours of order cancellation
- Users cannot earn new points on transactions where points were redeemed

### **Payment Rules**
- Partial payments supported via Credit Card or PayPal
- Point deduction and payment processing are atomic (both must succeed)

---

## 📝 JIRA Story Mapping

| JIRA Story | API Endpoints |
|------------|---------------|
| **Story 1:** Implement Eligibility Check | `GET /users/{userId}/loyalty/eligibility` |
| **Story 2:** Implement Points to Currency Conversion | `GET /users/{userId}/loyalty/balance`<br>`POST /loyalty/convert` |
| **Story 3:** Implement Cart Minimum Validation | `POST /carts/{cartId}/validate-minimum` |
| **Story 4:** Implement Partial Payment Flow | `POST /orders/{orderId}/payments/partial` |
| **Story 5:** Implement Point Refund Processing | `POST /orders/{orderId}/cancel`<br>`GET /users/{userId}/loyalty/refunds` |
| **Story 6:** Implement Business Rules and Constraints | `GET /loyalty/business-rules`<br>`GET /users/{userId}/loyalty/transactions` |
| **Cross-Cutting:** Point Redemption | `POST /orders/{orderId}/redeem-points` |

---

## 🚀 Implementation Notes

### **RESTful Design Principles**
- Resource-based URLs (nouns, not verbs)
- Plural nouns for collections (`/users`, `/orders`, `/refunds`)
- HTTP methods indicate actions (GET, POST)
- Proper HTTP status codes for responses
- Consistent error response format

### **Security Considerations**
- All endpoints require JWT authentication
- User ID validation to prevent unauthorized access
- Sensitive payment data tokenized (PCI compliance)
- Rate limiting recommended for production

### **Performance Considerations**
- Pagination support for list endpoints (limit/offset)
- Efficient filtering via query parameters
- Atomic transactions for payment operations
- Background job processing for refunds (24-hour SLA)

### **Integration Points**
- Payment gateway integration for Credit Card and PayPal
- Notification system for refund confirmations
- Point expiration tracking system (12-month rule)
- Order management system for cancellations

---

## 📁 Files Generated

1. **loyalty-rewards-api-spec.yaml** - Complete OpenAPI 3.0.3 specification
2. **api-spec-summary.md** - This summary document

---

## ✅ Validation Checklist

- ✅ All 6 JIRA stories mapped to API endpoints
- ✅ All functional requirements (F-01 through F-07) covered
- ✅ Business rules enforced via validation endpoints
- ✅ RESTful design principles followed
- ✅ Comprehensive error handling defined
- ✅ Security (Bearer token) implemented
- ✅ Request/response schemas fully documented
- ✅ Example payloads provided for all endpoints
- ✅ HTTP status codes properly assigned
- ✅ OpenAPI 3.0.3 standard compliance

---

## 🔧 Next Steps

1. **Review** the API specification with stakeholders
2. **Import** into Swagger UI or Postman for interactive documentation
3. **Generate** server stubs and client SDKs from OpenAPI spec
4. **Implement** backend services according to the contract
5. **Create** automated tests based on example payloads
6. **Deploy** to development environment for integration testing
7. **Document** any deviations or extensions needed during implementation

---

**Document Generated:** API Specification from JIRA Stories  
**Source:** JIRA Task Structure (35 tasks)  
**Project:** E-Commerce Loyalty Rewards Module (ECOM)  
**Specification Standard:** OpenAPI 3.0.3
