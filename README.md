# Wiremit transfers service

Customers send USD to a saved recipient. The fee is 3% of the amount, minimum USD 2.00. The customer pays the amount plus the fee. Amounts must be from USD 10 to USD 1,000.

## What is required

1. **Database.** `customers`, `recipients` (each belongs to one customer), and `transfers` (customer, recipient, amount, fee, total, status, `created_at`). Status is only `PENDING`, `PAID`, `FAILED`, or `CANCELLED`. Sample data of at least 3 customers, 4 recipients, and 10 transfers. Three queries: pending transfers older than 1 hour, this month's totals per customer, and customers who have never sent.
2. **Fee function.** Fix the fee calculation and cover it with unit tests. The API must use that function.
3. **API.** Health check, create a pending transfer, fetch one transfer, cancel a pending transfer, and list a customer's transfers (newest first, optional status filter). Tests for at least two endpoints, including invalid input.
4. **Run it anywhere.** Dockerfile, Compose (API plus database, schema and sample data loaded), environment variables, `.env.example`, and CI that runs the tests.
5. **Presentation.** Only if shortlisted: run the service, create a transfer, reject an invalid one, cancel one, and show the three queries.

## Done so far

The service is a Spring Boot application.

Task 1 is in `schema.sql` and `queries.sql`: 3 customers, 5 recipients, and 11 transfers. Task 2 is `FeeCalculator`, covered by `FeeCalculatorTest`.

```powershell
mvn test
psql -d wiremit -f schema.sql
psql -d wiremit -f queries.sql
```

The API, Docker, and CI are not started.

## Assumptions

- Money is USD, stored as `NUMERIC(12, 2)`. The fee is 3% rounded half up to cents, then raised to USD 2.00 if it is lower. `FeeCalculator` and the database check use that same rule. The total is amount plus fee.
- A transfer's customer must own that recipient.
- "This month" is the database's current calendar month. Every status counts. Customers with nothing this month are left off that report.
- "Never sent" means no transfer in any status. A saved recipient is not a send.
- Sample dates are set when `schema.sql` is loaded, so the queries still match on a fresh database.
