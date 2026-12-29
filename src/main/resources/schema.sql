CREATE TABLE IF NOT EXISTS accounts (
    account_number VARCHAR(10) PRIMARY KEY,
    account_type   VARCHAR(20) NOT NULL,
    owner_name     VARCHAR(100) NOT NULL,
    balance        DOUBLE PRECISION NOT NULL,
    account_limit  DOUBLE PRECISION NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS transfers (
    id          BIGSERIAL PRIMARY KEY,
    from_number VARCHAR(10) NOT NULL,
    to_number   VARCHAR(10) NOT NULL,
    amount      DOUBLE PRECISION NOT NULL,
    status      VARCHAR(20) NOT NULL,
    created_at  TIMESTAMP NOT NULL
);
