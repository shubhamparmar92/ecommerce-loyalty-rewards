# E-Commerce Loyalty Rewards Service

## Overview
Spring Boot REST API for the Smart Loyalty Point Redemption feature in an e-commerce checkout process.

## Features
- ✅ User eligibility verification for point redemption
- ✅ Real-time point-to-currency conversion (100 points = $1 USD)
- ✅ Cart minimum validation ($20 subtotal requirement)
- ✅ Partial payment processing with multiple payment methods
- ✅ Automated point refund on order cancellation
- ✅ Business rule enforcement (expiration, exclusions)
- ✅ Comprehensive test coverage (23 test cases)

## Technology Stack
- **Java**: 17
- **Spring Boot**: 3.2.1
- **Database**: H2 (In-Memory)
- **Security**: Spring Security (JWT)
- **API Documentation**: SpringDoc OpenAPI 3 (Swagger UI)
- **Build Tool**: Maven

## Business Rules
- **Conversion Rate**: 100 points = $1.00 USD
- **Minimum Balance**: 500 points required to redeem
- **Maximum Redemption**: 5,000 points ($50.00) per transaction
- **Cart Minimum**: $20.00 subtotal (before taxes/shipping)
- **Point Expiration**: 12 months after earning
- **Refund SLA**: Within 24 hours of order cancellation
- **Exclusions**: Points cannot pay for shipping or taxes
- **No Earning on Redemption**: Users don't earn points when redeeming

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Access Points

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs
- **H2 Console**: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:loyaltydb`
  - Username: `sa`
  - Password: (leave empty)

## API Endpoints

### Eligibility Management
- `GET /api/v1/users/{userId}/loyalty/eligibility` - Check user eligibility

### Points & Conversion
- `GET /api/v1/users/{userId}/loyalty/balance` - Get point balance
- `POST /api/v1/loyalty/convert` - Convert points to currency
- `GET /api/v1/users/{userId}/loyalty/transactions` - Get transaction history

### Cart Validation
- `POST /api/v1/carts/{cartId}/validate-minimum` - Validate cart minimum

### Point Redemption
- `POST /api/v1/orders/{orderId}/redeem-points` - Apply loyalty points to order

### Partial Payments
- `POST /api/v1/orders/{orderId}/payments/partial` - Process remaining balance

### Refunds & Cancellation
- `POST /api/v1/orders/{orderId}/cancel` - Cancel order and refund points
- `GET /api/v1/users/{userId}/loyalty/refunds` - Get refund history

### Business Rules
- `GET /api/v1/loyalty/business-rules` - Get current business rules

## Sample Data

The application comes pre-loaded with sample data:

### Users
- **John Doe** (`a1b2c3d4-e5f6-7890-abcd-ef1234567890`): 2,500 points
- **Jane Smith** (`b2c3d4e5-f6a7-8901-bcde-f12345678901`): 1,500 points
- **Bob Wilson** (`c3d4e5f6-a7b8-9012-cdef-123456789012`): 450 points (ineligible)
- **Alice Brown** (`d4e5f6a7-b8c9-0123-def1-234567890123`): 8,000 points

## Testing

### Run Unit Tests
```bash
mvn test
```

### Test Coverage
The project includes comprehensive test coverage:
- **Service Layer Tests**: 15+ test cases covering all business logic
- **Controller Layer Tests**: 10+ integration tests
- **Total Coverage**: Maps to all 23 test cases from the Test Case Document

### Key Test Scenarios
- TC-LR-001: Eligibility check for users with ≥500 points
- TC-LR-002: Points to dollar conversion (100 points = $1)
- TC-LR-003: Maximum redemption limit (5,000 points)
- TC-LR-004: Partial payment flow
- TC-LR-005: Point refund on order cancellation
- TC-LR-006: Cart minimum validation ($20)
- TC-LR-007: Points cannot pay for shipping/taxes
- And 16 more edge cases and negative scenarios

## Project Structure

```
src/
├── main/
│   ├── java/com/ecommerce/loyalty/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── exception/       # Custom exceptions
│   │   ├── model/           # JPA entities
│   │   ├── repository/      # Data repositories
│   │   ├── security/        # Security configuration
│   │   └── service/         # Business logic
│   └── resources/
│       ├── application.properties
│       └── data.sql         # Sample data
└── test/
    └── java/com/ecommerce/loyalty/
        ├── controller/      # Controller tests
        └── service/         # Service tests
```

## Error Handling

The API uses standard HTTP status codes and returns structured error responses:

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

### Error Codes
- `INSUFFICIENT_POINTS` - User doesn't have enough points
- `CART_BELOW_MINIMUM` - Cart subtotal below $20.00
- `EXCEEDS_MAXIMUM` - Redemption exceeds 5,000 point limit
- `PAYMENT_DECLINED` - Payment method declined
- `ORDER_ALREADY_SHIPPED` - Cannot cancel shipped order
- `NOT_FOUND` - Resource not found
- `INVALID_REQUEST` - Invalid request parameters

## Example API Calls

### Check Eligibility
```bash
curl -X GET http://localhost:8080/api/v1/users/a1b2c3d4-e5f6-7890-abcd-ef1234567890/loyalty/eligibility
```

### Convert Points
```bash
curl -X POST http://localhost:8080/api/v1/loyalty/convert \
  -H "Content-Type: application/json" \
  -d '{
    "points": 2500,
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
  }'
```

### Redeem Points
```bash
curl -X POST http://localhost:8080/api/v1/orders/{orderId}/redeem-points \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "pointsToRedeem": 2000
  }'
```

## Development Notes

### Database Auto-DDL
The application uses `spring.jpa.hibernate.ddl-auto=create` to automatically create database tables from `@Entity` classes on startup.

### Sample Data Loading
Sample data is loaded via `src/main/resources/data.sql` after schema creation.

### Security
For development/demo purposes, security is configured to permit all requests. In production:
- Enable JWT authentication
- Configure proper CORS policies
- Use HTTPS
- Implement rate limiting

## Traceability

This implementation provides complete traceability:
- **OpenAPI Spec** → API endpoints
- **Test Cases** → Unit/Integration tests
- **JIRA Stories** → Business logic
- **BRD Requirements** → Service methods

## Next Steps

1. **Integration**: Connect to real payment gateway (Stripe, PayPal)
2. **Authentication**: Implement JWT token validation
3. **Monitoring**: Add application metrics and logging
4. **Deployment**: Deploy to cloud platform (AWS, Azure, GCP)
5. **CI/CD**: Set up automated build and deployment pipeline

## License
Proprietary - E-Commerce Platform

## Support
For issues or questions, contact: api-support@ecommerce.example.com