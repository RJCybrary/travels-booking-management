import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Title } from '@angular/platform-browser';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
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
  private readonly title = inject(Title);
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

  constructor(readonly auth: AuthService) {
    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntilDestroyed()
      )
      .subscribe(() => this.applyTitle());
    this.applyTitle();
  }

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

  private applyTitle(): void {
    const url = this.router.url;
    let page = 'Dashboard';
    if (url.includes('/owners')) page = 'Owners';
    else if (url.includes('/plans')) page = 'Plans';
    else if (url.includes('/bookings/new')) page = 'New Booking';
    else if (url.includes('/edit')) page = 'Update Booking';
    else if (url.includes('/bookings/')) page = 'Booking';
    else if (url.includes('/buses')) page = 'Buses';
    else if (url.includes('/customers')) page = 'Customers';
    else if (url.includes('/users')) page = 'Users';
    else if (url.includes('/monthly')) page = 'Monthly Report';
    else if (url.includes('/home')) page = 'Bookings';
    this.title.setTitle(`TWU TravelDesk | ${page}`);
  }
}
