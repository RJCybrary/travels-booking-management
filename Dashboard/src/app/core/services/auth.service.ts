import { Injectable, computed, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginResponse, UserSession } from '../models/api.models';

const SESSION_KEY = 'UserSession';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly sessionSignal = signal<UserSession | null>(this.readSession());
  readonly viewOwnerId = signal(localStorage.getItem('viewOwnerId') || '');

  readonly user = this.sessionSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.sessionSignal()?.user_id && !!this.sessionSignal()?.token);

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router
  ) {}

  login(userName: string, password: string): Observable<UserSession> {
    const body = new URLSearchParams();
    body.set('user_name', userName);
    body.set('password', password);

    const headers = new HttpHeaders({
      'Content-Type': 'application/x-www-form-urlencoded'
    });

    return this.http
      .post<LoginResponse>(`${environment.apiBaseUrl}?api=login`, body.toString(), { headers })
      .pipe(
        map((res) => {
          const payload = res?.Response;
          if (!payload || String(payload.Success) !== '1' || !payload.UserDetails) {
            throw new Error(payload?.Message || 'Login failed');
          }
          return payload.UserDetails;
        }),
        tap((user) => this.setSession(user))
      );
  }

  logout(): void {
    const token = this.token();
    if (token) {
      const headers = new HttpHeaders({
        Authorization: `Bearer ${token}`,
        'X-Auth-Token': token
      });
      this.http
        .post(`${environment.apiBaseUrl}?api=logout`, '', { headers })
        .subscribe({ error: () => undefined });
    }
    localStorage.removeItem(SESSION_KEY);
    localStorage.removeItem('viewOwnerId');
    this.viewOwnerId.set('');
    this.sessionSignal.set(null);
    this.router.navigate(['/login']);
  }

  getUserId(): string {
    return this.sessionSignal()?.user_id ?? '';
  }

  token(): string {
    return this.sessionSignal()?.token ?? '';
  }

  isSuperAdmin(): boolean {
    return this.sessionSignal()?.role === 'superadmin';
  }

  can(feature: string): boolean {
    const user = this.sessionSignal();
    if (!user) return false;
    if (user.role === 'superadmin') return true;
    const features = user.features ?? [];
    if (user.role === 'owner' && features.length === 0) {
      return ['bookings', 'payments', 'buses', 'customers', 'schedule', 'users'].includes(feature);
    }
    return features.includes(feature);
  }

  setViewOwner(id: string): void {
    this.viewOwnerId.set(id);
    localStorage.setItem('viewOwnerId', id);
  }

  landingPath(): string {
    if (this.isSuperAdmin()) return '/app/owners';
    if (this.can('bookings')) return '/app/home';
    if (this.can('buses')) return '/app/buses';
    if (this.can('customers')) return '/app/customers';
    if (this.can('users')) return '/app/users';
    if (this.can('schedule')) return '/app/monthly';
    return '/login';
  }

  private setSession(user: UserSession): void {
    localStorage.setItem(SESSION_KEY, JSON.stringify(user));
    this.sessionSignal.set(user);
  }

  private readSession(): UserSession | null {
    try {
      const raw = localStorage.getItem(SESSION_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw) as UserSession;
      return parsed?.user_id && parsed?.token ? parsed : null;
    } catch {
      return null;
    }
  }
}
