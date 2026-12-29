CREATE TABLE IF NOT EXISTS accounts (
    account_number VARCHAR(10) PRIMARY KEY,
    account_type   VARCHAR(20) NOT NULL,
    owner_name     VARCHAR(100) NOT NULL,
    balance        DOUBLE PRECISION NOT NULL,
    account_limit  DOUBLE PRECISION NOT NULL DEFAULT 0
);
