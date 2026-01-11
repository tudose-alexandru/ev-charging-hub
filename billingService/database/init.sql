CREATE DATABASE billing_db;

\connect billing_db;

DROP TABLE IF EXISTS payment_attempt CASCADE;
DROP TABLE IF EXISTS invoice_line CASCADE;
DROP TABLE IF EXISTS invoice CASCADE;
DROP TABLE IF EXISTS session CASCADE;
DROP TABLE IF EXISTS pricing_rule CASCADE;
DROP FUNCTION IF EXISTS get_pricing_rule(VARCHAR, SMALLINT);
DROP FUNCTION IF EXISTS sum_revenue_by_connector_ids(BIGINT[]);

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

CREATE OR REPLACE FUNCTION get_pricing_rule(p_connector_type VARCHAR, p_hour SMALLINT)
RETURNS TABLE (
    id BIGINT,
    connector_type VARCHAR,
    hour SMALLINT,
    price_per_kwh NUMERIC
) AS $$
BEGIN
    RETURN QUERY
    SELECT pr.id, pr.connector_type, pr.hour, pr.price_per_kwh
    FROM pricing_rule pr
    WHERE pr.connector_type = p_connector_type AND pr.hour = p_hour;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION sum_revenue_by_connector_ids(p_connector_ids BIGINT[])
RETURNS NUMERIC
AS $$
DECLARE
    v_total_revenue NUMERIC;
BEGIN
    SELECT SUM(i.amount)
    INTO v_total_revenue
    FROM invoice i
    JOIN session s ON i.session_id = s.id
    WHERE s.connector_id = ANY(p_connector_ids)
      AND i.status = 'PAID';

    RETURN COALESCE(v_total_revenue, 0);
END;
$$ LANGUAGE plpgsql;

-- ============================================================
-- Seed Data
-- ============================================================
INSERT INTO session (id, connector_id, kwh, status, created_at, version)
VALUES (1, 1, 25.5, 'FINISHED', NOW() - INTERVAL '1 day', 1),
       (2, 2, 40.0, 'FINISHED', NOW() - INTERVAL '2 days', 1),
       (3, 1, 15.0, 'FINISHED', NOW() - INTERVAL '3 days', 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO invoice (id, session_id, amount, currency, status, created_at, paid_at, version)
VALUES (1, 1, 51.00, 'EUR', 'PAID', NOW() - INTERVAL '1 day', NOW() - INTERVAL '23 hours', 1),
       (2, 2, 80.00, 'EUR', 'PAID', NOW() - INTERVAL '2 days', NOW() - INTERVAL '47 hours', 1),
       (3, 3, 30.00, 'EUR', 'UNPAID', NOW() - INTERVAL '3 days', NULL, 1)
ON CONFLICT (id) DO NOTHING;
