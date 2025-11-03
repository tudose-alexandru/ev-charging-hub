-- ============================================================
-- Billing Service - Database schema (PostgreSQL)
-- FULL RESET: drops everything and recreates with LONG IDs
-- ============================================================

-- Drop all tables (cascade to remove dependencies)
DROP TABLE IF EXISTS idempotency_key CASCADE;
DROP TABLE IF EXISTS outbox CASCADE;
DROP TABLE IF EXISTS payment_attempt CASCADE;
DROP TABLE IF EXISTS invoice_line CASCADE;
DROP TABLE IF EXISTS invoice CASCADE;
DROP TABLE IF EXISTS session CASCADE;
DROP TABLE IF EXISTS pricing_rule CASCADE;

-- ============================================================
-- Pricing rules for kWh by connector and hour
-- ============================================================
CREATE TABLE pricing_rule (
                              id BIGSERIAL PRIMARY KEY,
                              connector_type VARCHAR(50) NOT NULL,
                              hour SMALLINT NOT NULL,
                              price_per_kwh NUMERIC(10,4) NOT NULL
);

-- ============================================================
-- Charging sessions
-- ============================================================
CREATE TABLE session (
                         id BIGSERIAL PRIMARY KEY,
                         reservation_id BIGINT,
                         connector_id BIGINT NOT NULL,
                         kwh NUMERIC(10,4),
                         started_at TIMESTAMPTZ,
                         ended_at TIMESTAMPTZ,
                         status VARCHAR(20) NOT NULL,
                         created_at TIMESTAMPTZ NOT NULL,
                         version BIGINT
);

-- ============================================================
-- Invoices generated from sessions
-- ============================================================
CREATE TABLE invoice (
                         id BIGSERIAL PRIMARY KEY,
                         session_id BIGINT NOT NULL REFERENCES session(id) ON DELETE CASCADE,
                         amount NUMERIC(10,4) NOT NULL,
                         currency VARCHAR(10) NOT NULL,
                         status VARCHAR(20) NOT NULL,
                         created_at TIMESTAMPTZ NOT NULL,
                         paid_at TIMESTAMPTZ,
                         version BIGINT
);

-- ============================================================
-- Invoice lines (hourly breakdown)
-- ============================================================
CREATE TABLE invoice_line (
                              id BIGSERIAL PRIMARY KEY,
                              invoice_id BIGINT NOT NULL REFERENCES invoice(id) ON DELETE CASCADE,
                              hour SMALLINT,
                              kwh NUMERIC(10,4),
                              price_per_kwh NUMERIC(10,4),
                              line_amount NUMERIC(10,4)
);

-- ============================================================
-- Payment attempts for invoices
-- ============================================================
CREATE TABLE payment_attempt (
                                 id BIGSERIAL PRIMARY KEY,
                                 invoice_id BIGINT NOT NULL REFERENCES invoice(id) ON DELETE CASCADE,
                                 status VARCHAR(20) NOT NULL,
                                 amount NUMERIC(10,4) NOT NULL,
                                 provider VARCHAR(50),
                                 payload TEXT,
                                 created_at TIMESTAMPTZ NOT NULL
);

-- ============================================================
-- Outbox for event-driven communication
-- ============================================================
CREATE TABLE outbox (
                        id BIGSERIAL PRIMARY KEY,
                        type VARCHAR(100) NOT NULL,
                        payload TEXT NOT NULL,
                        created_at TIMESTAMPTZ NOT NULL,
                        published_at TIMESTAMPTZ
);

-- ============================================================
-- Idempotency keys for safe retries
-- ============================================================
CREATE TABLE idempotency_key (
                                 key VARCHAR(128) PRIMARY KEY,
                                 response TEXT NOT NULL,
                                 created_at TIMESTAMPTZ NOT NULL
);

-- ============================================================
-- Enumerations stored as VARCHAR in tables:
-- SessionStatus:  'OPEN', 'CLOSED'
-- InvoiceStatus:  'OPEN', 'PAID', 'VOID'
-- PaymentStatus:  'PENDING', 'SUCCESS', 'FAILED'
-- ============================================================

-- Useful indexes
CREATE INDEX idx_session_status ON session(status);
CREATE INDEX idx_invoice_status ON invoice(status);
CREATE INDEX idx_payment_status ON payment_attempt(status);
CREATE INDEX idx_outbox_type ON outbox(type);
