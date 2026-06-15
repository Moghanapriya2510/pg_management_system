import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import { RealtimeService } from '../../core/services/realtime.service';
import { Notification } from '../../core/models/models';

@Component({
  selector: 'app-owner-notifications',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifications.component.html'
})
export class OwnerNotificationsComponent implements OnInit, OnDestroy {
  notifications: Notification[] = [];
  loading = true;
  private rtSub?: Subscription;

  constructor(private api: ApiService, private realtime: RealtimeService) {}

  ngOnInit() {
    this.load();
    this.realtime.connect();
    this.rtSub = this.realtime.notifications$.subscribe(n => {
      this.notifications = [n, ...this.notifications];
    });
  }

  ngOnDestroy() { this.rtSub?.unsubscribe(); }

  load() {
    this.loading = true;
    this.api.getOwnerNotifications().subscribe({
      next: r => { this.notifications = r.data || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  markRead(n: Notification) {
    if (n.isRead) return;
    this.api.markOwnerNotifRead(n.id).subscribe({ next: () => n.isRead = true, error: () => {} });
  }

  markAllRead() {
    this.api.markAllOwnerNotifsRead().subscribe({
      next: () => this.notifications.forEach(n => n.isRead = true),
      error: () => {}
    });
  }

  get unreadCount() { return this.notifications.filter(n => !n.isRead).length; }

  typeIcon(t: string) {
    return {
      COMPLAINT: '📋', RENT: '💰', RENT_REMINDER: '⏰', MAINTENANCE: '🔧',
      ANNOUNCEMENT: '📢', ROOM_REQUEST: '🚪', VACATE_REQUEST: '🚪',
      PAYMENT: '💳', REQUEST_APPROVED: '✅', REQUEST_REJECTED: '✕'
    }[t] || '🔔';
  }

  typeBg(t: string) {
    return {
      COMPLAINT: 'var(--danger-light)', RENT: 'var(--warning-light)', RENT_REMINDER: 'var(--warning-light)',
      MAINTENANCE: 'var(--info-light)', ANNOUNCEMENT: 'var(--primary-light)', ROOM_REQUEST: 'var(--secondary-light)',
      VACATE_REQUEST: 'var(--warning-light)', PAYMENT: 'var(--secondary-light)'
    }[t] || 'var(--gray-100)';
  }
}
