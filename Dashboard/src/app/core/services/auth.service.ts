import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginResponse, UserSession } from '../models/api.models';

const SESSION_KEY = 'UserSession';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly sessionSignal = signal<UserSession | null>(this.readSession());

  readonly user = this.sessionSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.sessionSignal()?.user_id);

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
    localStorage.removeItem(SESSION_KEY);
    this.sessionSignal.set(null);
    this.router.navigate(['/login']);
  }

  getUserId(): string {
    return this.sessionSignal()?.user_id ?? '';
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
      return parsed?.user_id ? parsed : null;
    } catch {
      return null;
    }
  }
}
