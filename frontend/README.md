# FX Payments Frontend (Angular)

Angular frontend application for the FX Payments Service. This application provides a clean, modern interface for creating international payment transactions and viewing payment history.

## Technology Stack

- **Framework**: Angular 18.2
- **Language**: TypeScript 5.5
- **Build Tool**: Angular CLI
- **Styling**: CSS3
- **HTTP Client**: Angular HttpClient with RxJS

## Features

### Payment Form
- Reactive forms with comprehensive validation
- Real-time IBAN formatting
- Currency selection (EUR, USD, GBP)
- Amount validation
- Success/error feedback
- Auto-refresh payment history after creation

### Payment History
- Displays all payments in descending order
- Shows timestamp, recipient, amount, currency, and fees
- IBAN masking for security
- Responsive table design
- Color-coded currency badges

## Project Structure

```
frontend-angular/
├── src/
│   ├── app/
│   │   ├── components/
│   │   │   ├── payment-form/
│   │   │   │   ├── payment-form.component.ts
│   │   │   │   ├── payment-form.component.html
│   │   │   │   └── payment-form.component.css
│   │   │   └── payment-history/
│   │   │       ├── payment-history.component.ts
│   │   │       ├── payment-history.component.html
│   │   │       └── payment-history.component.css
│   │   ├── models/
│   │   │   └── payment.model.ts
│   │   ├── services/
│   │   │   └── payment.service.ts
│   │   ├── app.component.ts
│   │   ├── app.component.html
│   │   ├── app.component.css
│   │   └── app.config.ts
│   ├── main.ts
│   ├── index.html
│   └── styles.css
├── package.json
├── tsconfig.json
├── tsconfig.app.json
└── angular.json
```

## Prerequisites

- Node.js 18+ and npm
- Backend API running on `http://localhost:8080`

## Installation

1. Navigate to the frontend directory:
```bash
cd frontend-angular
```

2. Install dependencies:
```bash
npm install
```

3. Verify the API URL in the service file (default is `http://localhost:8080/api/v1/payments`)

## Running the Application

### Development Server

Start the development server:
```bash
npm start
```

The application will be available at `http://localhost:4200`

The app will automatically reload when you make changes to the source files.

### Build for Production

Build the project:
```bash
npm run build
```

The build artifacts will be stored in the `dist/` directory.

### Production Preview

To preview the production build locally:
```bash
# After building
npx http-server dist/fx-payments-frontend/browser -p 4200
```

## Form Validation Rules

### Recipient Name
- Required field
- Minimum 2 characters
- Maximum 255 characters

### IBAN
- Required field
- Must match pattern: 2 letters (country code) + 2 digits + alphanumeric characters
- Auto-formatted with spaces every 4 characters
- Example: `GB82 WEST 1234 5698 7654 32`

### Amount
- Required field
- Must be greater than 0.01
- Maximum 999,999,999
- Supports up to 2 decimal places

### Currency
- Required field (defaults to EUR)
- Options: EUR, USD, GBP

### Description
- Optional field
- Maximum 500 characters

## Component Architecture

### PaymentFormComponent
Handles payment creation with reactive forms:
- Form validation and error display
- IBAN formatting on blur
- API communication via PaymentService
- Success/error message display
- Auto-reset after successful submission

### PaymentHistoryComponent
Displays payment history:
- Loads payments on component initialization
- Auto-refreshes when new payment is created
- Date formatting for Estonian locale
- IBAN masking (shows only last 4 digits)
- Currency-specific styling

### PaymentService
Handles all API communication:
- HTTP requests using Angular HttpClient
- RxJS observables for async operations
- Comprehensive error handling
- Type-safe request/response handling

## TypeScript Types

All payment data structures are strongly typed in `payment.model.ts`:

```typescript
export enum Currency {
  EUR = 'EUR',
  USD = 'USD',
  GBP = 'GBP'
}

export interface CreatePaymentRequest {
  recipient: string;
  iban: string;
  amount: number;
  currency: Currency;
  description?: string;
}

export interface PaymentResponse {
  id: number;
  recipient: string;
  iban: string;
  amount: number;
  currency: Currency;
  fee: number;
  totalAmount: number;
  createdAt: string;
  description?: string;
}
```

## Styling

The application uses custom CSS with:
- Modern gradient backgrounds
- Card-based layout
- Responsive design (mobile-friendly)
- Color-coded currency badges
- Form validation styling
- Hover effects and transitions

Color scheme:
- Primary gradient: Purple (#667eea) to Dark Purple (#764ba2)
- Success messages: Green
- Error messages: Red
- Currency badges: Blue (EUR), Green (USD), Yellow (GBP)

## API Integration

The frontend communicates with the backend API at `http://localhost:8080/api/v1/payments`

### Endpoints Used

**POST /api/v1/payments** - Create new payment
- Request body: `CreatePaymentRequest`
- Response: `PaymentResponse` (201 Created)

**GET /api/v1/payments** - Get all payments
- Response: `PaymentResponse[]` (200 OK)

### Error Handling

The PaymentService handles various error scenarios:
- Network errors (backend not running)
- Validation errors from backend
- Server errors (500, etc.)
- Proper error messages displayed to user

## Development Notes

### Standalone Components
This app uses Angular standalone components (no NgModule required):
- Simpler architecture
- Better tree-shaking
- Explicit imports
- Modern Angular best practices

### Reactive Forms
Uses Angular Reactive Forms for better:
- Type safety
- Testability
- Validation control
- Form state management

### RxJS Integration
Uses RxJS observables for:
- HTTP requests
- Error handling with catchError
- Async data streams

## Browser Support

- Chrome (latest)
- Firefox (latest)
- Safari (latest)
- Edge (latest)

## Troubleshooting

### Application won't start
```bash
# Clear node_modules and reinstall
rm -rf node_modules
npm install
```

### Can't connect to backend
1. Ensure backend is running: `http://localhost:8080/api/v1/payments/health`
2. Check CORS configuration in backend
3. Verify API URL in `payment.service.ts`

### Form validation not working
- Ensure all required fields are filled
- Check IBAN format (must start with 2 letters + 2 numbers)
- Amount must be greater than 0

### Payments not showing in history
- Check browser console for errors
- Verify backend /api/v1/payments endpoint is accessible
- Check network tab for API responses

## Production Deployment

### Build Optimization
The production build includes:
- Ahead-of-Time (AOT) compilation
- Tree shaking for smaller bundle size
- Minification and uglification
- Source maps for debugging

### Environment Configuration
To change the API URL for production:

1. Update `src/app/services/payment.service.ts`:
```typescript
private apiUrl = 'https://your-production-api.com/api/v1/payments';
```

2. Or use Angular environments (if configured):
```typescript
import { environment } from '../environments/environment';
private apiUrl = environment.apiUrl;
```

### Hosting
The built application can be hosted on:
- Netlify
- Vercel
- AWS S3 + CloudFront
- Azure Static Web Apps
- Any static file hosting service

## License

Copyright © 2026 FX Payments. All rights reserved.
