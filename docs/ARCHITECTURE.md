# AurixPay Lite Architecture

## Overview

AurixPay Lite is split into a frontend, a core banking service and a notification service.

The Vue frontend talks to the core service. The core service handles users, accounts, beneficiaries and transfers. When a transfer is saved, the core service sends an event to Kafka. The notification service reads that event and creates the notification and audit records.

Both backend services use the same PostgreSQL database. The core service owns the Flyway migrations. This shared-database setup keeps the project easier to run, but it is not a strict microservice database arrangement.

```mermaid
flowchart LR
  B[Customer / Staff Browser] -->|HTTP :3000| F[Vue 3 + Nginx]
  F -->|Bearer JWT /api/v1| C[Core Banking Service :8080]
  C -->|JPA / Flyway| P[(PostgreSQL 17)]
  C -->|Publish after commit| K[(Kafka: transaction.events)]
  K -->|Consume| N[Notification Service :8082]
  N -->|JPA| P
  C -->|Internal REST + API key| N
```

### Main parts

- **Frontend:** Vue 3, Vue Router, Pinia and Axios. It provides the customer and staff screens.
- **Core service:** Spring Boot application responsible for authentication, accounts, deposits, beneficiaries, transfers and staff transaction review.
- **Notification service:** Reads transfer events from Kafka and stores notifications and audit entries. Its endpoints are for calls from the core service.
- **PostgreSQL:** Stores the application data. The core service runs the migrations, while Hibernate checks the schema at startup.
- **Kafka:** Carries transfer events. Docker Compose runs one development broker.
- **Swagger UI:** Available from the core service at `/swagger-ui.html` for trying the API during development.
- **Redis:** Not used in this version. There is no Redis cache, session store or Redis-based rate limiter.

## Transfer flow

1. The customer sends a transfer request with a beneficiary, amount and optional description.
2. The core service checks the logged-in user and makes sure the beneficiary belongs to that user.
3. It locks the sender account row, checks that the account is active and verifies the balance.
4. It subtracts the amount and creates a transaction record with an `AUR-...` reference.
5. After the database transaction commits, it publishes an event to Kafka.
6. The notification service consumes the event and creates the notification and audit records.
7. The frontend gets transaction data from the core service and notification data through the core service's internal call to the notification service.

```mermaid
sequenceDiagram
  actor U as Customer
  participant V as Vue UI
  participant C as Core API
  participant D as PostgreSQL
  participant K as Kafka
  participant N as Notification Service
  U->>V: Submit transfer
  V->>C: POST /transfers + JWT
  C->>D: Check user, beneficiary and account
  C->>D: Lock account and check balance
  C->>D: Debit account and save transaction
  D-->>C: Commit
  C-)K: Publish event
  C-->>V: Return transaction
  K-)N: Consume event
  N->>D: Save notification and audit record
  V->>C: GET /notifications + JWT
  C->>N: Internal request + API key
  N-->>C: Return notifications
  C-->>V: Return notification list
```

This is a demo transfer flow. A beneficiary is only an external destination saved by the customer. The application debits the AurixPay account and records the transfer; it does not send money to another bank or settle a real payment. Deposits are also simulated. Therefore, `COMPLETED` means completed in the demo ledger, not settled externally.

## Database

The migration files are in `backend/core-banking-service/src/main/resources/db/migration`. Hibernate is set to `ddl-auto=validate`. The notification service does not run its own migrations and uses the tables created by the core service.

```mermaid
erDiagram
  USERS ||--|| ACCOUNTS : owns
  USERS ||--o{ BENEFICIARIES : saves
  ACCOUNTS ||--o{ TRANSACTIONS : sends
  BENEFICIARIES o|--o{ TRANSACTIONS : referenced_by
  USERS ||--o{ NOTIFICATIONS : receives
  USERS o|--o{ AUDIT_LOGS : actor
  USERS {
    uuid id PK
    varchar full_name
    varchar email UK
    varchar phone_number UK
    varchar password_hash
    varchar role
    boolean enabled
    timestamptz created_at
  }
  ACCOUNTS {
    uuid id PK
    uuid user_id FK_UK
    varchar account_number UK
    numeric balance
    varchar currency
    varchar status
    timestamptz created_at
  }
  BENEFICIARIES {
    uuid id PK
    uuid owner_user_id FK
    varchar beneficiary_name
    varchar account_number
    varchar bank_name
    varchar nickname
    timestamptz created_at
  }
  TRANSACTIONS {
    uuid id PK
    varchar reference UK
    uuid sender_account_id FK
    uuid beneficiary_id FK_NULLABLE
    varchar sender_name
    varchar sender_account_number
    varchar beneficiary_name
    varchar beneficiary_account_number
    numeric amount
    varchar status
    varchar description
    timestamptz created_at
  }
  NOTIFICATIONS {
    uuid id PK
    uuid event_id UK
    uuid user_id
    uuid transaction_id
    varchar title
    text message
    timestamptz read_at
    timestamptz created_at
  }
  AUDIT_LOGS {
    uuid id PK
    uuid event_id UK
    uuid actor_user_id
    varchar action
    varchar entity_type
    uuid entity_id
    timestamptz created_at
  }
```

The important rules are:

- Each user has one account.
- Email, phone number, account number and transaction reference are unique.
- Account balances use `NUMERIC(19,2)` and cannot be negative.
- Beneficiaries belong to the user who created them.
- Notifications and audit records use a unique event ID to reduce duplicate processing.
- Some notification and audit relationships are not database foreign keys because those tables are maintained by the notification service.

## Why it is built this way

- Account row locking prevents two transfers from spending the same balance at the same time.
- `BigDecimal` and PostgreSQL `NUMERIC` are used for money values.
- Events are sent after the database commit, so a rolled-back transfer does not send a success notification.
- Flyway keeps schema changes in versioned files, while Hibernate only validates the schema.
- JWT is used for stateless authentication, and staff endpoints require the `STAFF` role.

The project uses a shared database and a single Kafka broker because this is an assessment/demo setup. A production system would need stronger service boundaries, broker security, monitoring and recovery handling.

## Assumptions

The current demo assumes NPR currency, one account per user, simulated deposits, manual staff promotion and a single-node Kafka setup. Swagger UI is the API documentation interface. Redis is not integrated. The details and remaining gaps are listed in `ASSUMPTIONS_AND_LIMITATIONS.md`.
