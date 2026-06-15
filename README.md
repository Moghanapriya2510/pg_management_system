# Nest Hub — PG / Hostel Management System

Full-stack PG (Paying Guest) management platform with **real-time** updates.

- **Backend** — Spring Boot 3 (Java 21), Spring Security + JWT, JPA, STOMP WebSocket, scheduled jobs. Port **8082**.
- **Frontend** — Angular 17 standalone SPA. Port **4200**.
- **Selenium** — TestNG UI automation.

Two roles: **OWNER** (PGs, rooms, tenants, rent, complaints, maintenance, announcements, food menu, community) and **TENANT** (search PGs, request a room, **pay rent**, raise complaints/maintenance, chat, review).

---

## What's real-time

One STOMP-over-WebSocket connection (JWT-authenticated on CONNECT) pushes live updates — no reload, no polling:

- **Chat** — messages appear instantly for the recipient.
- **Notifications** — complaints, maintenance, rent, vacate, electricity, room requests, payments arrive live.
- **Sidebar badges** — unread message/notification counts update live for owner and tenant.

Handshake endpoint `/ws` (SockJS); server destinations `/user/queue/{notifications,messages,badges}`.

---

## Prerequisites

- Java 21, Maven 3.9+
- Node 18+ / npm
- MySQL 8 (default) — or Docker Compose, or the zero-setup H2 profile.

---

## Configuration (environment variables)

Nothing secret is committed — everything has a dev-only fallback. Copy `.env.example` → `.env` and set real values for any deployment.

| Variable | Purpose | Dev fallback |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `mysql` (default, empty DB) or `h2` (dev/demo, seeded) | `mysql` |
| `JWT_SECRET` | HS256 signing key (≥ 32 bytes) | insecure dev key |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | MySQL connection | localhost / root / root |
| `APP_CORS_ALLOWED_ORIGINS` | Allowed SPA origins | `http://localhost:4200` |
| `SPRING_MAIL_HOST` / `_PORT` / `_USERNAME` / `_PASSWORD` | SMTP for real email; if unset, emails are **logged** | unset (log-only) |
| `APP_PAYMENT_MOCK_ALWAYS_SUCCEED` | Sandbox payment outcome | `true` |

The H2 console is enabled **only** under the `h2` profile, never under `mysql`.

---

## Running

```bash
# 1) Database — pick one:
docker-compose up -d                                                  # MySQL 8 on :3306
#   (or skip MySQL and run the backend with -Dspring-boot.run.profiles=h2)

# 2) Backend
mvn -pl backend spring-boot:run                                       # MySQL profile (starts EMPTY)
mvn -pl backend spring-boot:run -Dspring-boot.run.profiles=h2         # H2 + demo data + /h2-console

# 3) Frontend
cd frontend && npm install && npm start                               # http://localhost:4200
```

---

## Demo accounts (h2 profile only)

The seeder runs **only** under the `h2` profile (all password `demo123`): `owner@demo.com` and tenants `aarav@`, `priya@`, `rohan@`, `ananya@`, `tenant@demo.com`. The default `mysql` profile starts empty — register the first owner in the app.

---

## Rent, payments & reminders

- **Monthly rent** auto-generates on the 1st for every active tenant (idempotent); manual trigger `POST /api/owner/rent/generate`.
- **Tenants pay** from the Rent page → "Pay Now" → sandbox `PaymentGateway` (swap in Razorpay/Stripe by adding an implementation).
- **Reminders** run daily at 09:00 (and `POST /api/owner/rent/send-reminders`); each is saved, pushed live, and emailed (or logged).

---

## Tests

```bash
# Backend up on :8082 (h2/demo profile) and SPA on :4200 first:
mvn -pl selenium-tests test -DbaseUrl=http://localhost:4200
```

---

## Layout

```
.
├─ pom.xml                 # aggregator (backend + selenium-tests); frontend builds via npm
├─ docker-compose.yml      # local MySQL
├─ .env.example            # configuration template
├─ backend/                # Spring Boot API + WebSocket + schedulers + payment
├─ frontend/               # Angular 17 SPA
└─ selenium-tests/         # TestNG UI automation
```
