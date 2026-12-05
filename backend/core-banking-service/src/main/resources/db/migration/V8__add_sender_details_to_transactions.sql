ALTER TABLE transactions
    ADD COLUMN sender_name VARCHAR(120),
    ADD COLUMN sender_account_number VARCHAR(255);

UPDATE transactions t
SET
    sender_name = u.full_name,
    sender_account_number = a.account_number
    FROM accounts a
JOIN users u ON u.id = a.user_id
WHERE t.sender_account_id = a.id;

ALTER TABLE transactions
    ALTER COLUMN sender_name SET NOT NULL,
ALTER COLUMN sender_account_number SET NOT NULL;