import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { BOOKING_STATUSES, Booking, BookingStatus } from '../../core/models/api.models';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss'
})
export class HomeComponent implements OnInit {
  readonly tabs: Array<{ label: string; status: string }> = [
    { label: 'Enquiry', status: 'Pending' },
    { label: 'Confirmed', status: 'Confirmed' },
    { label: 'Other', status: 'Other' }
  ];

  readonly statuses = BOOKING_STATUSES;
  readonly activeTab = signal('Pending');
  readonly bookings = signal<Booking[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly search = signal('');
  readonly totals = signal<any>(null);
  readonly analytics = signal<any>(null);
  private readonly auth = inject(AuthService);

  constructor(private readonly api: ApiService) {}

  ngOnInit(): void {
    if (this.auth.isSuperAdmin()) {
      this.api.getOwnerBoard().subscribe({
        next: (board) => this.totals.set(board.totals),
        error: () => this.totals.set(null)
      });
    }
    if (this.auth.can('analytics')) {
      this.api.agencyGet('analytics').subscribe({
        next: (res) => this.analytics.set(res?.Response ?? null),
        error: () => this.analytics.set(null)
      });
    }
    this.loadBookings();
  }

  selectTab(status: string): void {
    this.activeTab.set(status);
    this.loadBookings();
  }

  loadBookings(): void {
    this.loading.set(true);
    this.error.set('');
    this.api.getLatestBookings(this.activeTab()).subscribe({
      next: (list) => {
        this.bookings.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load bookings.');
        this.bookings.set([]);
      }
    });
  }

  filteredBookings(): Booking[] {
    const q = this.search().trim().toLowerCase();
    if (!q) return this.bookings();
    return this.bookings().filter((b) =>
      [b.BookingID, b.CustomerName, b.Mobile, b.from_address, b.to_address, b.bus_type]
        .join(' ')
        .toLowerCase()
        .includes(q)
    );
  }

  summaryCount(status: BookingStatus | 'Other'): number {
    if (status === 'Other') {
      return this.bookings().filter(
        (b) => b.status !== 'Pending' && b.status !== 'Confirmed'
      ).length;
    }
    return this.bookings().filter((b) => b.status === status).length;
  }

  onStatusChange(booking: Booking, status: string): void {
    if (!status || status === booking.status) return;
    this.api.updateBookingStatus(booking.BookingID, status).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) {
          this.loadBookings();
        } else {
          alert(this.api.messageOf(res, 'Could not update status'));
        }
      },
      error: () => alert('Could not update status')
    });
  }
}
