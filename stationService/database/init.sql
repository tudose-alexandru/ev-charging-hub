CREATE DATABASE station_db;

\connect station_db;

-- ============================================================
-- Station Service - Database schema (PostgreSQL)
-- FULL RESET: drops everything and recreates with LONG IDs
-- ============================================================

-- Drop all tables (cascade to remove dependencies)
DROP TABLE IF EXISTS station_audits CASCADE;
DROP TABLE IF EXISTS connectors CASCADE;
DROP TABLE IF EXISTS stations CASCADE;

-- ============================================================
-- Charging stations
-- ============================================================
CREATE TABLE stations (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          latitude NUMERIC(10, 7) NOT NULL,
                          longitude NUMERIC(10, 7) NOT NULL,
                          location VARCHAR(255) NOT NULL
);

-- ============================================================
-- Connectors at each station
-- ============================================================
CREATE TABLE connectors (
                            id BIGSERIAL PRIMARY KEY,
                            station_id BIGINT NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
                            type VARCHAR(50) NOT NULL,
                            status VARCHAR(20) NOT NULL,
                            last_updated TIMESTAMPTZ NOT NULL
);

-- ============================================================
-- Audit log for connector status changes
-- ============================================================
CREATE TABLE station_audits (
                                id BIGSERIAL PRIMARY KEY,
                                connector_id BIGINT NOT NULL,
                                station_id BIGINT NOT NULL,
                                old_status VARCHAR(20) NOT NULL,
                                new_status VARCHAR(20) NOT NULL,
                                changed_at TIMESTAMPTZ NOT NULL
);

-- ============================================================
-- Enumerations stored as VARCHAR in tables:
-- ConnectorStatus:  'AVAILABLE', 'IN_USE', 'FAULTED', 'OFFLINE'
-- ============================================================

-- Useful indexes
CREATE INDEX idx_station_name ON stations(name);
CREATE INDEX idx_connector_station_id ON connectors(station_id);
CREATE INDEX idx_connector_status ON connectors(status);
CREATE INDEX idx_audit_connector_id ON station_audits(connector_id);
CREATE INDEX idx_audit_station_id ON station_audits(station_id);

-- ============================================================
-- Seed Data
-- ============================================================
INSERT INTO stations (id, name, latitude, longitude, location) 
VALUES (1, 'Main Station', 45.4642, 9.1900, 'Milan, Italy')
ON CONFLICT (id) DO NOTHING;

INSERT INTO connectors (id, station_id, type, status, last_updated)
VALUES (1, 1, 'Type 2', 'AVAILABLE', NOW()),
       (2, 1, 'CCS', 'AVAILABLE', NOW())
ON CONFLICT (id) DO NOTHING;