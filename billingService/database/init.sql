CREATE DATABASE billing_db;

\connect billing_db;

DROP TABLE IF EXISTS payment_attempt CASCADE;
DROP TABLE IF EXISTS invoice_line CASCADE;
DROP TABLE IF EXISTS invoice CASCADE;
DROP TABLE IF EXISTS session CASCADE;
DROP TABLE IF EXISTS pricing_rule CASCADE;

CREATE TABLE pricing_rule
(
    id BIGSERIAL PRIMARY KEY,
    connector_type VARCHAR(50)    NOT NULL,
    hour           SMALLINT       NOT NULL,
    price_per_kwh  NUMERIC(10, 4) NOT NULL
);

CREATE TABLE session
(
    id BIGSERIAL PRIMARY KEY,
    reservation_id BIGINT,
    connector_id   BIGINT      NOT NULL,
    kwh            NUMERIC(10, 4),
    started_at TIMESTAMPTZ,
    ended_at TIMESTAMPTZ,
    status         VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    version        BIGINT
);

CREATE TABLE invoice
(
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT         NOT NULL REFERENCES session (id) ON DELETE CASCADE,
    amount     NUMERIC(10, 4) NOT NULL,
    currency   VARCHAR(10)    NOT NULL,
    status     VARCHAR(20)    NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    paid_at TIMESTAMPTZ,
    version    BIGINT
);

CREATE TABLE invoice_line
(
    id BIGSERIAL PRIMARY KEY,
    invoice_id    BIGINT NOT NULL REFERENCES invoice (id) ON DELETE CASCADE,
    hour          SMALLINT,
    kwh           NUMERIC(10, 4),
    price_per_kwh NUMERIC(10, 4),
    line_amount   NUMERIC(10, 4)
);

CREATE TABLE payment_attempt
(
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT         NOT NULL REFERENCES invoice (id) ON DELETE CASCADE,
    status     VARCHAR(20)    NOT NULL,
    amount     NUMERIC(10, 4) NOT NULL,
    provider   VARCHAR(50),
    payload    TEXT,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_session_status ON session (status);
CREATE INDEX idx_invoice_status ON invoice (status);
CREATE INDEX idx_payment_status ON payment_attempt (status);
