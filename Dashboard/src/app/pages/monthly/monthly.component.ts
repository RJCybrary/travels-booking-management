import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { Booking } from '../../core/models/api.models';

@Component({
  selector: 'app-monthly',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './monthly.component.html',
  styleUrl: './monthly.component.scss'
})
export class MonthlyComponent {
  readonly statuses = ['Pending', 'Confirmed', 'Other', 'Completed', 'Cancelled', 'Rejected'];
  readonly monthYear = signal(this.currentMonth());
  readonly status = signal('Confirmed');
  readonly grouped = signal<Record<string, Booking[]>>({});
  readonly busKeys = signal<string[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');

  constructor(private readonly api: ApiService) {}

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.api.getMonthlyBookings(this.monthYear(), this.status()).subscribe({
      next: (data) => {
        this.grouped.set(data);
        this.busKeys.set(Object.keys(data));
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load monthly data.');
        this.grouped.set({});
        this.busKeys.set([]);
      }
    });
  }

  share(): void {
    const keys = this.busKeys();
    if (!keys.length) {
      alert('No data to share.');
      return;
    }

    const lines: string[] = [
      `Sahu Shatabdi Travels — ${this.monthYear()} (${this.status()})`,
      ''
    ];

    for (const bus of keys) {
      lines.push(`Bus: ${bus}`);
      for (const b of this.grouped()[bus] || []) {
        lines.push(
          `  ${b.from_date} ${b.session_time} | ${b.from_address} → ${b.to_address} | ${b.CustomerName} | ${b.status}`
        );
      }
      lines.push('');
    }

    const text = lines.join('\n');
    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(text);
      alert('Monthly schedule copied.');
    } else {
      prompt('Copy monthly schedule:', text);
    }
  }

  private currentMonth(): string {
    const now = new Date();
    const m = String(now.getMonth() + 1).padStart(2, '0');
    return `${now.getFullYear()}-${m}`;
  }
}
