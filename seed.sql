BEGIN;

INSERT INTO customers (name, email)
VALUES
    ('Alice Moyo', 'alice@example.com'),
    ('Brian Dube', 'brian@example.com'),
    ('Chipo Ncube', 'chipo@example.com');

INSERT INTO recipients (customer_id, name)
SELECT c.id, sample.recipient_name
FROM (
    VALUES
        ('alice@example.com', 'Mary Ndlovu'),
        ('alice@example.com', 'Tendai Moyo'),
        ('brian@example.com', 'Peter Dube'),
        ('brian@example.com', 'Sarah Ncube')
) AS sample(customer_email, recipient_name)
JOIN customers c ON c.email = sample.customer_email;

INSERT INTO transfers (
    customer_id, recipient_id, amount, fee, total, status, created_at
)
SELECT
    c.id,
    r.id,
    sample.amount,
    sample.fee,
    sample.amount + sample.fee,
    sample.status,
    sample.created_at
FROM (
    VALUES
        ('alice@example.com', 'Mary Ndlovu',
         10.00, 2.00, 'PENDING',
         CURRENT_TIMESTAMP - INTERVAL '2 hours'),

        ('alice@example.com', 'Tendai Moyo',
         50.00, 2.00, 'PAID',
         CURRENT_TIMESTAMP - INTERVAL '1 day'),

        ('alice@example.com', 'Mary Ndlovu',
         66.67, 2.00, 'FAILED',
         CURRENT_TIMESTAMP - INTERVAL '2 days'),

        ('alice@example.com', 'Tendai Moyo',
         100.00, 3.00, 'CANCELLED',
         CURRENT_TIMESTAMP - INTERVAL '3 days'),

        ('alice@example.com', 'Mary Ndlovu',
         1000.00, 30.00, 'PAID',
         DATE_TRUNC('month', CURRENT_TIMESTAMP) - INTERVAL '1 day'),

        ('brian@example.com', 'Peter Dube',
         250.00, 7.50, 'PENDING',
         CURRENT_TIMESTAMP - INTERVAL '30 minutes'),

        ('brian@example.com', 'Sarah Ncube',
         20.00, 2.00, 'PENDING',
         CURRENT_TIMESTAMP - INTERVAL '3 hours'),

        ('brian@example.com', 'Peter Dube',
         75.00, 2.25, 'PAID',
         CURRENT_TIMESTAMP - INTERVAL '4 days'),

        ('brian@example.com', 'Sarah Ncube',
         500.00, 15.00, 'FAILED',
         CURRENT_TIMESTAMP - INTERVAL '5 days'),

        ('brian@example.com', 'Peter Dube',
         200.00, 6.00, 'PAID',
         DATE_TRUNC('month', CURRENT_TIMESTAMP) - INTERVAL '2 days')
) AS sample(
    customer_email, recipient_name, amount, fee, status, created_at
)
JOIN customers c ON c.email = sample.customer_email
JOIN recipients r
    ON r.customer_id = c.id
    AND r.name = sample.recipient_name;

COMMIT;