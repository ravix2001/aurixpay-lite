CREATE TABLE transactions
(
    id                         UUID PRIMARY KEY,
    reference                  VARCHAR(50)    NOT NULL UNIQUE,
    sender_account_id          UUID           NOT NULL,
    sender_name                VARCHAR(120)   NOT NULL,
    sender_account_number      VARCHAR(30)    NOT NULL,
    beneficiary_id             UUID,
    beneficiary_name           VARCHAR(120)   NOT NULL,
    beneficiary_account_number VARCHAR(30)    NOT NULL,
    amount                     NUMERIC(19, 2) NOT NULL,
    status                     VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    description                VARCHAR(255),
    created_at                 TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transactions_sender
        FOREIGN KEY (sender_account_id)
            REFERENCES accounts (id),

    CONSTRAINT fk_transactions_beneficiary
        FOREIGN KEY (beneficiary_id)
            REFERENCES beneficiaries (id)
            ON DELETE SET NULL,

    CONSTRAINT chk_transactions_amount
        CHECK (amount > 0),

    CONSTRAINT chk_transactions_status
        CHECK (status IN ('PENDING', 'COMPLETED', 'FLAGGED', 'REJECTED'))
);

CREATE INDEX idx_transactions_sender_created
    ON transactions (sender_account_id, created_at DESC);

CREATE INDEX idx_transactions_status_created
    ON transactions (status, created_at DESC);

CREATE INDEX idx_transactions_created
    ON transactions (created_at DESC);