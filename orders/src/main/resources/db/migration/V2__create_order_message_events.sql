CREATE TABLE orders_message_events
(
    id              UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    payload         TEXT        NOT NULL,
    event_type      VARCHAR(50) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    attempts        INTEGER     NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_attempt_at TIMESTAMPTZ,
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at    TIMESTAMPTZ,
    last_error      TEXT,

    CONSTRAINT chk_orders_message_status
        CHECK (status IN ('PENDING', 'PUBLISHED', 'FAILED')),

    CONSTRAINT chk_orders_message_attempts
        CHECK (attempts >= 0)
);

CREATE INDEX idx_orders_message_events_pending
    ON orders_message_events (status, next_attempt_at, created_at);