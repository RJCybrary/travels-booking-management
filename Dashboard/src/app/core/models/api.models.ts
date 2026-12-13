export interface UserSession {
  user_id: string;
  name: string;
  mobile: string;
  user_type: string;
  role?: string;
  owner_id?: string | number | null;
  owner_name?: string | null;
  token?: string;
  features?: string[];
  subscription?: {
    plan_name?: string;
    status?: string;
    starts_at?: string;
    ends_at?: string;
    max_buses?: number;
    max_staff?: number;
    max_bookings_month?: number;
    features?: string[];
    license_type?: string;
    hosting_ends_at?: string;
    hosting_status?: string;
  } | null;
}

export interface LoginResponse {
  Response: {
    Message: string;
    Success: string | number;
    UserDetails?: UserSession;
  };
}

export interface Booking {
  id: string;
  BookingID: string;
  CustomerName: string;
  Mobile: string;
  from_address: string;
  to_address: string;
  from_date: string;
  bus_type: string;
  BusNumber?: string;
  session_time: string;
  total_running_distance: string;
  asking_amount: string;
  status: string;
  runningtype?: string;
  other_remark?: string;
  OwnerName?: string;
}

export interface BookingDetails {
  id: string;
  booking_id: string;
  from_address: string;
  to_address: string;
  from_date: string;
  bus_type: string;
  session_time: string;
  total_running_distance: string;
  running_type: string;
  runningtype: string;
  asking_amount: string;
  status: string;
  active_status: string;
  deletestatus: string;
  other_remark: string;
  booked_by: string;
  username: string;
  customer_id: string;
  customername: string;
  mobile_number: string;
  address: string;
}

export interface PaymentDetail {
  id?: string;
  booking_id?: string;
  payment_received?: string;
  payment_method?: string;
  payment_date?: string;
  [key: string]: unknown;
}

export interface Bus {
  id: string;
  bus_name: string;
  bus_number: string;
  bustype: string;
  buscapacity: string;
  added_by?: string;
  activeStatus?: string;
  deleteStatus?: string;
}

export interface StaffUser {
  userid: string;
  name: string;
  mobile: string;
  email?: string;
  gender?: string;
  cretatedby?: string;
  activestatus?: string;
  deletestatus?: string;
  [key: string]: unknown;
}

export interface BookingPayload {
  customer_name: string;
  mobile: string;
  address: string;
  from_city: string;
  to_city: string;
  from_date: string;
  bus_type: string;
  session: string;
  kilometer: string;
  total_amount: string;
  advance_amount: string;
  notes: string;
  selected_payment_method: string;
  bookingNumber?: string;
}

export type BookingStatus =
  | 'Pending'
  | 'Confirmed'
  | 'Completed'
  | 'Cancelled'
  | 'Rejected'
  | 'Other';

export const BOOKING_STATUSES: BookingStatus[] = [
  'Pending',
  'Confirmed',
  'Completed',
  'Cancelled',
  'Rejected'
];

export const BUS_TYPES = [
  'Sleeper AC',
  'Sleeper Non-AC',
  'Seater AC',
  'Seater Non-AC'
];

export const FEATURES = [
  { code: 'bookings', label: 'Bookings' },
  { code: 'payments', label: 'Payments' },
  { code: 'buses', label: 'Buses' },
  { code: 'customers', label: 'Customers' },
  { code: 'schedule', label: 'Monthly schedule' },
  { code: 'users', label: 'Users' }
];

export const PAYMENT_METHODS = [
  { label: 'Cash Payment', value: 'Cash' },
  { label: 'Online Payment (UPI, Digital Payment, etc.)', value: 'Online' }
];
