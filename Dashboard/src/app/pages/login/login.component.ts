import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Title } from '@angular/platform-browser';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss'
})
export class LoginComponent {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly error = signal('');
  readonly showPassword = signal(false);

  readonly form = this.fb.nonNullable.group({
    user_name: ['', Validators.required],
    password: ['', Validators.required]
  });

  constructor() {
    inject(Title).setTitle('TWU TravelDesk | Login');
  }

  invalid(controlName: 'user_name' | 'password'): boolean {
    const control = this.form.controls[controlName];
    return control.invalid && control.touched;
  }


  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.error.set('');
    const { user_name, password } = this.form.getRawValue();

    this.auth.login(user_name.trim(), password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigateByUrl(this.auth.landingPath());
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err?.message || 'Unable to login. Check credentials.');
      }
    });
  }
}
