-- Wiremit transfers reports.
-- Run after schema.sql:
--   psql -d wiremit -f queries.sql
--
-- Assumptions:
-- * (a) "Older than 1 hour" is based on the database clock at query time.
-- * (b) "This month" is the current calendar month in the database timezone.
--   Every status counts. Customers with no transfers this month are omitted.
-- * (c) "Never sent" means the customer has no transfer in any status.
--   A saved recipient does not count as a send.

-- (a) PENDING transfers older than 1 hour, with customer and recipient names.
SELECT
    t.id AS transfer_id,
    c.full_name AS customer_name,
    r.full_name AS recipient_name,
    t.amount,
    t.created_at
FROM transfers AS t
JOIN customers AS c ON c.id = t.customer_id
JOIN recipients AS r ON r.id = t.recipient_id
WHERE t.status = 'PENDING'
  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'
ORDER BY t.created_at;

-- (b) Total amount and total fees per customer for this month, highest amount first.
SELECT
    c.id AS customer_id,
    c.full_name AS customer_name,
    SUM(t.amount) AS total_amount,
    SUM(t.fee) AS total_fees
FROM transfers AS t
JOIN customers AS c ON c.id = t.customer_id
WHERE t.created_at >= date_trunc('month', CURRENT_TIMESTAMP)
  AND t.created_at < date_trunc('month', CURRENT_TIMESTAMP) + INTERVAL '1 month'
GROUP BY c.id, c.full_name
ORDER BY total_amount DESC, c.full_name;

-- (c) Customers who have never sent a transfer.
SELECT
    c.id AS customer_id,
    c.full_name AS customer_name,
    c.email
FROM customers AS c
WHERE NOT EXISTS (
    SELECT 1
    FROM transfers AS t
    WHERE t.customer_id = c.id
)
ORDER BY c.id;
