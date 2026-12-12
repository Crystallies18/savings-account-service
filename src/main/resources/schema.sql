CREATE TABLE IF NOT EXISTS branch (
    branch_code VARCHAR(4)  PRIMARY KEY,
    branch_name VARCHAR(60) NOT NULL,
    city        VARCHAR(40) NOT NULL
);

CREATE TABLE IF NOT EXISTS savings_account (
    id              BIGSERIAL      PRIMARY KEY,
    account_number  VARCHAR(10)    NOT NULL UNIQUE,
    customer_name   VARCHAR(80)    NOT NULL,
    branch_code     VARCHAR(4)     NOT NULL REFERENCES branch (branch_code),
    savings_type    VARCHAR(20)    NOT NULL,
    initial_deposit NUMERIC(19, 2) NOT NULL DEFAULT 0,
    opened_at       DATE           NOT NULL,
    active          BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE INDEX IF NOT EXISTS idx_account_branch_opened ON savings_account (branch_code, opened_at, active);