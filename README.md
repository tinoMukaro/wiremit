# Wiremit Transfers API

A USD transfer service built with Java 21, Spring Boot and PostgreSQL 17.

## Focus

I focused on backend engineering because Java, Spring Boot and PostgreSQL are my strongest tools. I prioritised accurate fee calculation, recipient ownership checks, database constraints, transactional cancellation and automated tests.

## Run

Requires Docker with Docker Compose.

Copy the example configuration:

```bash
cp .env.example .env
```

Set a disposable local `DB_PASSWORD` in `.env`, then start:

```bash
docker compose up --build -d
```

The API runs at `http://localhost:9099`. Check startup logs with:

```bash
docker compose logs -f api
```

Tables and sample data are loaded automatically when the database volume is first created.

Stop the containers while preserving data:

```bash
docker compose down
```

Reset the database, deleting local demo data:

```bash
docker compose down -v
docker compose up --build -d
```

## Tests

Requires Java 21 and the database container:

```bash
docker compose up -d --wait --wait-timeout 90 db
```

Windows PowerShell:

```powershell
.\mvnw.cmd test
```

Linux, macOS or Git Bash:

```bash
bash ./mvnw test
```

Tests cover fees, transfer creation and retrieval, invalid amounts, recipient ownership and cancellation. API tests use a random HTTP port and clean up their own records.

GitHub Actions runs the tests and packages the application on pushes and pull requests.

## API
http://localhost:9099/

| Method | Endpoint | Behaviour |
|---|---|---|
| GET | `/health` | Checks database connectivity |
| POST | `/transfers` | Creates a pending transfer |
| GET | `/transfers/{id}` | Retrieves a transfer |
| PATCH | `/transfers/{id}/cancel` | Cancels a pending transfer |
| GET | `/customers/{id}/transfers` | Lists transfers newest first; optional `?status=PENDING` |

Example POST body:

```json
{
  "customerId": 1,
  "recipientId": 1,
  "amount": 100.00
}
```

This produces a fee of USD 3.00 and a total of USD 103.00.

## SQL Queries

Run the three reporting queries:

```bash
docker compose exec db psql -U wiremit -d wiremit -f /queries.sql
```

This command uses the database and username supplied in `.env.example`.

## Rules and Assumptions

- Amounts are USD 10–1,000 inclusive, with at most two decimal places.
- The fee is 3%, with a USD 2 minimum, rounded to two decimal places using HALF_UP.
- Monthly reports use UTC calendar months and include all transfer statuses.
- “Never sent a transfer” means the customer has no transfer records.
- Unknown customer history returns 404; an existing customer without transfers receives an empty list.
- Customers and recipients are supplied through seed data. Their management endpoints are outside the assigned scope.

## Next Steps

Add authentication and authorisation, idempotency for retried requests, and pagination.