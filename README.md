# FX Payments Service

Full-stack application for international payment transactions with automated fee calculations.

## Tech Stack

**Backend:** Kotlin + Spring Boot + PostgreSQL  
**Frontend:** Angular + TypeScript

## Quick Start

### Backend
```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=dev'
```
Backend runs at http://localhost:8080 (uses H2 in-memory database in dev mode)

### Frontend
```bash
cd frontend
npm install
npm start
```
Frontend runs at http://localhost:4200

## Fee Calculation

- **EUR**: 0% (no fee)
- **USD/GBP**: 1% with minimum $5.00/£5.00

Examples:
- £100 → Fee: £5.00 → Total: £105.00
- £1000 → Fee: £10.00 → Total: £1010.00
- €500 → Fee: €0.00 → Total: €500.00

## API Endpoints

### Create Payment
```bash
POST /api/v1/payments
{
  "recipient": "John Doe",
  "iban": "GB82WEST12345698765432",
  "amount": 100.00,
  "currency": "USD",
  "description": "Payment description"
}
```

### Get Payments
```bash
GET /api/v1/payments           # All payments
GET /api/v1/payments/{id}      # Single payment
GET /api/v1/payments/health    # Health check
```

### Frontend
```bash
npm run build
# Deploy dist/fx-payments-frontend/browser/ to your hosting service
```

## Testing
```bash
./gradlew test          # Backend tests
npm test                # Frontend tests (in frontend directory)
```
