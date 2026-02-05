# FX Payments Service

A production-ready Spring Boot application for handling international payment transactions with automated fee calculations.

## Architecture Overview

This application follows clean architecture principles with clear separation of concerns:

### Layer Structure

```
├── domain/           # Domain entities and enums
├── dto/              # Data Transfer Objects
├── repository/       # Data access layer
├── service/          # Business logic layer
│   └── fee/          # Fee calculation strategies
├── controller/       # REST API endpoints
├── config/           # Application configuration
├── validation/       # Custom validators
└── exception/        # Exception handling
```

## Key Features

### 1. **Domain-Driven Design**
- Immutable domain entities with validation
- Rich domain model with business logic
- Value objects for currency with metadata

### 2. **Strategy Pattern for Fee Calculation**
- Pluggable fee calculation strategies per currency
- Easy to extend with new currencies or fee rules
- Configuration-driven fee setup

### 3. **Comprehensive Validation**
- Bean validation with custom validators
- IBAN format validation
- Business rule validation in service layer
- Proper error messages and handling

### 4. **REST Best Practices**
- Proper HTTP status codes (201 Created, 404 Not Found, etc.)
- Response DTOs separate from entities
- IBAN masking in responses for security
- Versioned API (`/api/v1/payments`)

### 5. **Exception Handling**
- Global exception handler with `@RestControllerAdvice`
- Standardized error response format
- Detailed validation error messages
- Proper logging at all levels

### 6. **Database Optimizations**
- Indexed columns for performance
- Connection pooling with HikariCP
- Batch inserts/updates
- Query optimization

### 7. **Configuration Management**
- Profile-based configuration (dev, test, prod)
- Environment variable support
- Comprehensive logging configuration
- Actuator endpoints for monitoring

### 8. **Test Coverage**
- Unit tests for all layers
- Integration tests for controllers
- Mockito for mocking dependencies
- Edge case testing

## API Endpoints

### Create Payment
```http
POST /api/v1/payments
Content-Type: application/json

{
  "recipient": "John Doe",
  "iban": "GB82WEST12345698765432",
  "amount": 100.00,
  "currency": "USD",
  "description": "Payment description"
}
```

**Response (201 Created):**
```json
{
  "id": 1,
  "recipient": "John Doe",
  "iban": "****5432",
  "amount": 100.00,
  "currency": "USD",
  "fee": 5.00,
  "totalAmount": 105.00,
  "createdAt": "2026-02-04T10:30:00Z"
}
```

### Get Payment by ID
```http
GET /api/v1/payments/{id}
```

**Response (200 OK):**
```json
{
  "id": 1,
  "recipient": "John Doe",
  "iban": "****5432",
  "amount": 100.00,
  "currency": "USD",
  "fee": 5.00,
  "totalAmount": 105.00,
  "createdAt": "2026-02-04T10:30:00Z"
}
```

### Get Payment History
```http
GET /api/v1/payments
```

**Response (200 OK):**
```json
[
  {
    "id": 2,
    "recipient": "Jane Smith",
    "iban": "****7890",
    "amount": 200.00,
    "currency": "EUR",
    "fee": 0.00,
    "totalAmount": 200.00,
    "createdAt": "2026-02-04T11:00:00Z"
  },
  {
    "id": 1,
    "recipient": "John Doe",
    "iban": "****5432",
    "amount": 100.00,
    "currency": "USD",
    "fee": 5.00,
    "totalAmount": 105.00,
    "createdAt": "2026-02-04T10:30:00Z"
  }
]
```

### Health Check
```http
GET /api/v1/payments/health
```

## Fee Calculation Rules

### EUR (Euro)
- **Fee**: 0% (no fee)

### USD (US Dollar) & GBP (British Pound)
- **Fee**: 1% of transaction amount
- **Minimum**: $5.00 or £5.00

### Examples:
- $100 → Fee: $5.00 (minimum applies)
- $1000 → Fee: $10.00 (1%)
- €500 → Fee: €0.00 (zero fee)

## Running the Application

### Prerequisites
- Java 17 or higher
- PostgreSQL 12+ (for dev/prod)
- Maven 3.6+

### Development Mode
```bash
mvn spring-boot:run -Dspring.profiles.active=dev
```

### Test Mode
```bash
mvn test -Dspring.profiles.active=test
```

### Production Mode
```bash
export DB_URL=jdbc:postgresql://prod-db:5432/fxpayments
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export SERVER_PORT=8080

mvn spring-boot:run -Dspring.profiles.active=prod
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | Database connection URL | `jdbc:postgresql://localhost:5432/fxpayments` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `SERVER_PORT` | Application port | `8080` |

## Database Schema

```sql
CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    recipient VARCHAR(255) NOT NULL,
    iban VARCHAR(34) NOT NULL,
    amount NUMERIC(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    fee NUMERIC(19,4) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_created_at ON payments(created_at);
CREATE INDEX idx_currency ON payments(currency);
```

## Monitoring

The application exposes actuator endpoints:

- **Health**: `GET /actuator/health`
- **Info**: `GET /actuator/info`
- **Metrics**: `GET /actuator/metrics`

## Logging

Logs are written to:
- Console (STDOUT)
- File: `logs/fx-payments.log` (max 10MB, 30 days retention)

Log levels by profile:
- **dev**: DEBUG for application, INFO for Spring
- **test**: DEBUG for application
- **prod**: WARN for root, INFO for application

## Code Quality Features

### Design Patterns Used
1. **Strategy Pattern** - Fee calculation strategies
2. **Factory Pattern** - DTO to Entity conversion
3. **Repository Pattern** - Data access abstraction
4. **DTO Pattern** - API request/response separation

### SOLID Principles
- **Single Responsibility** - Each class has one reason to change
- **Open/Closed** - Easy to extend with new fee strategies
- **Liskov Substitution** - Fee strategies are interchangeable
- **Interface Segregation** - Focused interfaces
- **Dependency Inversion** - Depend on abstractions

### Clean Code Practices
- Meaningful names and documentation
- Small, focused methods
- Comprehensive error handling
- Immutability where possible
- Test coverage for all layers

## Future Enhancements

1. **Authentication & Authorization** - Add Spring Security
2. **Rate Limiting** - Prevent API abuse
3. **Caching** - Redis for frequently accessed data
4. **Async Processing** - Message queues for long-running operations
5. **Audit Trail** - Track all changes to payments
6. **Multi-tenancy** - Support multiple organizations
7. **Reporting** - Analytics and reporting endpoints
8. **Webhooks** - Notify external systems of events

## License

Copyright © 2026 FX Payments. All rights reserved.
