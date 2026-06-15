import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import { RealtimeService } from '../../core/services/realtime.service';
import { RentRecord } from '../../core/models/models';

@Component({
  selector: 'app-tenant-rent',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rent.component.html'
})
export class TenantRentComponent implements OnInit, OnDestroy {
  records: RentRecord[] = [];
  loading = true;

  // Payment modal
  payTarget: RentRecord | null = null;
  payMethod = 'UPI';
  paying = false;
  payError = '';
  methods = ['UPI', 'CARD', 'NETBANKING'];
  private rtSub?: Subscription;

  constructor(private api: ApiService, private realtime: RealtimeService) {}

  ngOnInit() {
    this.load();
    // If a payment confirmation arrives (e.g. processed elsewhere), refresh the list live.
    this.realtime.connect();
    this.rtSub = this.realtime.notifications$.subscribe(n => { if (n.type === 'PAYMENT') this.load(); });
  }

  ngOnDestroy() { this.rtSub?.unsubscribe(); }

  load() {
    this.loading = true;
    this.api.getMyRent().subscribe({
      next: r => { this.records = r.data || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  openPay(r: RentRecord) {
    this.payTarget = r;
    this.payMethod = 'UPI';
    this.payError = '';
  }

  closePay() { if (!this.paying) { this.payTarget = null; this.payError = ''; } }

  confirmPay() {
    if (!this.payTarget || this.paying) return;
    this.paying = true;
    this.payError = '';
    this.api.payRent(this.payTarget.id, this.payMethod).subscribe({
      next: () => { this.paying = false; this.payTarget = null; this.load(); },
      error: err => { this.paying = false; this.payError = err.error?.message || 'Payment failed. Please try again.'; }
    });
  }

  totalPaid() { return this.records.filter(r => r.status === 'PAID').reduce((s, r) => s + +r.amount, 0); }
  totalPending() { return this.records.filter(r => r.status !== 'PAID').reduce((s, r) => s + +r.amount, 0); }
  pendingCount() { return this.records.filter(r => r.status !== 'PAID').length; }
  paidCount() { return this.records.filter(r => r.status === 'PAID').length; }
  statusClass(s: string) { return { PENDING:'badge-amber', PAID:'badge-green', OVERDUE:'badge-red' }[s] || 'badge-gray'; }
}
