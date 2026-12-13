import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';
import { FEATURES, StaffUser } from '../../core/models/api.models';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './users.component.html',
  styleUrl: './users.component.scss'
})
export class UsersComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  readonly users = signal<StaffUser[]>([]);
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly message = signal('');

  readonly featureOptions = signal(FEATURES.filter((item) => item.code !== 'users'));
  readonly selectedFeatures = signal<string[]>(
    FEATURES.filter((item) => item.code !== 'users').map((item) => item.code)
  );

  readonly form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    mobile: ['', [Validators.required, Validators.pattern(/^\d{10}$/)]],
    email: [''],
    gender: ['Male', Validators.required]
  });


  ngOnInit(): void {
    const allowed = FEATURES.filter((item) => this.auth.can(item.code));
    this.featureOptions.set(allowed);
    this.selectedFeatures.set(allowed.filter((item) => item.code !== 'users').map((item) => item.code));
    this.loadUsers();
  }

  loadUsers(): void {
    this.loading.set(true);
    this.api.getUsers().subscribe({
      next: (list) => {
        this.users.set(list);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Failed to load users.');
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
      .registerUser({
        name: raw.name,
        mobile: raw.mobile,
        email: raw.email || undefined,
        gender: raw.gender,
        features: this.selectedFeatures()
      })
      .subscribe({
        next: (res) => {
          this.saving.set(false);
          if (this.api.isSuccess(res)) {
            this.message.set(this.api.messageOf(res, 'User added'));
            this.form.reset({ name: '', mobile: '', email: '', gender: 'Male' });
            this.loadUsers();
          } else {
            this.error.set(this.api.messageOf(res, 'Failed to add user'));
          }
        },
        error: () => {
          this.saving.set(false);
          this.error.set('Failed to add user.');
        }
      });
  }

  toggleFeature(code: string): void {
    const current = this.selectedFeatures();
    if (current.includes(code)) {
      this.selectedFeatures.set(current.filter((item) => item !== code));
    } else {
      this.selectedFeatures.set([...current, code]);
    }
  }

  featureText(user: StaffUser): string {
    const raw = user['features'];
    const features = Array.isArray(raw) ? raw.map((item) => String(item)) : [];
    const role = typeof user['role'] === 'string' ? user['role'] : '';
    return features.length ? features.join(', ') : role;
  }

  deleteUser(user: StaffUser): void {
    if (!confirm(`Delete user ${user.name}?`)) return;
    this.api.deleteUser(String(user.userid)).subscribe({
      next: (res) => {
        if (this.api.isSuccess(res)) this.loadUsers();
        else alert(this.api.messageOf(res, 'Delete failed'));
      },
      error: () => alert('Delete failed')
    });
  }
}
