import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './customers.component.html',
  styleUrl: '../users/users.component.scss'
})
export class CustomersComponent implements OnInit {
  private readonly api = inject(ApiService);
  readonly auth = inject(AuthService);
  readonly customers = signal<any[]>([]);
  readonly history = signal<any[]>([]);
  readonly historyName = signal('');
  readonly loading = signal(false);
  readonly error = signal('');
  readonly search = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.api.getCustomers(this.search().trim()).subscribe({
      next: (list) => {
        this.customers.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load customers.');
      }
    });
  }

  openHistory(customer: any): void {
    if (!this.auth.can('customer_history')) {
      return;
    }
    this.historyName.set(customer.name);
    this.api.agencyGet('customerhistory', { customer_id: String(customer.id) }).subscribe({
      next: (res) => this.history.set((res?.Response ?? res)?.Trips ?? []),
      error: () => this.error.set('Could not load this customer history')
    });
  }
}
