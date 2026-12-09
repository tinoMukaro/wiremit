SET TIME ZONE 'UTC';

-- 1. PENDING transfers older than one hour, oldest first.
SELECT
    t.id AS transfer_id,
    c.name AS customer_name,
    r.name AS recipient_name,
    t.amount,
    t.created_at
FROM transfers t
JOIN customers c ON c.id = t.customer_id
JOIN recipients r ON r.id = t.recipient_id
WHERE t.status = 'PENDING'
  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'
ORDER BY t.created_at ASC, t.id ASC;


-- 2. Total amount and fees per customer this month.
-- Includes customers with zero transfers this month.
SELECT
    c.id AS customer_id,
    c.name AS customer_name,
    COALESCE(SUM(t.amount), 0.00) AS total_amount,
    COALESCE(SUM(t.fee), 0.00) AS total_fees
FROM customers c
LEFT JOIN transfers t
    ON t.customer_id = c.id
    AND t.created_at >= DATE_TRUNC('month', CURRENT_TIMESTAMP)
    AND t.created_at < DATE_TRUNC('month', CURRENT_TIMESTAMP)
                      + INTERVAL '1 month'
GROUP BY c.id, c.name
ORDER BY total_amount DESC, c.id ASC;


-- 3. Customers with no transfer records at all.
SELECT
    c.id,
    c.name,
    c.email
FROM customers c
WHERE NOT EXISTS (
    SELECT 1
    FROM transfers t
    WHERE t.customer_id = c.id
)
ORDER BY c.id ASC;