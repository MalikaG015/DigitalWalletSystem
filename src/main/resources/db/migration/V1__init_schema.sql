-- Digital Wallet System - Initial Schema

CREATE TABLE users (
    id              UUID            NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ     NOT NULL,
    updated_at      TIMESTAMPTZ     NOT NULL,
    version         BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE wallets (
    id              UUID            NOT NULL,
    user_id         UUID            NOT NULL,
    balance_amount  NUMERIC(19, 4)  NOT NULL DEFAULT 0.0000,
    balance_currency VARCHAR(3)     NOT NULL,
    status          VARCHAR(20)     NOT NULL,
    created_at      TIMESTAMPTZ     NOT NULL,
    updated_at      TIMESTAMPTZ     NOT NULL,
    version         BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_wallets PRIMARY KEY (id),
    CONSTRAINT uq_wallets_user_id UNIQUE (user_id),
    CONSTRAINT fk_wallets_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_wallets_user_id ON wallets (user_id);

CREATE TABLE transactions (
    id                  UUID            NOT NULL,
    wallet_id           UUID            NOT NULL,
    target_wallet_id    UUID,
    type                VARCHAR(20)     NOT NULL,
    status              VARCHAR(20)     NOT NULL,
    amount              NUMERIC(19, 4)  NOT NULL,
    currency            VARCHAR(3)      NOT NULL,
    reference_number    VARCHAR(64)     NOT NULL,
    description         VARCHAR(500),
    failure_reason      VARCHAR(500),
    created_at          TIMESTAMPTZ     NOT NULL,
    updated_at          TIMESTAMPTZ     NOT NULL,
    version             BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT uq_transactions_reference_number UNIQUE (reference_number),
    CONSTRAINT fk_transactions_wallet_id FOREIGN KEY (wallet_id) REFERENCES wallets (id),
    CONSTRAINT fk_transactions_target_wallet_id FOREIGN KEY (target_wallet_id) REFERENCES wallets (id),
    CONSTRAINT chk_transactions_type CHECK (type IN ('CREDIT', 'DEBIT', 'TRANSFER')),
    CONSTRAINT chk_transactions_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'REVERSED'))
);

CREATE INDEX idx_transactions_wallet_id ON transactions (wallet_id);
CREATE INDEX idx_transactions_target_wallet_id ON transactions (target_wallet_id);
CREATE INDEX idx_transactions_reference_number ON transactions (reference_number);

CREATE TABLE transaction_logs (
    id              UUID            NOT NULL,
    transaction_id  UUID            NOT NULL,
    event_type      VARCHAR(50)     NOT NULL,
    message         VARCHAR(1000)   NOT NULL,
    metadata        TEXT,
    created_at      TIMESTAMPTZ     NOT NULL,
    updated_at      TIMESTAMPTZ     NOT NULL,
    version         BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_transaction_logs PRIMARY KEY (id),
    CONSTRAINT fk_transaction_logs_transaction_id FOREIGN KEY (transaction_id) REFERENCES transactions (id)
);

CREATE INDEX idx_transaction_logs_transaction_id ON transaction_logs (transaction_id);
