import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { FEATURES } from '../../core/models/api.models';

@Component({
  selector: 'app-plans',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './plans.component.html',
  styleUrl: '../users/users.component.scss'
})
export class PlansComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);

  readonly featureOptions = FEATURES;
  readonly plans = signal<any[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly message = signal('');
  readonly editingId = signal('');
  readonly selectedFeatures = signal<string[]>(FEATURES.map((item) => item.code));

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    duration_days: ['30', Validators.required],
    price: ['0', Validators.required],
    max_buses: ['0', Validators.required],
    max_staff: ['0', Validators.required],
    max_bookings_month: ['0', Validators.required],
    license_type: ['lifetime'],
    hosting_fee: ['5000'],
    hosting_months: ['12'],
    whatsapp_messages_month: ['0']
  });
  readonly graceDays = signal('15');
  readonly whatsappPhone = signal('');
  readonly whatsappToken = signal('');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.api.getPlans().subscribe({
      next: (list) => {
        this.plans.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load plans.');
      }
    });
  }

  toggleFeature(code: string): void {
    const current = this.selectedFeatures();
    this.selectedFeatures.set(
      current.includes(code) ? current.filter((item) => item !== code) : [...current, code]
    );
  }

  edit(plan: any): void {
    this.editingId.set(String(plan.id));
    this.form.patchValue({
      name: plan.name,
      duration_days: String(plan.duration_days),
      price: String(plan.price),
      max_buses: String(plan.max_buses),
      max_staff: String(plan.max_staff),
      max_bookings_month: String(plan.max_bookings_month)
    });
    this.selectedFeatures.set(plan.features ?? []);
  }

  resetForm(): void {
    this.editingId.set('');
    this.form.reset({
      name: '',
      duration_days: '30',
      price: '0',
      max_buses: '0',
      max_staff: '0',
      max_bookings_month: '0'
    });
    this.selectedFeatures.set(FEATURES.map((item) => item.code));
  }

  submit(): void {
    if (this.form.invalid || this.selectedFeatures().length === 0) {
      this.form.markAllAsTouched();
      this.error.set(this.selectedFeatures().length === 0 ? 'Select at least one feature' : '');
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.message.set('');
    const raw = this.form.getRawValue();
    this.api
      .savePlan({
        ...(this.editingId() ? { id: this.editingId() } : {}),
        ...raw,
        features: this.selectedFeatures()
      })
      .subscribe({
        next: (res) => {
          this.saving.set(false);
          if (this.api.isSuccess(res)) {
            this.message.set(this.api.messageOf(res, 'Plan saved'));
            this.resetForm();
            this.load();
          } else {
            this.error.set(this.api.messageOf(res, 'Could not save plan'));
          }
        },
        error: () => {
          this.saving.set(false);
          this.error.set('Could not save plan');
        }
      });
  }

  toggle(plan: any): void {
    const next = plan.activestatus === 'Y' ? 'N' : 'Y';
    this.api.setPlanStatus(String(plan.id), next).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Could not update plan')
    });
  }
}
