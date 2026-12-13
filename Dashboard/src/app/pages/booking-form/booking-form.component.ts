import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { Bus, PAYMENT_METHODS } from '../../core/models/api.models';

@Component({
  selector: 'app-booking-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './booking-form.component.html',
  styleUrl: './booking-form.component.scss'
})
export class BookingFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);
  readonly drivers = signal<any[]>([]);

  readonly paymentMethods = PAYMENT_METHODS;
  readonly buses = signal<Bus[]>([]);
  readonly busOptions = signal<string[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly isEdit = signal(false);
  private bookingRowId: string | null = null;

  readonly form = this.fb.nonNullable.group({
    from_date: ['', Validators.required],
    session: ['', Validators.required],
    from_city: ['', Validators.required],
    to_city: ['', Validators.required],
    bus_type: ['', Validators.required],
    kilometer: ['', Validators.required],
    total_amount: ['', Validators.required],
    advance_amount: ['0', Validators.required],
    selected_payment_method: ['Cash', Validators.required],
    customer_name: ['', Validators.required],
    mobile: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
    address: ['', Validators.required],
    notes: ['-'],
    driver_id: ['']
  });


  ngOnInit(): void {
    this.bookingRowId = this.route.snapshot.paramMap.get('id');
    this.isEdit.set(!!this.bookingRowId);
    this.loadBuses();
    if (this.auth.can('drivers')) {
      this.api.agencyGet('drivers').subscribe({
        next: (res) => this.drivers.set((res?.Response ?? res)?.Drivers ?? []),
        error: () => this.drivers.set([])
      });
    }
  }

  private loadBuses(): void {
    this.loading.set(true);
    this.api.getBuses().subscribe({
      next: (buses) => {
        this.buses.set(buses);
        this.busOptions.set(
          buses.map(
            (b) => `${b.bus_number} (${b.buscapacity}-${b.bustype})`
          )
        );
        this.loading.set(false);
        if (this.bookingRowId) {
          this.loadBooking(this.bookingRowId);
        }
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load buses.');
      }
    });
  }

  private loadBooking(id: string): void {
    this.api.getBookingDetails(id).subscribe({
      next: ({ booking, payments }) => {
        const paid = payments.reduce(
          (sum, p) => sum + Number(p.payment_received || 0),
          0
        );
        this.form.patchValue({
          from_date: booking.from_date,
          session: booking.session_time,
          from_city: booking.from_address,
          to_city: booking.to_address,
          bus_type: booking.bus_type?.trim() || '',
          kilometer: String(booking.total_running_distance ?? ''),
          total_amount: String(booking.asking_amount ?? ''),
          advance_amount: String(paid || 0),
          customer_name: booking.customername,
          mobile: booking.mobile_number,
          address: booking.address,
          notes: booking.other_remark || '-'
        });

        const options = this.busOptions();
        const match = options.find((o) => o.includes(booking.bus_type?.trim() || ''));
        if (match) {
          this.form.patchValue({ bus_type: match });
        } else if (booking.bus_type) {
          this.busOptions.set([booking.bus_type.trim(), ...options]);
          this.form.patchValue({ bus_type: booking.bus_type.trim() });
        }
      },
      error: (err) => this.error.set(err?.message || 'Failed to load booking')
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const selectedBus = this.buses().find((bus) => raw.bus_type.startsWith(bus.bus_number));
    const payload = {
      ...raw,
      bus_id: selectedBus?.id || '',
      notes: raw.notes?.trim() || '-',
      ...(this.isEdit() && this.bookingRowId
        ? { bookingNumber: this.bookingRowId }
        : {})
    };

    this.saving.set(true);
    this.error.set('');
    const request$ = this.isEdit()
      ? this.api.updateBooking(payload)
      : this.api.createBooking(payload);

    request$.subscribe({
      next: (res) => {
        this.saving.set(false);
        if (this.api.isSuccess(res)) {
          this.router.navigate(['/app/home']);
        } else {
          this.error.set(this.api.messageOf(res, 'Save failed'));
        }
      },
      error: () => {
        this.saving.set(false);
        this.error.set('Unable to save booking.');
      }
    });
  }
}
