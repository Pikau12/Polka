BEGIN;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS email_verification_required BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS email_verified_at TIMESTAMPTZ;

CREATE TABLE IF NOT EXISTS email_verifications (
    id VARCHAR(43) PRIMARY KEY CHECK (id ~ '^[A-Za-z0-9_-]{43}$'),
    user_id BIGINT NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    email non_empty_varchar_255 NOT NULL,
    code_hash BYTEA,
    sent_at TIMESTAMPTZ NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL CHECK (expires_at > sent_at),
    attempts INTEGER NOT NULL DEFAULT 0 CHECK (attempts >= 0),
    used_at TIMESTAMPTZ,
    sent_count INTEGER NOT NULL CHECK (sent_count > 0),
    send_window_started_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_email_verification_code
        CHECK ((code_hash IS NOT NULL AND octet_length(code_hash) = 32)
            OR (code_hash IS NULL AND used_at IS NOT NULL))
);

COMMIT;
