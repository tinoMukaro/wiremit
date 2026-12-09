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

Base URL: `http://localhost:9099`

Use the Postman desktop application. Create an HTTP request, select its method, enter the URL and click Send. Set Authorization to No Auth.

These examples use the supplied seed data.

### Check Health

Send:

```text
GET http://localhost:9099/health
```

Expected: HTTP 200 with:

```json
{"status":"ok"}
```

### Create a Transfer

Send:

```text
POST http://localhost:9099/transfers
```

Select Body → raw → JSON and enter:

```json
{
  "customerId": 1,
  "recipientId": 1,
  "amount": 100.00
}
```

Expected: HTTP 201, fee `3.00`, total `103.00` and status `PENDING`.

Copy the returned `id`. Replace `<id>` below with that number.

### Fetch, List and Cancel

GET and PATCH requests below do not require a body.

| Check | Method and URL | Expected |
|---|---|---|
| Fetch created transfer | `GET http://localhost:9099/transfers/<id>` | 200 with the transfer |
| List customer transfers | `GET http://localhost:9099/customers/1/transfers` | 200, newest first |
| Filter by status | `GET http://localhost:9099/customers/1/transfers?status=PENDING` | 200, pending transfers only |
| Cancel created transfer | `PATCH http://localhost:9099/transfers/<id>/cancel` | 200, status `CANCELLED` |
| Repeat cancellation | Repeat the same PATCH request | 409 |
| Fetch a missing transfer | `GET http://localhost:9099/transfers/999999` | 404 |

### Check Validation

Repeat the POST request with `amount` set to `9.99`, then `1000.01`.

Both should return HTTP 400 with a `detail` field explaining the invalid amount.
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