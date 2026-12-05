import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { BUS_TYPES, Bus } from '../../core/models/api.models';

@Component({
  selector: 'app-buses',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './buses.component.html',
  styleUrl: './buses.component.scss'
})
export class BusesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  readonly busTypes = BUS_TYPES;
  readonly buses = signal<Bus[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly message = signal('');

  readonly form = this.fb.nonNullable.group({
    bus_name: ['', Validators.required],
    bus_number: ['', Validators.required],
    bus_type: ['Sleeper AC', Validators.required],
    bus_capacity: ['', Validators.required]
  });


  ngOnInit(): void {
    this.loadBuses();
  }

  loadBuses(): void {
    this.loading.set(true);
    this.api.getBuses().subscribe({
      next: (list) => {
        this.buses.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load buses.');
      }
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.message.set('');
    this.error.set('');
    const raw = this.form.getRawValue();

    this.api
      .addBus({
        ...raw,
        added_by: this.auth.getUserId()
      })
      .subscribe({
        next: (res) => {
          this.saving.set(false);
          if (this.api.isSuccess(res)) {
            this.message.set(this.api.messageOf(res, 'Bus added'));
            this.form.reset({
              bus_name: '',
              bus_number: '',
              bus_type: 'Sleeper AC',
              bus_capacity: ''
            });
            this.loadBuses();
          } else {
            this.error.set(this.api.messageOf(res, 'Failed to add bus'));
          }
        },
        error: () => {
          this.saving.set(false);
          this.error.set('Failed to add bus.');
        }
      });
  }

  deleteBus(bus: Bus): void {
    if (!confirm(`Delete bus ${bus.bus_number}?`)) return;
    this.api.deleteBus(bus.id).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) this.loadBuses();
        else alert(this.api.messageOf(res, 'Delete failed'));
      },
      error: () => alert('Delete failed')
    });
  }
}
