# Wiremit transfers service

Customers send USD to a saved recipient. The fee is 3% of the amount, minimum USD 2.00. The customer pays the amount plus the fee. Amounts must be from USD 10 to USD 1,000.

## What is required

1. **Database.** `customers`, `recipients` (each belongs to one customer), and `transfers` (customer, recipient, amount, fee, total, status, `created_at`). Status is only `PENDING`, `PAID`, `FAILED`, or `CANCELLED`. Sample data of at least 3 customers, 4 recipients, and 10 transfers. Three queries: pending transfers older than 1 hour, this month's totals per customer, and customers who have never sent.
2. **Fee function.** Fix the fee calculation and cover it with unit tests. The API must use that function.
3. **API.** Health check, create a pending transfer, fetch one transfer, cancel a pending transfer, and list a customer's transfers (newest first, optional status filter). Tests for at least two endpoints, including invalid input.
4. **Run it anywhere.** Dockerfile, Compose (API plus database, schema and sample data loaded), environment variables, `.env.example`, and CI that runs the tests.
5. **Presentation.** Only if shortlisted: run the service, create a transfer, reject an invalid one, cancel one, and show the three queries.

## Architecture

The browser page calls the Spring Boot API. Controllers pass the work to `FeeCalculator`, `TransferService`, or a repository. Repositories run SQL in PostgreSQL. Docker Compose starts the API and the database and loads `schema.sql`. GitHub Actions runs `mvn test` without a database, because those tests mock it.

```
index.html
  -> HealthController, FeeController, TransferController, ReportController
       -> FeeCalculator
       -> TransferService -> TransferRepository -> PostgreSQL
       -> ReportRepository -> PostgreSQL
```

## Folder structure

```
schema.sql                         tables and sample data
queries.sql                        the three reports
Dockerfile                         builds the API image
docker-compose.yml                 starts the API and PostgreSQL
.env.example                       placeholder database settings
.github/workflows/tests.yml        runs mvn test on every push
src/main/java/com/wiremit/transfers/
  TransfersApplication.java        starts Spring Boot
  api/                             error responses
  fee/                             fee rule and GET /fee
  health/                          GET /health
  transfer/                        create, fetch, cancel, and list
  report/                          the three SQL reports
src/main/resources/
  application.properties           database settings from environment variables
  static/index.html                the page
src/test/java/                     fee tests and endpoint tests
```

## Run it

I focused on the API and its tests, because the fee rule, the checks, and the database have to agree there. Task 1 is `schema.sql` and `queries.sql`. Task 2 is `FeeCalculator`. Task 3 is the API. Task 4 starts both with Docker. GitHub Actions runs `mvn test` on every push.

```powershell
docker compose up --build
mvn test
```

Copy `.env.example` to `.env` only if you want different database settings. The values there are placeholders. Inside Compose, the API uses the `database` service as its host. If port 8080 is already taken, start with `$env:API_PORT = "8081"; docker compose up --build`.

Open http://localhost:8080 to try the fee cases, create and reject transfers, cancel one, and run the three SQL reports.

## Next

Run the endpoint tests against PostgreSQL.

## Assumptions

- Money is USD, stored as `NUMERIC(12, 2)`. The fee is 3% rounded half up to cents, then raised to USD 2.00 if it is lower. `FeeCalculator` and the database check use that same rule. The total is amount plus fee.
- A transfer's customer must own that recipient.
- "This month" is the database's current calendar month. Every status counts. Customers with nothing this month are left off that report.
- "Never sent" means no transfer in any status. A saved recipient is not a send.
- Sample dates are set when `schema.sql` is loaded, so the queries still match on a fresh database.
- `GET /health` returns 503 and `{"status":"error"}` when the database cannot be reached. The app still starts in that case.
- Creating a transfer returns 400 when the customer is missing, the recipient belongs to someone else, or the amount is outside 10 to 1,000 or has more than 2 decimal places.
- An unknown transfer is 404. Cancel changes `PENDING` to `CANCELLED`. Any other status is 409.
- Listing transfers for an unknown customer is 404. `?status=` must be `PENDING`, `PAID`, `FAILED`, or `CANCELLED`.
