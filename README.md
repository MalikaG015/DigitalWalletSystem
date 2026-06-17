# Digital Wallet System

Production-grade digital wallet platform built with **Java 21**, **Spring Boot 3**, **Spring Data JPA**, and **PostgreSQL**.

## Architecture

Clean Architecture + DDD with strict layer separation:

```
com.digitalwallet
├── config/           # Spring configuration
├── controller/       # REST API (no business logic)
├── service/          # Application service interfaces
├── domain/           # Core domain model
│   ├── entity/       # JPA entities
│   ├── enums/        # Domain enumerations
│   └── valueobject/  # Value objects (Money, Email)
├── repository/       # Persistence interfaces
├── infrastructure/   # External integrations & adapters
├── dto/              # Request/response objects
└── mapper/           # Entity ↔ DTO mapping
```

## Domain Model

| Entity           | Description                                      |
|------------------|--------------------------------------------------|
| `User`           | Account holder with embedded `Email` value object |
| `Wallet`         | One-to-one with `User`; holds `Money` balance    |
| `Transaction`    | CREDIT, DEBIT, or TRANSFER operations            |
| `TransactionLog` | Audit trail for transaction lifecycle events     |

### Relationships

- **User ↔ Wallet**: one-to-one
- **Wallet → Transaction**: one-to-many
- **Transaction → TransactionLog**: one-to-many

### Concurrency

All aggregate roots (`User`, `Wallet`, `Transaction`, `TransactionLog`) extend `BaseEntity` with a `@Version` field for optimistic locking.

## Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL 15+

## Database Setup

```sql
CREATE DATABASE digital_wallet;
CREATE USER wallet_user WITH ENCRYPTED PASSWORD 'wallet_pass';
GRANT ALL PRIVILEGES ON DATABASE digital_wallet TO wallet_user;
```

## Configuration

Environment variables (defaults shown):

| Variable     | Default          |
|--------------|------------------|
| `DB_HOST`    | `localhost`      |
| `DB_PORT`    | `5432`           |
| `DB_NAME`    | `digital_wallet` |
| `DB_USERNAME`| `wallet_user`    |
| `DB_PASSWORD`| `wallet_pass`    |
| `SERVER_PORT`| `8080`           |

## Run

```bash
cd DigitalWalletSystem
mvn spring-boot:run
```

With dev profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Schema Migrations

Flyway manages database migrations under `src/main/resources/db/migration/`.

## Phase 1 Scope

This phase delivers:

- Project structure and clean architecture layers
- Domain entities, enums, and value objects
- Repository interfaces with query methods
- Base configuration (`application.yml`, JPA auditing, Flyway)
- PostgreSQL schema with foreign keys and indexes

## Phase 2 — Business Logic & API

### Features

- Create user with wallet (atomic)
- Credit wallet (`POST /wallet/add-money`)
- Debit wallet (internal, used by transfers)
- Transfer between users (`POST /wallet/transfer`)
- Transaction history (`GET /transactions`)

### Design Patterns

| Pattern   | Usage                                              |
|-----------|----------------------------------------------------|
| Strategy  | `CreditTransactionStrategy`, `DebitTransactionStrategy`, `TransferTransactionStrategy` |
| Factory   | `TransactionFactory` creates pending transactions  |
| Builder   | `TransactionContext.builder()`, entity builders    |

### Transaction Safety

- `@Transactional` service boundaries
- Pessimistic write locks on wallets (`PESSIMISTIC_WRITE`)
- Deterministic lock ordering for transfers (prevents deadlocks)
- Optimistic locking via `@Version` on all entities
- Idempotency keys (`reference_number` unique constraint)

### REST API

| Method | Endpoint              | Description                    |
|--------|-----------------------|--------------------------------|
| POST   | `/users`              | Create user + wallet           |
| POST   | `/wallet/add-money`   | Credit wallet (idempotent)     |
| POST   | `/wallet/transfer`    | Transfer funds (idempotent)    |
| GET    | `/transactions?userId=` | Transaction history          |

### Example Requests

**Create user**
```json
POST /users
{
  "email": "alice@example.com",
  "firstName": "Alice",
  "lastName": "Smith",
  "currency": "USD"
}
```

**Add money**
```json
POST /wallet/add-money
{
  "userId": "uuid",
  "amount": 100.00,
  "idempotencyKey": "credit-001",
  "description": "Initial deposit"
}
```

**Transfer**
```json
POST /wallet/transfer
{
  "sourceUserId": "uuid",
  "targetUserId": "uuid",
  "amount": 25.50,
  "idempotencyKey": "transfer-001",
  "description": "Payment"
}
```

Next phases will add authentication, pagination, and integration tests.

## Phase 3 — Production Enhancements

### Kafka Event-Driven Architecture

| Event | Trigger |
|-------|---------|
| `WALLET_CREDITED` | Successful credit transaction |
| `WALLET_DEBITED` | Successful debit transaction |
| `MONEY_TRANSFERRED` | Successful transfer transaction |

- **Producer:** `WalletEventProducer` publishes to `wallet-events` topic after commit
- **Consumer:** `WalletEventConsumer` + `NotificationService` (structured logging)
- **Retry:** `DefaultErrorHandler` with configurable backoff
- **DLQ:** Failed messages routed to `wallet-events-dlt` topic

### Redis Caching

| Use Case | Key Pattern | TTL |
|----------|-------------|-----|
| Wallet balance | `wallet:balance:{walletId}` | 5 min (configurable) |
| User session | `session:{userId}` | 24h (configurable) |
| Rate limiting | `rate:limit:{userId}` | 1 min window |

Cache is invalidated and refreshed after each successful transaction.

### Security (JWT + RBAC)

- Spring Security with stateless JWT authentication
- BCrypt password hashing on registration
- Roles: `USER`, `ADMIN`
- Wallet endpoints require authentication
- Users can only access their own wallet (admins can access all)

**Auth flow:**
```json
POST /auth/login
{
  "email": "alice@example.com",
  "password": "password123"
}
```

Use the returned `accessToken` as `Authorization: Bearer <token>`.

### API Documentation

Swagger UI available at `/swagger-ui.html` when running locally.

### Testing

```bash
mvn test
```

- Unit tests: JWT, rate limiting, idempotency
- Integration tests: transfer flow, idempotency (Testcontainers PostgreSQL + Redis)

### Docker

```bash
docker compose up --build
```

Services: `app`, `postgres`, `redis`, `kafka`, `zookeeper`

### Updated REST API

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/users` | Public | Register user + wallet |
| POST | `/auth/login` | Public | Login and get JWT |
| POST | `/wallet/add-money` | JWT | Credit wallet |
| POST | `/wallet/transfer` | JWT | Transfer funds |
| GET | `/transactions?userId=` | JWT | Transaction history |

**Create user (now requires password):**
```json
POST /users
{
  "email": "alice@example.com",
  "firstName": "Alice",
  "lastName": "Smith",
  "currency": "USD",
  "password": "password123"
}
```
