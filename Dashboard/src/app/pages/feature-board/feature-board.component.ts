import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ApiService } from '../../core/services/api.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-feature-board',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './feature-board.component.html',
  styleUrl: '../users/users.component.scss'
})
export class FeatureBoardComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  readonly auth = inject(AuthService);

  readonly mode = signal('drivers');
  readonly title = signal('Drivers');
  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly message = signal('');
  readonly rows = signal<any[]>([]);
  readonly extra = signal<any>(null);
  readonly month = signal(new Date().toISOString().slice(0, 7));
  readonly name = signal('');
  readonly mobile = signal('');
  readonly licenseNo = signal('');
  readonly note = signal('');
  readonly amount = signal('');
  readonly category = signal('fuel');
  readonly recordType = signal('service');
  readonly dueDate = signal('');
  readonly busId = signal('');
  readonly expenseDate = signal(new Date().toISOString().slice(0, 10));
  readonly fromDate = signal('');
  readonly toDate = signal('');
  readonly status = signal('');
  readonly customer = signal('');
  readonly buses = signal<any[]>([]);

  ngOnInit(): void {
    this.route.data.subscribe((data) => {
      this.mode.set(data['mode'] || 'drivers');
      this.title.set(data['title'] || 'Details');
      this.rows.set([]);
      this.extra.set(null);
      this.error.set('');
      this.message.set('');
      if (['maintenance', 'expenses', 'calendar', 'search'].includes(this.mode())) {
        this.api.getBuses().subscribe({
          next: (list) => this.buses.set(list),
          error: () => this.buses.set([])
        });
      }
      this.load();
    });
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    const mode = this.mode();
    const month = this.month();
    const request =
      mode === 'drivers' ? this.api.agencyGet('drivers') :
      mode === 'calendar' ? this.api.agencyGet('calendar', { month }) :
      mode === 'collections' ? this.api.agencyGet('collections', { month }) :
      mode === 'reports' ? this.api.agencyGet('reports', { month }) :
      mode === 'search' ? this.api.agencyGet('search', {
        from: this.fromDate(), to: this.toDate(), status: this.status(), customer: this.customer(), bus_id: this.busId()
      }) :
      mode === 'activity' ? this.api.agencyGet('activity') :
      mode === 'maintenance' ? this.api.agencyGet('maintenance') :
      mode === 'expenses' ? this.api.agencyGet('expenses', { month }) :
      mode === 'profit' ? this.api.agencyGet('profit', { month }) :
      mode === 'whatsapp' ? this.api.agencyGet('whatsapp') :
      this.api.agencyGet('backup');

    if (mode === 'backup') {
      this.loading.set(false);
      return;
    }

    request.subscribe({
      next: (res) => {
        this.loading.set(false);
        const payload = res?.Response ?? res;
        if (mode === 'drivers') this.rows.set(payload.Drivers ?? []);
        else if (mode === 'calendar') this.extra.set(payload);
        else if (mode === 'collections' || mode === 'reports') this.extra.set(payload);
        else if (mode === 'search') this.rows.set(payload.Trips ?? []);
        else if (mode === 'activity') this.rows.set(payload.Activity ?? []);
        else if (mode === 'maintenance') this.rows.set(payload.Records ?? []);
        else if (mode === 'expenses') this.rows.set(payload.Expenses ?? []);
        else if (mode === 'profit') this.extra.set(payload);
        else if (mode === 'whatsapp') {
          this.extra.set(payload);
          this.rows.set(payload.Outbox ?? []);
        }
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Could not load this page.');
      }
    });
  }

  save(): void {
    const mode = this.mode();
    this.saving.set(true);
    this.error.set('');
    this.message.set('');
    const data =
      mode === 'drivers'
        ? { name: this.name(), mobile: this.mobile(), license_no: this.licenseNo() }
        : mode === 'maintenance'
          ? { bus_id: this.busId(), record_type: this.recordType(), title: this.name(), due_date: this.dueDate(), amount: this.amount() || '0', note: this.note() }
          : mode === 'expenses'
            ? { bus_id: this.busId(), category: this.category(), amount: this.amount(), expense_date: this.expenseDate(), note: this.note() }
            : { mobile: this.mobile(), message: this.note(), booking_id: this.name() };
    const api = mode === 'drivers' ? 'drivers' : mode === 'maintenance' ? 'maintenance' : mode === 'expenses' ? 'expenses' : 'whatsapp';
    this.api.agencyPost(api, data).subscribe({
      next: (res) => {
        this.saving.set(false);
        if (this.api.isSuccess(res)) {
          this.message.set(this.api.messageOf(res, 'Saved'));
          this.load();
        } else {
          this.error.set(this.api.messageOf(res, 'Could not save'));
        }
      },
      error: () => {
        this.saving.set(false);
        this.error.set('Could not save');
      }
    });
  }

  removeDriver(id: string): void {
    this.api.agencyPost('drivers', { action: 'delete', id }).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Could not remove the driver')
    });
  }

  download(kind: 'excel' | 'pdf' | 'backup'): void {
    const api = kind === 'excel' ? 'exportdata' : kind === 'pdf' ? 'reportprint' : 'backup';
    const params: Record<string, string> = kind === 'backup' ? {} : { month: this.month() };
    this.api.downloadAgency(api, params).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        if (kind === 'pdf') {
          window.open(url, '_blank');
          return;
        }
        const link = document.createElement('a');
        link.href = url;
        link.download = kind === 'excel' ? `trips-${this.month()}.csv` : 'agency-export.json';
        link.click();
        URL.revokeObjectURL(url);
      },
      error: () => this.error.set('Download failed')
    });
  }
}
