import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';
import {
  Booking,
  BookingDetails,
  BookingPayload,
  Bus,
  PaymentDetail,
  StaffUser
} from '../models/api.models';

const formHeaders = new HttpHeaders({
  'Content-Type': 'application/x-www-form-urlencoded'
});

const jsonHeaders = new HttpHeaders({
  'Content-Type': 'application/json'
});

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = environment.apiBaseUrl;

  constructor(
    private readonly http: HttpClient,
    private readonly auth: AuthService
  ) {}

  private applyOwner(body: URLSearchParams): URLSearchParams {
    const id = this.auth.viewOwnerId();
    if (this.auth.isSuperAdmin() && id) {
      body.set('filter_owner_id', id);
    }
    return body;
  }

  private applyOwnerJson<T extends object>(data: T): T & { filter_owner_id?: string } {
    const id = this.auth.viewOwnerId();
    if (this.auth.isSuperAdmin() && id) {
      return { ...data, filter_owner_id: id };
    }
    return data;
  }

  private applyOwnerParams(params: HttpParams): HttpParams {
    const id = this.auth.viewOwnerId();
    if (this.auth.isSuperAdmin() && id) {
      return params.set('filter_owner_id', id);
    }
    return params;
  }

  getLatestBookings(status: string): Observable<Booking[]> {
    const body = new URLSearchParams();
    body.set('status', status);
    this.applyOwner(body);

    return this.http
      .post<any>(`${this.base}?api=latestbooking`, body.toString(), { headers: formHeaders })
      .pipe(
        map((res) => {
          const payload = res?.Response ?? res;
          if (String(payload?.Success) === '1') {
            return (payload.LatestBookings ?? []) as Booking[];
          }
          return [];
        })
      );
  }

  getBookingDetails(bookingRowId: string): Observable<{
    booking: BookingDetails;
    payments: PaymentDetail[];
  }> {
    const params = this.applyOwnerParams(new HttpParams().set('booking_id', bookingRowId));
    return this.http.get<any>(`${this.base}?api=getdetailsbyid`, { params }).pipe(
      map((res) => {
        const payload = res?.Response ?? res;
        if (String(payload?.Success) !== '1' || !payload?.BookingDetails) {
          throw new Error(payload?.Message || 'Booking not found');
        }
        return {
          booking: payload.BookingDetails as BookingDetails,
          payments: (payload.PaymentDetails ?? []) as PaymentDetail[]
        };
      })
    );
  }

  createBooking(payload: BookingPayload): Observable<any> {
    return this.http.post<any>(`${this.base}?api=newbooking`, this.applyOwnerJson(payload), { headers: jsonHeaders });
  }

  updateBooking(payload: BookingPayload): Observable<any> {
    return this.http.post<any>(`${this.base}?api=updatebooking`, this.applyOwnerJson(payload), { headers: jsonHeaders });
  }

  updateBookingStatus(bookingCode: string, status: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('booking_id', bookingCode);
    body.set('status', status);
    this.applyOwner(body);
    return this.http.post<any>(`${this.base}?api=updateStatus`, body.toString(), {
      headers: formHeaders
    });
  }

  deleteBooking(id: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('deleteStatus', 'Y');
    this.applyOwner(body);
    return this.http.post<any>(`${this.base}?api=deletebooking`, body.toString(), {
      headers: formHeaders
    });
  }

  updatePayment(bookingCode: string, amount: string, method: string): Observable<any> {
    return this.http.post<any>(
      `${this.base}?api=updatepayment`,
      this.applyOwnerJson({
        booking_id: bookingCode,
        advance_amount: amount,
        payment_method: method
      }),
      { headers: jsonHeaders }
    );
  }

  getBuses(): Observable<Bus[]> {
    const body = new URLSearchParams();
    this.applyOwner(body);
    return this.http.post<any>(`${this.base}?api=getbuslist`, body.toString(), { headers: formHeaders }).pipe(
      map((res) => {
        const payload = res?.Response ?? res;
        if (String(payload?.Success) === '1') {
          return (payload.BusList ?? []) as Bus[];
        }
        return [];
      })
    );
  }

  addBus(data: {
    bus_name: string;
    bus_number: string;
    bus_type: string;
    bus_capacity: string;
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=addbus`, this.applyOwnerJson(data), { headers: jsonHeaders });
  }

  deleteBus(id: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('deleteStatus', 'Y');
    this.applyOwner(body);
    return this.http.post<any>(`${this.base}?api=deletebus`, body.toString(), {
      headers: formHeaders
    });
  }

  getUsers(): Observable<StaffUser[]> {
    const body = new URLSearchParams();
    this.applyOwner(body);
    return this.http.post<any>(`${this.base}?api=getuserlist`, body.toString(), { headers: formHeaders }).pipe(
      map((res) => {
        const payload = res?.Response ?? res;
        if (String(payload?.Success) === '1') {
          return (payload.UserList ?? []) as StaffUser[];
        }
        return [];
      })
    );
  }

  registerUser(data: {
    name: string;
    mobile: string;
    email?: string;
    gender: string;
    features: string[];
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=register`, this.applyOwnerJson(data), { headers: jsonHeaders });
  }

  deleteUser(id: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('deleteStatus', 'Y');
    this.applyOwner(body);
    return this.http.post<any>(`${this.base}?api=deleteuser`, body.toString(), {
      headers: formHeaders
    });
  }

  getMonthlyBookings(
    monthYear: string,
    status: string
  ): Observable<Record<string, Booking[]>> {
    const params = this.applyOwnerParams(
      new HttpParams().set('month_year', monthYear).set('status', status)
    );

    return this.http.get<any>(`${this.base}?api=sharemonthdata`, { params }).pipe(
      map((res) => {
        const payload = res?.Response ?? res;
        if (String(payload?.Success) === '1') {
          return (payload.Bookings ?? {}) as Record<string, Booking[]>;
        }
        return {};
      })
    );
  }

  getOwnerBoard(): Observable<{ owners: any[]; totals: any }> {
    return this.http.get<any>(`${this.base}?api=ownersummary`).pipe(
      map((res) => ({
        owners: (res?.Response?.Owners ?? []) as any[],
        totals: res?.Response?.Totals ?? { active: 0, expiring: 0, expired: 0, collected_month: 0 }
      }))
    );
  }

  getPlans(): Observable<any[]> {
    return this.http.get<any>(`${this.base}?api=plans`).pipe(
      map((res) => (res?.Response?.Plans ?? []) as any[])
    );
  }

  savePlan(data: {
    id?: string;
    name: string;
    duration_days: string;
    price: string;
    max_buses: string;
    max_staff: string;
    max_bookings_month: string;
    features: string[];
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=plans`, data, { headers: jsonHeaders });
  }

  setPlanStatus(id: string, activestatus: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('activestatus', activestatus);
    return this.http.post<any>(`${this.base}?api=planstatus`, body.toString(), { headers: formHeaders });
  }

  assignSubscription(data: {
    owner_id: string;
    plan_id: string;
    starts_at: string;
    ends_at: string;
    status: string;
    amount: string;
    note?: string;
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=subscriptions`, data, { headers: jsonHeaders });
  }

  recordSubscriptionPayment(data: {
    subscription_id: string;
    amount: string;
    payment_method: string;
    payment_date: string;
    reference_no?: string;
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=subscriptionpayment`, data, { headers: jsonHeaders });
  }

  getOwners(): Observable<any[]> {
    return this.http.get<any>(`${this.base}?api=owners`).pipe(
      map((res) => (res?.Response?.Owners ?? []) as any[])
    );
  }

  getOwnerSummary(): Observable<any[]> {
    return this.getOwnerBoard().pipe(map((board) => board.owners));
  }

  createOwner(data: {
    name: string;
    city: string;
    mobile: string;
    owner_name: string;
    owner_mobile: string;
    password: string;
    email?: string;
    plan_id?: string;
    starts_at?: string;
    ends_at?: string;
    amount?: string;
    status?: string;
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=owners`, data, { headers: jsonHeaders });
  }

  setOwnerStatus(id: string, activestatus: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('activestatus', activestatus);
    return this.http.post<any>(`${this.base}?api=ownerstatus`, body.toString(), { headers: formHeaders });
  }

  getCustomers(search = ''): Observable<any[]> {
    const params = this.applyOwnerParams(new HttpParams().set('search', search));
    return this.http.get<any>(`${this.base}?api=customerlist`, { params }).pipe(
      map((res) => {
        const payload = res?.Response ?? res;
        return (payload?.Customers ?? []) as any[];
      })
    );
  }

  agencyGet(api: string, params: Record<string, string> = {}): Observable<any> {
    let httpParams = new HttpParams();
    Object.entries(params).forEach(([key, value]) => {
      if (value !== '') httpParams = httpParams.set(key, value);
    });
    return this.http.get<any>(`${this.base}?api=${api}`, { params: this.applyOwnerParams(httpParams) });
  }

  agencyPost(api: string, data: object): Observable<any> {
    return this.http.post<any>(`${this.base}?api=${api}`, this.applyOwnerJson(data), { headers: jsonHeaders });
  }

  downloadAgency(api: string, params: Record<string, string> = {}): Observable<Blob> {
    let httpParams = new HttpParams();
    Object.entries(params).forEach(([key, value]) => {
      if (value !== '') httpParams = httpParams.set(key, value);
    });
    return this.http.get(`${this.base}?api=${api}`, {
      params: this.applyOwnerParams(httpParams),
      responseType: 'blob'
    });
  }

  renewHosting(subscriptionId: string): Observable<any> {
    return this.http.post<any>(`${this.base}?api=hostingrenew`, { subscription_id: subscriptionId }, { headers: jsonHeaders });
  }

  getAppSettings(): Observable<any> {
    return this.http.get<any>(`${this.base}?api=appsettings`);
  }

  saveAppSettings(data: { hosting_grace_days: string; whatsapp_phone_id: string; whatsapp_token: string }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=appsettings`, data, { headers: jsonHeaders });
  }

  isSuccess(res: any): boolean {
    if (!res) return false;
    if (typeof res.success === 'boolean') return res.success;
    const payload = res.Response ?? res;
    return String(payload?.Success) === '1' || payload?.Success === true;
  }

  messageOf(res: any, fallback = 'Done'): string {
    if (!res) return fallback;
    if (res.message) return res.message;
    const payload = res.Response ?? res;
    return payload?.Message || fallback;
  }
}
