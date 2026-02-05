import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { PaymentService } from '../../services/payment.service';
import { Currency, CreatePaymentRequest } from '../../models/payment.model';

@Component({
  selector: 'app-payment-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './payment-form.component.html',
  styleUrls: ['./payment-form.component.css']
})
export class PaymentFormComponent {
  paymentForm: FormGroup;
  currencies = Object.values(Currency);
  isSubmitting = false;
  successMessage: string | null = null;
  errorMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private paymentService: PaymentService
  ) {
    this.paymentForm = this.fb.group({
      recipient: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(255)]],
      iban: ['', [Validators.required, Validators.pattern(/^[A-Za-z]{2}[0-9]{2}[A-Za-z0-9\s]+$/)]],
      amount: ['', [Validators.required, Validators.min(0.01), Validators.max(999999999)]],
      currency: [Currency.EUR, [Validators.required]],
      description: ['', [Validators.maxLength(500)]]
    });
  }

  get f() {
    return this.paymentForm.controls;
  }

  onSubmit(): void {
    if (this.paymentForm.invalid) {
      this.markFormGroupTouched(this.paymentForm);
      return;
    }

    this.isSubmitting = true;
    this.successMessage = null;
    this.errorMessage = null;

    const formValue = this.paymentForm.value;
    const request: CreatePaymentRequest = {
      recipient: formValue.recipient.trim(),
      iban: formValue.iban.replace(/\s/g, '').toUpperCase(),
      amount: parseFloat(formValue.amount),
      currency: formValue.currency,
      description: formValue.description?.trim() || undefined
    };

    this.paymentService.createPayment(request).subscribe({
      next: (response) => {
        this.successMessage = `Makse on edukalt teostatud! Summa: ${response.totalAmount.toFixed(2)} ${response.currency}`;
        this.paymentForm.reset({ currency: Currency.EUR });
        this.isSubmitting = false;

        setTimeout(() => {
          this.successMessage = null;
          window.dispatchEvent(new Event('paymentCreated'));
        }, 3000);
      },
      error: (error) => {
        this.errorMessage = error.message || 'Makse ebaõnnestus. Palun proovige uuesti.';
        this.isSubmitting = false;
      }
    });
  }

  formatIban(): void {
    const ibanControl = this.paymentForm.get('iban');
    if (ibanControl && ibanControl.value) {
      const formatted = ibanControl.value
        .replace(/\s/g, '')
        .toUpperCase()
        .match(/.{1,4}/g)
        ?.join(' ') || ibanControl.value;
      ibanControl.setValue(formatted, { emitEvent: false });
    }
  }

  private markFormGroupTouched(formGroup: FormGroup): void {
    Object.keys(formGroup.controls).forEach(key => {
      const control = formGroup.get(key);
      control?.markAsTouched();
    });
  }
}
