# Assumptions and Limitations

## Important assumptions

- This is a banking workflow demo, not a real banking or payment-system integration.
- Transfers debit the amount from AurixPay account and save the beneficiary details, but do not send money to an external bank.
- Deposits are simulated and the application uses NPR currency.
- Each customer has one account. Staff access is granted manually for local evaluation.
- PostgreSQL is shared by both backend services, and Kafka runs as a single development broker.
- Swagger UI is used for API testing. Redis is not integrated due to lack of time.

## Main limitations

- There is no real settlement, reconciliation, refund or payment integration.
- There is no transactional outbox, so an event could be missed if the service stops after saving a transfer.
- Security and automated test coverage are suitable for a demo but need strengthening before production use.

## Two improvements

1. Add idempotency keys, transactional outbox and reliable Kafka retry handling.
2. Add stronger security and testing, including rate limiting, controlled staff management, integration tests and end-to-end tests.
