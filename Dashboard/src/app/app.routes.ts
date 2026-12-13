import { Routes } from '@angular/router';
import { authGuard, featureGuard, guestGuard, superGuard } from './core/guards/auth.guard';
import { ShellComponent } from './layout/shell/shell.component';
import { LoginComponent } from './pages/login/login.component';
import { HomeComponent } from './pages/home/home.component';
import { BookingFormComponent } from './pages/booking-form/booking-form.component';
import { BookingDetailsComponent } from './pages/booking-details/booking-details.component';
import { BusesComponent } from './pages/buses/buses.component';
import { UsersComponent } from './pages/users/users.component';
import { MonthlyComponent } from './pages/monthly/monthly.component';
import { OwnersComponent } from './pages/owners/owners.component';
import { PlansComponent } from './pages/plans/plans.component';
import { CustomersComponent } from './pages/customers/customers.component';
import { FeatureBoardComponent } from './pages/feature-board/feature-board.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'app/home' },
  {
    path: 'login',
    canActivate: [guestGuard],
    component: LoginComponent
  },
  {
    path: 'app',
    canActivate: [authGuard],
    component: ShellComponent,
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'home' },
      { path: 'home', canActivate: [featureGuard('bookings')], component: HomeComponent },
      { path: 'bookings/new', canActivate: [featureGuard('bookings')], component: BookingFormComponent },
      { path: 'bookings/:id', canActivate: [featureGuard('bookings')], component: BookingDetailsComponent },
      { path: 'bookings/:id/edit', canActivate: [featureGuard('bookings')], component: BookingFormComponent },
      { path: 'buses', canActivate: [featureGuard('buses')], component: BusesComponent },
      { path: 'customers', canActivate: [featureGuard('customers')], component: CustomersComponent },
      { path: 'users', canActivate: [featureGuard('users')], component: UsersComponent },
      { path: 'monthly', canActivate: [featureGuard('schedule')], component: MonthlyComponent },
      { path: 'drivers', canActivate: [featureGuard('drivers')], component: FeatureBoardComponent, data: { mode: 'drivers', title: 'Drivers' } },
      { path: 'calendar', canActivate: [featureGuard('calendar')], component: FeatureBoardComponent, data: { mode: 'calendar', title: 'Bus calendar' } },
      { path: 'collections', canActivate: [featureGuard('collections')], component: FeatureBoardComponent, data: { mode: 'collections', title: 'Collections' } },
      { path: 'reports', canActivate: [featureGuard('reports')], component: FeatureBoardComponent, data: { mode: 'reports', title: 'Financial reports' } },
      { path: 'search', canActivate: [featureGuard('search')], component: FeatureBoardComponent, data: { mode: 'search', title: 'Search trips' } },
      { path: 'activity', canActivate: [featureGuard('audit')], component: FeatureBoardComponent, data: { mode: 'activity', title: 'Activity history' } },
      { path: 'maintenance', canActivate: [featureGuard('maintenance')], component: FeatureBoardComponent, data: { mode: 'maintenance', title: 'Vehicle records' } },
      { path: 'expenses', canActivate: [featureGuard('expenses')], component: FeatureBoardComponent, data: { mode: 'expenses', title: 'Fuel and expenses' } },
      { path: 'profit', canActivate: [featureGuard('profit')], component: FeatureBoardComponent, data: { mode: 'profit', title: 'Profit and loss' } },
      { path: 'whatsapp', canActivate: [featureGuard('whatsapp')], component: FeatureBoardComponent, data: { mode: 'whatsapp', title: 'WhatsApp' } },
      { path: 'backup', canActivate: [featureGuard('backup')], component: FeatureBoardComponent, data: { mode: 'backup', title: 'Agency export' } },
      { path: 'owners', canActivate: [superGuard], component: OwnersComponent },
      { path: 'plans', canActivate: [superGuard], component: PlansComponent }
    ]
  },
  { path: '**', redirectTo: 'app/home' }
];
