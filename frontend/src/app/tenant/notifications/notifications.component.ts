import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Subscription } from 'rxjs';
import { ApiService } from '../../core/services/api.service';
import { RealtimeService } from '../../core/services/realtime.service';
import { Notification } from '../../core/models/models';

@Component({
  selector: 'app-notifications',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notifications.component.html'
})
export class NotificationsComponent implements OnInit, OnDestroy {
  notifications: Notification[] = [];
  loading = true;
  private rtSub?: Subscription;

  constructor(private api: ApiService, private realtime: RealtimeService) {}

  ngOnInit() {
    this.load();
    // New notifications appear live at the top of the list.
    this.realtime.connect();
    this.rtSub = this.realtime.notifications$.subscribe(n => {
      this.notifications = [n, ...this.notifications];
    });
  }

  ngOnDestroy() { this.rtSub?.unsubscribe(); }

  load() {
    this.loading = true;
    // NOTE: we intentionally do NOT auto-mark everything read on open — that would
    // defeat the unread concept. Unread items stay highlighted until the user reads
    // one (click) or uses "Mark all read". The sidebar badge updates live over WebSocket.
    this.api.getNotifications().subscribe({
      next: r => { this.notifications = r.data || []; this.loading = false; },
      error: () => this.loading = false
    });
  }

  markRead(n: Notification) {
    if (n.isRead) return;
    this.api.markNotifRead(n.id).subscribe({ next: () => n.isRead = true, error: () => {} });
  }

  markAllRead() {
    this.api.markAllNotifsRead().subscribe({
      next: () => this.notifications.forEach(n => n.isRead = true),
      error: () => {}
    });
  }

  get unreadCount() { return this.notifications.filter(n => !n.isRead).length; }

  typeIcon(t: string) {
    return {
      COMPLAINT: '📋', RENT: '💰', RENT_REMINDER: '⏰',
      MAINTENANCE: '🔧', ANNOUNCEMENT: '📢', ASSIGNMENT: '🚪',
      VACATE: '🚪', VACATE_REJECTED: '✕', PAYMENT: '💳',
      REQUEST_APPROVED: '✅', REQUEST_REJECTED: '✕'
    }[t] || '🔔';
  }

  typeBg(t: string) {
    return {
      COMPLAINT: 'var(--danger-light)', RENT: 'var(--warning-light)', RENT_REMINDER: 'var(--warning-light)',
      MAINTENANCE: 'var(--info-light)', ANNOUNCEMENT: 'var(--primary-light)', ASSIGNMENT: 'var(--secondary-light)',
      VACATE: 'var(--secondary-light)', VACATE_REJECTED: 'var(--danger-light)', PAYMENT: 'var(--secondary-light)',
      REQUEST_APPROVED: 'var(--secondary-light)', REQUEST_REJECTED: 'var(--danger-light)'
    }[t] || 'var(--gray-100)';
  }
}
