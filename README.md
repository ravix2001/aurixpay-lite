# AurixPay Lite

A small digital-banking workflow demo built with Vue 3, Java 21 / Spring Boot 4.2, PostgreSQL 17 and Kafka 4.1.1. It includes registration and login, accounts, simulated deposits, beneficiaries, transfers, transaction history, notifications, profiles and staff review.

> **Demo only:** this is not connected to a real bank, payment rail or settlement network. Deposits are simulated. Transfers debit the sender's AurixPay account and record an external beneficiary destination; they do not credit an external bank account. Do not use real funds or production credentials.

## Stack

- Frontend: Vue 3 + JavaScript, Vite, Vue Router, Pinia, Axios, lucide-vue-next, Nginx
- Backend: Java 21, Spring Boot 4.2.0, Spring MVC, Spring Security, JWT, Spring Data JPA, Flyway
- Messaging/data: PostgreSQL 17, Apache Kafka 4.1.1 (single-node KRaft)
- Runtime: Docker Compose

## Prerequisites

Docker Desktop with Docker Compose v2 is recommended. For local development outside Docker, install Java 21, Maven 3.9+, Node.js 22.22+ (or Node 24.12+), npm, PostgreSQL 17 and Kafka 4.1.1.

## Configure and run

Copy `.env.example` to `.env` in the repository root and replace all development secrets.

PowerShell:
```powershell
Copy-Item .env.example .env
```

macOS/Linux:
```bash
cp .env.example .env
```

Start the complete stack from the directory containing `docker-compose.yml`:
```bash
docker compose up --build -d
docker compose ps
docker compose logs -f core-banking-service notification-service
```

- Frontend: http://localhost:3000
- Core API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- Notification service: http://localhost:8082 (internal endpoints; do not expose publicly)

Stop without deleting data: `docker compose down`.
Delete containers and persisted local DB/Kafka data: `docker compose down -v` (**destructive**).

PostgreSQL data persists in `postgres_data`; Kafka data persists in `kafka_data`. The core service runs Flyway migrations V1–V7 at startup. Hibernate uses `ddl-auto=validate`. The notification service has Flyway disabled and uses tables created by the core service migrations.

## Login / evaluation credentials

The repository contains **no seeded demo users or fixed test credentials**. Register through the UI or `POST /api/v1/auth/register`; registration creates a `CUSTOMER` user and an active NPR account with a generated account number. Then log in with the email/password you registered.

To test staff-only functionality, register a separate user, then promote it in the local PostgreSQL database (replace the email):
```sql
UPDATE users SET role = 'STAFF' WHERE email = 'staff@example.com';
```
Log out and log in again to obtain a JWT containing the updated role. This manual DB promotion is for local assessment only; a production system needs controlled staff provisioning. No staff password is shipped in the repository.

## Main workflow

1. Register a customer; the account is created automatically.
2. Use simulated deposit to add demo balance.
3. Add a beneficiary and submit a transfer.
4. View account transactions and notifications.
5. Log in as staff to filter transactions and set a transaction status to flagged, approved or rejected.

## API documentation

Swagger UI is available at `http://localhost:8080/swagger-ui.html` when the core service is running. Register and log in first, then use the bearer JWT to try the protected endpoints. The notification service endpoints are internal and are not meant for direct customer use.

## Tests and build

Core banking service:
```bash
cd backend/core-banking-service
./mvnw test
```
Notification service:
```bash
cd backend/notification-service
./mvnw test
```
Windows PowerShell: use `.\mvnw.cmd test` from each backend module directory

Frontend production build:
```bash
cd frontend
npm ci
npm run build
```

The current test coverage is small. Each backend module has a Spring context-load test, but there are no full transfer, concurrency, authorization, Kafka, notification or end-to-end tests. The frontend has no automated test suite yet.

## Configuration

| Variable | Purpose |
|---|---|
| `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL database credentials |
| `DB_PORT` | Host database port (default 5432) |
| `JWT_SECRET` | Required JWT signing secret; use a strong random value (at least 32 bytes for HS256) |
| `JWT_EXPIRATION` | JWT lifetime in milliseconds (default 86400000) |
| `NOTIFICATION_SERVICE_API_KEY` | Shared internal service API key; replace the local example |

Compose supplies `DB_URL` and `KAFKA_BOOTSTRAP_SERVERS` to services. `.env` is ignored by Git; never commit it.

## Security notes

Passwords are BCrypt-hashed and API requests use stateless bearer JWTs. Staff endpoints require the `STAFF` role. The notification service checks `X-Internal-API-Key`. Before any production deployment, restrict wildcard CORS, reduce verbose Spring logging, remove development secret defaults, use TLS and secret management, add rate limiting, monitoring, backups and hardened broker/database access.

## Further notes

See [`ARCHITECTURE.md`](docs/ARCHITECTURE.md) for the service diagram, transfer data flow, schema and design rationale; [`ASSUMPTIONS_AND_LIMITATIONS.md`](docs/ASSUMPTIONS_AND_LIMITATIONS.md) for known limitations and improvements; and [`docs/DEMO_RECORDING_SCRIPT.md`](docs/DEMO_RECORDING_SCRIPT.md) for a 3–5 minute recording plan.
