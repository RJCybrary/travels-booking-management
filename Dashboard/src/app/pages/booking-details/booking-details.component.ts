import { Component, OnInit, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import {
  BOOKING_STATUSES,
  BookingDetails,
  PAYMENT_METHODS,
  PaymentDetail
} from '../../core/models/api.models';

@Component({
  selector: 'app-booking-details',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './booking-details.component.html',
  styleUrl: './booking-details.component.scss'
})
export class BookingDetailsComponent implements OnInit {
  readonly statuses = BOOKING_STATUSES;
  readonly paymentMethods = PAYMENT_METHODS;

  readonly booking = signal<BookingDetails | null>(null);
  readonly payments = signal<PaymentDetail[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly selectedStatus = signal('Pending');
  readonly paymentAmount = signal('');
  readonly paymentMethod = signal('Cash');
  readonly showPayment = signal(false);

  readonly totalPaid = computed(() =>
    this.payments().reduce((sum, p) => sum + Number(p.payment_received || 0), 0)
  );

  readonly balance = computed(() => {
    const total = Number(this.booking()?.asking_amount || 0);
    return total - this.totalPaid();
  });

  private rowId = '';

  constructor(
    private readonly api: ApiService,
    private readonly route: ActivatedRoute,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.rowId = this.route.snapshot.paramMap.get('id') || '';
    this.reload();
  }

  reload(): void {
    if (!this.rowId) {
      this.error.set('Missing booking id');
      this.loading.set(false);
      return;
    }

    this.loading.set(true);
    this.api.getBookingDetails(this.rowId).subscribe({
      next: ({ booking, payments }) => {
        this.booking.set(booking);
        this.payments.set(payments);
        this.selectedStatus.set(booking.status);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.message || 'Failed to load booking');
      }
    });
  }

  updateStatus(): void {
    const booking = this.booking();
    if (!booking) return;
    this.api.updateBookingStatus(booking.booking_id, this.selectedStatus()).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) this.reload();
        else alert(this.api.messageOf(res, 'Status update failed'));
      },
      error: () => alert('Status update failed')
    });
  }

  submitPayment(): void {
    const booking = this.booking();
    const amount = this.paymentAmount().trim();
    if (!booking || !amount) return;

    this.api.updatePayment(booking.booking_id, amount, this.paymentMethod()).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) {
          this.showPayment.set(false);
          this.paymentAmount.set('');
          this.reload();
        } else {
          alert(this.api.messageOf(res, 'Payment update failed'));
        }
      },
      error: () => alert('Payment update failed')
    });
  }

  deleteBooking(): void {
    if (!confirm('Soft-delete this booking?')) return;
    this.api.deleteBooking(this.rowId).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) this.router.navigate(['/app/home']);
        else alert(this.api.messageOf(res, 'Delete failed'));
      },
      error: () => alert('Delete failed')
    });
  }

  shareText(): void {
    const b = this.booking();
    if (!b) return;
    const text = [
      'TWU TravelDesk',
      `Booking: ${b.booking_id}`,
      `Route: ${b.from_address} → ${b.to_address}`,
      `Date: ${b.from_date} ${b.session_time}`,
      `Bus: ${b.bus_type}`,
      `Customer: ${b.customername} (${b.mobile_number})`,
      `Amount: ₹${b.asking_amount}`,
      `Paid: ₹${this.totalPaid()}`,
      `Balance: ₹${this.balance()}`,
      `Status: ${b.status}`,
      `Booked by: ${b.username}`,
      `Notes: ${b.other_remark || '-'}`
    ].join('\n');

    if (navigator.clipboard?.writeText) {
      navigator.clipboard.writeText(text);
      alert('Booking details copied.');
    } else {
      prompt('Copy booking details:', text);
    }
  }
}
