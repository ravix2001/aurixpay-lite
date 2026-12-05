CREATE TABLE beneficiaries (
    id UUID PRIMARY KEY,
    owner_user_id UUID NOT NULL,
    beneficiary_name VARCHAR(120) NOT NULL,
    account_number VARCHAR(30) NOT NULL,
    bank_name VARCHAR(120) NOT NULL,
    nickname VARCHAR(80),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_beneficiaries_owner
        FOREIGN KEY (owner_user_id)
            REFERENCES users(id)
            ON DELETE CASCADE
);

CREATE INDEX idx_beneficiaries_owner
    ON beneficiaries(owner_user_id);
