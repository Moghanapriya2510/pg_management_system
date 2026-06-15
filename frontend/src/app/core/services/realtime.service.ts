import { Injectable } from '@angular/core';
import { Subject } from 'rxjs';
import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { environment } from '../../../environments/environment';
import { DirectMessage, Notification } from '../models/models';

export interface BadgeCounts { notifications: number; messages: number; }

/**
 * Live push channel. Opens one STOMP-over-SockJS connection (JWT-authenticated on
 * CONNECT) and fans incoming frames out to RxJS subjects that components subscribe to:
 *   - notifications$  new in-app notification for this user
 *   - messages$       new chat message addressed to this user
 *   - badges$         refreshed unread counts (sidebar badges)
 * Auto-reconnects; call connect() after login and disconnect() on logout.
 */
@Injectable({ providedIn: 'root' })
export class RealtimeService {
  private client?: Client;
  private connecting = false;

  readonly notifications$ = new Subject<Notification>();
  readonly messages$ = new Subject<DirectMessage>();
  readonly badges$ = new Subject<BadgeCounts>();

  connect(): void {
    const token = localStorage.getItem('pg_token');
    if (!token || this.client || this.connecting) return;
    this.connecting = true;

    this.client = new Client({
      webSocketFactory: () => new SockJS(environment.wsBase) as any,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        this.connecting = false;
        this.client!.subscribe('/user/queue/notifications',
          (m: IMessage) => this.emit(this.notifications$, m));
        this.client!.subscribe('/user/queue/messages',
          (m: IMessage) => this.emit(this.messages$, m));
        this.client!.subscribe('/user/queue/badges',
          (m: IMessage) => this.emit(this.badges$, m));
      },
      onWebSocketClose: () => { this.connecting = false; },
      onStompError: () => { this.connecting = false; },
    });
    this.client.activate();
  }

  disconnect(): void {
    this.connecting = false;
    if (this.client) {
      this.client.deactivate();
      this.client = undefined;
    }
  }

  private emit<T>(subject: Subject<T>, m: IMessage): void {
    try { subject.next(JSON.parse(m.body) as T); } catch { /* ignore malformed frame */ }
  }
}
