import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, FormsModule],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss'
})
export class ShellComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly api = inject(ApiService);
  readonly menuOpen = signal(false);
  readonly owners = signal<any[]>([]);

  readonly navItems = computed(() => {
    const items: Array<{ label: string; path: string }> = [];
    if (this.auth.isSuperAdmin()) {
      items.push({ label: 'Owners', path: '/app/owners' });
      items.push({ label: 'Plans', path: '/app/plans' });
    }
    if (this.auth.can('bookings')) {
      items.push({ label: 'Home', path: '/app/home' });
      items.push({ label: 'New Booking', path: '/app/bookings/new' });
    }
    if (this.auth.can('buses')) items.push({ label: 'Buses', path: '/app/buses' });
    if (this.auth.can('customers')) items.push({ label: 'Customers', path: '/app/customers' });
    if (this.auth.can('users')) items.push({ label: 'Users', path: '/app/users' });
    if (this.auth.can('schedule')) items.push({ label: 'Monthly Report', path: '/app/monthly' });
    return items;
  });

  constructor(readonly auth: AuthService) {}

  ngOnInit(): void {
    if (this.auth.isSuperAdmin()) {
      this.api.getOwners().subscribe({
        next: (list) => this.owners.set(list),
        error: () => this.owners.set([])
      });
    }
  }

  onOwnerChange(id: string): void {
    this.auth.setViewOwner(id);
    const url = this.router.url;
    this.router.navigateByUrl('/app', { skipLocationChange: true }).then(() => {
      this.router.navigateByUrl(url);
    });
  }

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
