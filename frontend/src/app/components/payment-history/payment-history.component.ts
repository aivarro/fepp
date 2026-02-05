import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { PaymentService } from '../../services/payment.service';
import { PaymentResponse } from '../../models/payment.model';

@Component({
  selector: 'app-payment-history',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './payment-history.component.html',
  styleUrls: ['./payment-history.component.css']
})
export class PaymentHistoryComponent implements OnInit {
  payments: PaymentResponse[] = [];
  isLoading = true;
  errorMessage: string | null = null;

  constructor(private paymentService: PaymentService) {}

  ngOnInit(): void {
    this.loadPayments();

    window.addEventListener('paymentCreated', () => {
      this.loadPayments();
    });
  }

  loadPayments(): void {
    this.isLoading = true;
    this.errorMessage = null;

    this.paymentService.getAllPayments().subscribe({
      next: (payments) => {
        this.payments = payments;
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = error.message || 'Maksete ajaloo laadimine ebaõnnestus.';
        this.isLoading = false;
      }
    });
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleString('et-EE', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  formatAmount(amount: number): string {
    return amount.toFixed(2);
  }

  getCurrencyClass(currency: string): string {
    return `currency-badge currency-${currency.toLowerCase()}`;
  }

  maskIban(iban: string): string {
    if (iban.length <= 4) {
      return iban;
    }
    return '****' + iban.slice(-4);
  }
}
