CREATE DATABASE reservation_db;

\connect reservation_db;

-- Drop tables if they exist (in correct order due to foreign key constraints)
DROP TABLE IF EXISTS reservation_audit_entity;
DROP TABLE IF EXISTS reservation_hold_entity;
DROP TABLE IF EXISTS reservation_entity;

-- Create reservation_entity table
CREATE TABLE reservation_entity (
                                    id BIGSERIAL PRIMARY KEY,
                                    user_id BIGINT NOT NULL,
                                    connector_id BIGINT NOT NULL,
                                    start_ts TIMESTAMP WITH TIME ZONE NOT NULL,
                                    end_ts TIMESTAMP WITH TIME ZONE NOT NULL,
                                    status VARCHAR(50) NOT NULL,
                                    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Create indexes for reservation_entity
CREATE INDEX idx_reservation_user_id ON reservation_entity(user_id);
CREATE INDEX idx_reservation_connector_id ON reservation_entity(connector_id);
CREATE INDEX idx_reservation_status ON reservation_entity(status);
CREATE INDEX idx_reservation_start_ts ON reservation_entity(start_ts);
CREATE INDEX idx_reservation_end_ts ON reservation_entity(end_ts);
CREATE INDEX idx_reservation_connector_status ON reservation_entity(connector_id, status);

-- Create reservation_audit_entity table
CREATE TABLE reservation_audit_entity (
                                          id BIGSERIAL PRIMARY KEY,
                                          reservation_id BIGINT NOT NULL,
                                          old_status VARCHAR(50),
                                          new_status VARCHAR(50) NOT NULL,
                                          changed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Create indexes for reservation_audit_entity
CREATE INDEX idx_audit_reservation_id ON reservation_audit_entity(reservation_id);
CREATE INDEX idx_audit_changed_at ON reservation_audit_entity(changed_at);

-- Create reservation_hold_entity table
CREATE TABLE reservation_hold_entity (
                                         id BIGSERIAL PRIMARY KEY,
                                         user_id BIGINT NOT NULL,
                                         connector_id BIGINT NOT NULL,
                                         start_ts TIMESTAMP WITH TIME ZONE NOT NULL,
                                         end_ts TIMESTAMP WITH TIME ZONE NOT NULL,
                                         expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);

-- Create indexes for reservation_hold_entity
CREATE INDEX idx_hold_user_id ON reservation_hold_entity(user_id);
CREATE INDEX idx_hold_connector_id ON reservation_hold_entity(connector_id);
CREATE INDEX idx_hold_expires_at ON reservation_hold_entity(expires_at);
CREATE INDEX idx_hold_user_connector ON reservation_hold_entity(user_id, connector_id);

-- Insert sample data for reservation_entity
INSERT INTO reservation_entity (user_id, connector_id, start_ts, end_ts, status, created_at, updated_at) VALUES
                                                                                                             (1, 1, '2025-11-05 10:00:00+00', '2025-11-05 11:00:00+00', 'CONFIRMED', NOW(), NOW()),
                                                                                                             (1, 2, '2025-11-06 14:00:00+00', '2025-11-06 15:00:00+00', 'PENDING', NOW(), NOW()),
                                                                                                             (2, 1, '2025-11-07 09:00:00+00', '2025-11-07 10:30:00+00', 'CONFIRMED', NOW(), NOW()),
                                                                                                             (3, 3, '2025-11-05 16:00:00+00', '2025-11-05 17:00:00+00', 'CANCELLED', NOW(), NOW());

-- Insert sample data for reservation_audit_entity
INSERT INTO reservation_audit_entity (reservation_id, old_status, new_status, changed_at) VALUES
                                                                                              (1, 'PENDING', 'CONFIRMED', NOW() - INTERVAL '1 hour'),
                                                                                              (4, 'PENDING', 'CONFIRMED', NOW() - INTERVAL '2 hours'),
                                                                                              (4, 'CONFIRMED', 'CANCELLED', NOW() - INTERVAL '30 minutes');

-- Insert sample data for reservation_hold_entity
INSERT INTO reservation_hold_entity (user_id, connector_id, start_ts, end_ts, expires_at) VALUES
                                                                                              (1, 4, '2025-11-08 12:00:00+00', '2025-11-08 13:00:00+00', NOW() + INTERVAL '15 minutes'),
                                                                                              (2, 5, '2025-11-09 15:00:00+00', '2025-11-09 16:30:00+00', NOW() + INTERVAL '10 minutes');