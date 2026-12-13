import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-owners',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './owners.component.html',
  styleUrl: '../users/users.component.scss'
})
export class OwnersComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);

  readonly owners = signal<any[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly message = signal('');
  readonly plans = signal<any[]>([]);
  readonly renewOwnerId = signal('');
  readonly payOwnerId = signal('');

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    city: [''],
    mobile: [''],
    owner_name: ['', Validators.required],
    owner_mobile: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
    email: [''],
    password: ['', Validators.required],
    plan_id: ['', Validators.required],
    starts_at: [''],
    ends_at: [''],
    amount: [''],
    status: ['active']
  });

  readonly renewForm = this.fb.nonNullable.group({
    plan_id: ['', Validators.required],
    starts_at: [''],
    ends_at: [''],
    amount: [''],
    status: ['active'],
    note: ['']
  });

  readonly payForm = this.fb.nonNullable.group({
    amount: ['', Validators.required],
    payment_method: ['Cash', Validators.required],
    payment_date: [''],
    reference_no: ['']
  });

  ngOnInit(): void {
    this.api.getPlans().subscribe({
      next: (list) => this.plans.set(list.filter((plan) => plan.activestatus === 'Y')),
      error: () => this.plans.set([])
    });
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.api.getOwnerSummary().subscribe({
      next: (list) => {
        this.owners.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load owners.');
      }
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.error.set('');
    this.message.set('');
    const raw = this.form.getRawValue();
    this.api.createOwner(raw).subscribe({
      next: (res) => {
        this.saving.set(false);
        if (this.api.isSuccess(res)) {
          this.message.set(this.api.messageOf(res, 'Owner created'));
          this.form.reset();
          this.load();
        } else {
          this.error.set(this.api.messageOf(res, 'Could not create owner'));
        }
      },
      error: () => {
        this.saving.set(false);
        this.error.set('Could not create owner');
      }
    });
  }

  startRenew(owner: any): void {
    this.renewOwnerId.set(String(owner.id));
    this.payOwnerId.set('');
    const sub = owner.subscription;
    this.renewForm.patchValue({
      plan_id: sub?.plan_id ? String(sub.plan_id) : '',
      starts_at: '',
      ends_at: '',
      amount: sub?.amount ? String(sub.amount) : '',
      status: 'active',
      note: ''
    });
  }

  saveRenew(): void {
    if (this.renewForm.invalid || !this.renewOwnerId()) {
      this.renewForm.markAllAsTouched();
      return;
    }
    const raw = this.renewForm.getRawValue();
    this.api
      .assignSubscription({
        owner_id: this.renewOwnerId(),
        plan_id: raw.plan_id,
        starts_at: raw.starts_at,
        ends_at: raw.ends_at,
        status: raw.status,
        amount: raw.amount,
        note: raw.note
      })
      .subscribe({
        next: (res) => {
          if (this.api.isSuccess(res)) {
            this.message.set(this.api.messageOf(res, 'Subscription saved'));
            this.renewOwnerId.set('');
            this.load();
          } else {
            this.error.set(this.api.messageOf(res, 'Could not save subscription'));
          }
        },
        error: () => this.error.set('Could not save subscription')
      });
  }

  renewHosting(owner: any): void {
    const subscriptionId = owner.subscription?.subscription_id;
    if (!subscriptionId) {
      this.error.set('Assign a plan before renewing hosting');
      return;
    }
    this.api.renewHosting(String(subscriptionId)).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) {
          this.message.set(this.api.messageOf(res, 'Hosting renewed'));
          this.load();
        } else {
          this.error.set(this.api.messageOf(res, 'Could not renew hosting'));
        }
      },
      error: () => this.error.set('Could not renew hosting')
    });
  }

  startPayment(owner: any): void {
    const subscriptionId = owner.subscription?.subscription_id;
    if (!subscriptionId) {
      this.error.set('Assign a subscription before recording a payment');
      return;
    }
    this.payOwnerId.set(String(subscriptionId));
    this.renewOwnerId.set('');
  }

  savePayment(): void {
    if (this.payForm.invalid || !this.payOwnerId()) {
      this.payForm.markAllAsTouched();
      return;
    }
    const raw = this.payForm.getRawValue();
    this.api
      .recordSubscriptionPayment({
        subscription_id: this.payOwnerId(),
        amount: raw.amount,
        payment_method: raw.payment_method,
        payment_date: raw.payment_date,
        reference_no: raw.reference_no
      })
      .subscribe({
        next: (res) => {
          if (this.api.isSuccess(res)) {
            this.message.set(this.api.messageOf(res, 'Payment recorded'));
            this.payOwnerId.set('');
            this.payForm.reset({ amount: '', payment_method: 'Cash', payment_date: '', reference_no: '' });
            this.load();
          } else {
            this.error.set(this.api.messageOf(res, 'Could not record payment'));
          }
        },
        error: () => this.error.set('Could not record payment')
      });
  }

  toggle(owner: any): void {
    const next = owner.activestatus === 'Y' ? 'N' : 'Y';
    this.api.setOwnerStatus(String(owner.id), next).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Could not update owner')
    });
  }
}
