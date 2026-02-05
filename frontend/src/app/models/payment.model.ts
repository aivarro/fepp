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

export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}
