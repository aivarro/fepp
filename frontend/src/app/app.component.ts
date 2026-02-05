import { Component } from '@angular/core';
import { PaymentFormComponent } from './components/payment-form/payment-form.component';
import { PaymentHistoryComponent } from './components/payment-history/payment-history.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [PaymentFormComponent, PaymentHistoryComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'FX Payments Service';
}
