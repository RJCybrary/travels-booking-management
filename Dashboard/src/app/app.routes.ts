import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards/auth.guard';
import { ShellComponent } from './layout/shell/shell.component';
import { LoginComponent } from './pages/login/login.component';
import { HomeComponent } from './pages/home/home.component';
import { BookingFormComponent } from './pages/booking-form/booking-form.component';
import { BookingDetailsComponent } from './pages/booking-details/booking-details.component';
import { BusesComponent } from './pages/buses/buses.component';
import { UsersComponent } from './pages/users/users.component';
import { MonthlyComponent } from './pages/monthly/monthly.component';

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
      { path: 'home', component: HomeComponent },
      { path: 'bookings/new', component: BookingFormComponent },
      { path: 'bookings/:id', component: BookingDetailsComponent },
      { path: 'bookings/:id/edit', component: BookingFormComponent },
      { path: 'buses', component: BusesComponent },
      { path: 'users', component: UsersComponent },
      { path: 'monthly', component: MonthlyComponent }
    ]
  },
  { path: '**', redirectTo: 'app/home' }
];
