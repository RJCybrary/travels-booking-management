import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss'
})
export class ShellComponent {
  readonly menuOpen = signal(false);

  readonly navItems = [
    { label: 'Home', path: '/app/home', icon: 'home' },
    { label: 'New Booking', path: '/app/bookings/new', icon: 'booking' },
    { label: 'Buses', path: '/app/buses', icon: 'bus' },
    { label: 'Users', path: '/app/users', icon: 'users' },
    { label: 'Monthly Report', path: '/app/monthly', icon: 'report' }
  ];

  constructor(readonly auth: AuthService) {}

  toggleMenu(): void {
    this.menuOpen.update((v) => !v);
  }

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  logout(): void {
    this.closeMenu();
    this.auth.logout();
  }
}
