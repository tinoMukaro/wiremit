BEGIN;

CREATE TABLE customers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(254) NOT NULL UNIQUE
);

CREATE TABLE recipients (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    name VARCHAR(120) NOT NULL,

    CONSTRAINT uq_recipient_owner
        UNIQUE (id, customer_id)
);

CREATE TABLE transfers (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    recipient_id BIGINT NOT NULL,

    amount NUMERIC(12, 2) NOT NULL,
    fee NUMERIC(12, 2) NOT NULL,
    total NUMERIC(12, 2) NOT NULL,

    status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_transfer_amount
        CHECK (amount BETWEEN 10.00 AND 1000.00),

    CONSTRAINT chk_transfer_fee
        CHECK (fee >= 2.00),

    CONSTRAINT chk_transfer_total
        CHECK (total = amount + fee),

    CONSTRAINT chk_transfer_status
        CHECK (status IN ('PENDING', 'PAID', 'FAILED', 'CANCELLED')),

    CONSTRAINT fk_transfer_recipient_owner
        FOREIGN KEY (recipient_id, customer_id)
        REFERENCES recipients(id, customer_id)
);

COMMIT;