import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, map } from 'rxjs';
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

  constructor(private readonly http: HttpClient) {}

  getLatestBookings(status: string): Observable<Booking[]> {
    const body = new URLSearchParams();
    body.set('status', status);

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
    const params = new HttpParams().set('booking_id', bookingRowId);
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
    return this.http.post<any>(`${this.base}?api=newbooking`, payload, { headers: jsonHeaders });
  }

  updateBooking(payload: BookingPayload): Observable<any> {
    return this.http.post<any>(`${this.base}?api=updatebooking`, payload, { headers: jsonHeaders });
  }

  updateBookingStatus(bookingCode: string, status: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('booking_id', bookingCode);
    body.set('status', status);
    return this.http.post<any>(`${this.base}?api=updateStatus`, body.toString(), {
      headers: formHeaders
    });
  }

  deleteBooking(id: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('deleteStatus', 'Y');
    return this.http.post<any>(`${this.base}?api=deletebooking`, body.toString(), {
      headers: formHeaders
    });
  }

  updatePayment(bookingCode: string, amount: string, method: string): Observable<any> {
    return this.http.post<any>(
      `${this.base}?api=updatepayment`,
      {
        booking_id: bookingCode,
        advance_amount: amount,
        payment_method: method
      },
      { headers: jsonHeaders }
    );
  }

  getBuses(): Observable<Bus[]> {
    return this.http.post<any>(`${this.base}?api=getbuslist`, '', { headers: formHeaders }).pipe(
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
    added_by: string;
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=addbus`, data, { headers: jsonHeaders });
  }

  deleteBus(id: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('deleteStatus', 'Y');
    return this.http.post<any>(`${this.base}?api=deletebus`, body.toString(), {
      headers: formHeaders
    });
  }

  getUsers(): Observable<StaffUser[]> {
    return this.http.post<any>(`${this.base}?api=getuserlist`, '', { headers: formHeaders }).pipe(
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
    createdby: string;
  }): Observable<any> {
    return this.http.post<any>(`${this.base}?api=register`, data, { headers: jsonHeaders });
  }

  deleteUser(id: string): Observable<any> {
    const body = new URLSearchParams();
    body.set('id', id);
    body.set('deleteStatus', 'Y');
    return this.http.post<any>(`${this.base}?api=deleteuser`, body.toString(), {
      headers: formHeaders
    });
  }

  getMonthlyBookings(
    monthYear: string,
    status: string
  ): Observable<Record<string, Booking[]>> {
    const params = new HttpParams()
      .set('month_year', monthYear)
      .set('status', status);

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
