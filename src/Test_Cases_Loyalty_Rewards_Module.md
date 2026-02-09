# Test Cases: Loyalty Rewards Module
**Project:** E-Commerce Checkout Enhancements  
**Feature ID:** REQ-LR-2026  
**Document Version:** 1.0  
**Date:** 2024  

---

## Table of Contents
1. [Test Case Summary](#test-case-summary)
2. [Positive Test Cases](#positive-test-cases)
3. [Negative Test Cases](#negative-test-cases)
4. [Edge Cases](#edge-cases)
5. [Traceability Matrix](#traceability-matrix)

---

## Test Case Summary

| **Priority** | **Category** | **Total Cases** |
|--------------|--------------|----------------|
| P0 (Smoke)   | Critical Path | 5 |
| P1 (Sanity)  | Functional    | 8 |
| P2 (Regression) | Edge/Negative | 10 |
| **Total**    |               | **23** |

---

## Positive Test Cases

### TC-LR-001: Verify Redeem Points Option Visibility for Eligible User
**Requirement ID:** F-01  
**Priority:** P0 (Smoke)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in
- User has a loyalty point balance ≥ 500 points

**Test Steps:**
1. Navigate to the checkout page
2. Observe the payment options section

**Expected Result:**
- "Redeem Points" option is visible and enabled

**Post-conditions:**
- No changes to user account or cart

---

### TC-LR-002: Verify Points to Dollar Conversion Rate
**Requirement ID:** F-02  
**Priority:** P0 (Smoke)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in with 1,000 loyalty points
- Cart subtotal is $30.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 1,000 points
4. Click "Apply"

**Expected Result:**
- Discount of $10.00 is applied to the order
- Remaining balance shows $20.00 (before tax/shipping)
- Points balance decreases by 1,000

**Post-conditions:**
- Points are deducted from user account
- Order total is updated

---

### TC-LR-003: Verify Maximum Redemption Limit (5,000 Points)
**Requirement ID:** F-03  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in with 10,000 loyalty points
- Cart subtotal is $100.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 5,000 points
4. Click "Apply"

**Expected Result:**
- Discount of $50.00 is applied
- Remaining order balance is $50.00 (before tax/shipping)
- Points balance decreases by 5,000

**Post-conditions:**
- 5,000 points deducted
- Order total updated correctly

---

### TC-LR-004: Verify Partial Payment with Secondary Method
**Requirement ID:** F-06  
**Priority:** P0 (Smoke)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in with 2,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 2,000 points (=$20.00 discount)
4. Click "Apply"
5. Observe payment options

**Expected Result:**
- Discount of $20.00 is applied
- Remaining balance is $30.00 (before tax/shipping)
- UI prompts for secondary payment method (Credit Card or PayPal)
- User can complete payment with secondary method

**Post-conditions:**
- 2,000 points deducted
- Order completed with combined payment

---

### TC-LR-005: Verify Points Refund on Order Cancellation
**Requirement ID:** F-07  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User completed an order using 3,000 loyalty points
- Order status is "Confirmed"

**Test Steps:**
1. Cancel the order
2. Wait for system processing (up to 24 hours)
3. Check user's loyalty points balance

**Expected Result:**
- 3,000 points are refunded to user's account within 24 hours
- User receives notification of points refund

**Post-conditions:**
- Points balance restored
- Order status is "Cancelled"

---

### TC-LR-006: Verify Minimum Cart Subtotal Requirement ($20)
**Requirement ID:** F-05  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in with 1,000 loyalty points
- Cart subtotal is exactly $20.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 500 points
4. Click "Apply"

**Expected Result:**
- Discount of $5.00 is applied
- Remaining balance is $15.00 (before tax/shipping)
- Points redemption is successful

**Post-conditions:**
- 500 points deducted
- Order total updated

---

### TC-LR-007: Verify Points Cannot Pay for Shipping or Taxes
**Requirement ID:** Business Rule 1  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in with 5,000 loyalty points
- Cart subtotal is $50.00
- Shipping cost is $10.00
- Tax is $5.00
- Total order = $65.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 5,000 points (=$50.00)
4. Click "Apply"
5. Review order summary

**Expected Result:**
- $50.00 discount applied to subtotal only
- Subtotal becomes $0.00
- Shipping ($10.00) and Tax ($5.00) remain unchanged
- User must pay $15.00 via secondary payment method

**Post-conditions:**
- 5,000 points deducted
- Order completed with $15.00 payment

---

### TC-LR-008: Verify No New Points Earned on Redemption Transaction
**Requirement ID:** Business Rule 3  
**Priority:** P2 (Regression)  
**Test Type:** Functional - Positive  

**Pre-conditions:**
- User is logged in with 2,000 loyalty points
- Cart subtotal is $40.00
- Normal earning rate is 10 points per $1 spent

**Test Steps:**
1. Navigate to checkout
2. Redeem 1,000 points (=$10.00 discount)
3. Pay remaining $30.00 with credit card
4. Complete the order
5. Check loyalty points balance

**Expected Result:**
- No new points are earned on this transaction
- Points balance shows: Original 2,000 - 1,000 redeemed = 1,000 points

**Post-conditions:**
- Points balance is 1,000 (no new points added)

---

## Negative Test Cases

### TC-LR-009: Verify Redeem Points Option Hidden for Guest Users
**Requirement ID:** F-01  
**Priority:** P0 (Smoke)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is NOT logged in (guest checkout)

**Test Steps:**
1. Add items to cart
2. Navigate to checkout page
3. Observe payment options

**Expected Result:**
- "Redeem Points" option is NOT visible
- Only standard payment methods are shown

**Post-conditions:**
- No changes to system state

---

### TC-LR-010: Verify Redeem Points Option Hidden for Users with < 500 Points
**Requirement ID:** F-01  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in
- User has 499 loyalty points

**Test Steps:**
1. Navigate to checkout page
2. Observe payment options section

**Expected Result:**
- "Redeem Points" option is NOT visible or is disabled
- Message displayed: "You need at least 500 points to redeem"

**Post-conditions:**
- No changes to user account

---

### TC-LR-011: Verify System Prevents Redemption Exceeding 5,000 Points
**Requirement ID:** F-03  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 10,000 loyalty points
- Cart subtotal is $100.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 6,000 points
4. Click "Apply"

**Expected Result:**
- Error message: "Maximum redemption is 5,000 points ($50.00) per transaction"
- No discount is applied
- Points balance remains unchanged

**Post-conditions:**
- No points deducted
- Order total unchanged

---

### TC-LR-012: Verify System Prevents Redemption Exceeding Available Balance
**Requirement ID:** F-04  
**Priority:** P0 (Smoke)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 1,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 1,500 points
4. Click "Apply"

**Expected Result:**
- Error message: "Insufficient points. You have 1,000 points available"
- No discount is applied
- Points balance remains 1,000

**Post-conditions:**
- No points deducted
- Order total unchanged

---

### TC-LR-013: Verify Points Cannot Be Applied with Cart Subtotal < $20
**Requirement ID:** F-05  
**Priority:** P1 (Sanity)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 1,000 loyalty points
- Cart subtotal is $19.99

**Test Steps:**
1. Navigate to checkout
2. Attempt to select "Redeem Points"

**Expected Result:**
- "Redeem Points" option is disabled or grayed out
- Message displayed: "Cart minimum of $20.00 required to redeem points"
- No points can be applied

**Post-conditions:**
- No changes to cart or points balance

---

### TC-LR-014: Verify Invalid Input Handling (Non-numeric Points)
**Requirement ID:** F-02, F-03, F-04  
**Priority:** P2 (Regression)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 2,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter "ABC" in the points field
4. Click "Apply"

**Expected Result:**
- Error message: "Please enter a valid number of points"
- No discount is applied
- Points balance unchanged

**Post-conditions:**
- No points deducted

---

### TC-LR-015: Verify Invalid Input Handling (Negative Points)
**Requirement ID:** F-02, F-03, F-04  
**Priority:** P2 (Regression)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 2,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter "-500" in the points field
4. Click "Apply"

**Expected Result:**
- Error message: "Points must be a positive number"
- No discount is applied
- Points balance unchanged

**Post-conditions:**
- No points deducted

---

### TC-LR-016: Verify Invalid Input Handling (Zero Points)
**Requirement ID:** F-02, F-03, F-04  
**Priority:** P2 (Regression)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 2,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter "0" in the points field
4. Click "Apply"

**Expected Result:**
- Error message: "Please enter a valid number of points greater than 0"
- No discount is applied

**Post-conditions:**
- No points deducted

---

### TC-LR-017: Verify Invalid Input Handling (Decimal Points)
**Requirement ID:** F-02  
**Priority:** P2 (Regression)  
**Test Type:** Functional - Negative  

**Pre-conditions:**
- User is logged in with 2,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter "500.5" in the points field
4. Click "Apply"

**Expected Result:**
- System either:
  - Rounds down to 500 points and applies discount, OR
  - Shows error: "Points must be a whole number"
- Behavior should be consistent with system design

**Post-conditions:**
- Points deducted only if valid rounding occurs

---

## Edge Cases

### TC-LR-018: Verify Exact Balance Redemption
**Requirement ID:** F-04  
**Priority:** P1 (Sanity)  
**Test Type:** Edge Case  

**Pre-conditions:**
- User is logged in with exactly 1,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 1,000 points (all available points)
4. Click "Apply"

**Expected Result:**
- Discount of $10.00 is applied
- Points balance becomes 0
- User can complete order with secondary payment for remaining $40.00

**Post-conditions:**
- User has 0 loyalty points
- Order completed successfully

---

### TC-LR-019: Verify Boundary - Exactly 500 Points (Minimum Eligibility)
**Requirement ID:** F-01  
**Priority:** P1 (Sanity)  
**Test Type:** Boundary Value Analysis  

**Pre-conditions:**
- User is logged in with exactly 500 loyalty points
- Cart subtotal is $25.00

**Test Steps:**
1. Navigate to checkout page
2. Observe "Redeem Points" option
3. Enter 500 points
4. Click "Apply"

**Expected Result:**
- "Redeem Points" option is visible and enabled
- Discount of $5.00 is applied
- Points balance becomes 0

**Post-conditions:**
- 500 points deducted
- Order total updated

---

### TC-LR-020: Verify Boundary - Exactly $20.00 Cart Subtotal
**Requirement ID:** F-05  
**Priority:** P1 (Sanity)  
**Test Type:** Boundary Value Analysis  

**Pre-conditions:**
- User is logged in with 1,000 loyalty points
- Cart subtotal is exactly $20.00

**Test Steps:**
1. Navigate to checkout
2. Verify "Redeem Points" option is available
3. Enter 500 points
4. Click "Apply"

**Expected Result:**
- Points redemption is allowed
- Discount of $5.00 is applied
- Remaining balance is $15.00

**Post-conditions:**
- 500 points deducted

---

### TC-LR-021: Verify Points Expiration (12 Months)
**Requirement ID:** Business Rule 2  
**Priority:** P2 (Regression)  
**Test Type:** Edge Case  

**Pre-conditions:**
- User earned 1,000 points exactly 12 months ago
- User has 500 additional points earned 6 months ago
- Total balance shows 1,500 points

**Test Steps:**
1. System runs daily expiration batch job
2. Check user's loyalty points balance after expiration processing

**Expected Result:**
- 1,000 expired points are removed
- Remaining balance is 500 points
- User receives notification of points expiration

**Post-conditions:**
- User balance updated to 500 points

---

### TC-LR-022: Verify Concurrent Redemption Attempts
**Requirement ID:** F-04  
**Priority:** P2 (Regression)  
**Test Type:** Edge Case - Concurrency  

**Pre-conditions:**
- User is logged in with 1,000 loyalty points
- User opens two browser tabs with checkout page

**Test Steps:**
1. In Tab 1: Enter 800 points and click "Apply"
2. Simultaneously in Tab 2: Enter 800 points and click "Apply"
3. Observe system behavior

**Expected Result:**
- Only one redemption succeeds (800 points deducted)
- Second attempt shows error: "Insufficient points. You have 200 points available"
- System maintains data integrity

**Post-conditions:**
- Total points deducted = 800 (not 1,600)
- No negative balance

---

### TC-LR-023: Verify Redemption When Points Cover Full Order Amount
**Requirement ID:** F-06, Business Rule 1  
**Priority:** P1 (Sanity)  
**Test Type:** Edge Case  

**Pre-conditions:**
- User is logged in with 5,000 loyalty points
- Cart subtotal is $40.00
- Shipping is $5.00
- Tax is $3.00
- Total = $48.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 4,000 points (=$40.00)
4. Click "Apply"

**Expected Result:**
- Discount of $40.00 applied to subtotal
- Subtotal becomes $0.00
- Shipping ($5.00) and Tax ($3.00) still apply
- User must pay $8.00 via secondary payment method
- UI prompts for secondary payment

**Post-conditions:**
- 4,000 points deducted
- Order completed with $8.00 payment

---

## Traceability Matrix

| **Requirement ID** | **Requirement Description** | **Test Case IDs** |
|--------------------|-----------------------------|-------------------|
| F-01 | Eligibility: Redeem option for logged-in users with ≥500 points | TC-LR-001, TC-LR-009, TC-LR-010, TC-LR-019 |
| F-02 | Conversion Rate: 100 points = $1.00 | TC-LR-002, TC-LR-014, TC-LR-015, TC-LR-016, TC-LR-017 |
| F-03 | Maximum Redemption: 5,000 points per transaction | TC-LR-003, TC-LR-011 |
| F-04 | Balance Logic: Cannot redeem more than available | TC-LR-012, TC-LR-018, TC-LR-022 |
| F-05 | Cart Minimum: $20.00 subtotal required | TC-LR-006, TC-LR-013, TC-LR-020 |
| F-06 | Partial Payment: Prompt for secondary payment | TC-LR-004, TC-LR-023 |
| F-07 | Refund Policy: Points refunded within 24 hours | TC-LR-005 |
| Business Rule 1 | Points cannot pay shipping/taxes | TC-LR-007, TC-LR-023 |
| Business Rule 2 | Points expire after 12 months | TC-LR-021 |
| Business Rule 3 | No new points earned on redemption transactions | TC-LR-008 |

---

## Test Execution Summary

**Total Test Cases:** 23  
**Coverage:**
- Functional Requirements: 100% (F-01 through F-07)
- Business Rules: 100% (All 3 rules)
- Positive Scenarios: 8
- Negative Scenarios: 9
- Edge Cases: 6

**Recommended Test Priorities:**
1. **P0 (Smoke):** TC-LR-001, TC-LR-002, TC-LR-004, TC-LR-009, TC-LR-012 (5 cases)
2. **P1 (Sanity):** TC-LR-003, TC-LR-005, TC-LR-006, TC-LR-007, TC-LR-010, TC-LR-011, TC-LR-013, TC-LR-018, TC-LR-019, TC-LR-020, TC-LR-023 (11 cases)
3. **P2 (Regression):** TC-LR-008, TC-LR-014, TC-LR-015, TC-LR-016, TC-LR-017, TC-LR-021, TC-LR-022 (7 cases)

**Ambiguities Flagged for Clarification:**
1. **Decimal Points Handling:** Should the system accept decimal point values (e.g., 500.5 points) and round, or reject them entirely? (TC-LR-017)
2. **Expiration Notification:** What is the exact timing and method for notifying users of points expiration? (TC-LR-021)
3. **Refund Timing:** Is the 24-hour refund window a maximum or guaranteed timeframe? (TC-LR-005)
4. **UI Behavior:** Should the "Redeem Points" option be hidden or disabled when eligibility criteria are not met? (TC-LR-010, TC-LR-013)

---

**Document Prepared By:** Test Case Generator Agent  
**Review Status:** Pending Stakeholder Review  
**Next Steps:** Execute P0 smoke tests in staging environment
