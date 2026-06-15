import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Subscription, filter } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ApiService } from '../../core/services/api.service';
import { RealtimeService } from '../../core/services/realtime.service';

@Component({
  selector: 'app-owner-shell',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './owner-shell.component.html'
})
export class OwnerShellComponent implements OnInit, OnDestroy {
  user = this.auth.getCurrentUser();
  pageTitle = 'Dashboard';
  unreadMessages = 0;
  unreadNotifications = 0;
  unseenRoomRequests = 0;
  private routerSub?: Subscription;
  private rtSubs: Subscription[] = [];
  private static readonly LAST_SEEN_KEY = 'owner_lastSeenRoomRequestsAt';

  navItems = [
    { label: 'Dashboard', icon: '📊', route: '/owner/dashboard' },
    { label: 'My PGs', icon: '🏢', route: '/owner/pgs' },
    { label: 'Rooms', icon: '🚪', route: '/owner/rooms' },
    { label: 'Tenants', icon: '👥', route: '/owner/tenants', badge: 'roomReq' },
    { label: 'Complaints', icon: '📋', route: '/owner/complaints' },
    { label: 'Maintenance', icon: '🔧', route: '/owner/maintenance' },
    { label: 'Announcements', icon: '📢', route: '/owner/announcements' },
    { label: 'Rent Tracker', icon: '💰', route: '/owner/rent' },
    { label: 'Food Menu', icon: '🍽️', route: '/owner/food-menu' },
    { label: 'Community', icon: '💬', route: '/owner/community' },
    { label: 'Messages', icon: '✉️', route: '/owner/messages', badge: 'msg' },
    { label: 'Notifications', icon: '🔔', route: '/owner/notifications', badge: 'notif' }
  ];

  constructor(private auth: AuthService, private router: Router,
              private api: ApiService, private realtime: RealtimeService) {}

  ngOnInit() {
    this.refreshCounts();
    // Open the live channel and update badges in real time (no navigation needed).
    this.realtime.connect();
    this.rtSubs.push(
      this.realtime.badges$.subscribe(b => {
        this.unreadMessages = b.messages;
        this.unreadNotifications = b.notifications;
      }),
      // A new notification may be a room/vacate request → refresh the "unseen requests" badge.
      this.realtime.notifications$.subscribe(() => this.refreshCounts())
    );
    this.routerSub = this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe((event: any) => {
        // If owner just opened the Room Requests page, mark all current pending requests as "seen"
        if (event?.urlAfterRedirects?.startsWith('/owner/room-requests')) {
          localStorage.setItem(OwnerShellComponent.LAST_SEEN_KEY, new Date().toISOString());
        }
        this.refreshCounts();
      });
  }

  ngOnDestroy() {
    this.routerSub?.unsubscribe();
    this.rtSubs.forEach(s => s.unsubscribe());
  }

  refreshCounts() {
    this.api.getUnreadMessageCount().subscribe({
      next: r => this.unreadMessages = r.data || 0,
      error: () => {}
    });
    this.api.getOwnerUnreadCount().subscribe({
      next: r => this.unreadNotifications = r.data || 0,
      error: () => {}
    });
    this.api.getRoomRequests('PENDING').subscribe({
      next: r => {
        const requests = r.data || [];
        const lastSeen = localStorage.getItem(OwnerShellComponent.LAST_SEEN_KEY);
        const lastSeenTime = lastSeen ? new Date(lastSeen).getTime() : 0;
        this.unseenRoomRequests = requests.filter(req =>
          new Date(req.createdAt).getTime() > lastSeenTime
        ).length;
      },
      error: () => this.unseenRoomRequests = 0
    });
  }

  badgeValue(badge: string | undefined): number {
    if (badge === 'msg') return this.unreadMessages;
    if (badge === 'roomReq') return this.unseenRoomRequests;
    if (badge === 'notif') return this.unreadNotifications;
    return 0;
  }

  get initials() {
    return this.user?.name?.split(' ').map(n => n[0]).join('').toUpperCase().slice(0, 2) ?? 'OW';
  }

  logout() {
    this.realtime.disconnect();
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
