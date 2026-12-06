CREATE TABLE audit_logs(
    id            UUID PRIMARY KEY,
    event_id      UUID         NOT NULL UNIQUE,
    actor_user_id UUID,
    action        VARCHAR(100) NOT NULL,
    entity_type   VARCHAR(80)  NOT NULL,
    entity_id     UUID,
    created_at    TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_audit_entity
    ON audit_logs (entity_type, entity_id);

CREATE INDEX idx_audit_created
    ON audit_logs (created_at DESC);