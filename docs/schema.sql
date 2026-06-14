-- ============================================================
-- Password Security Intelligence Platform
-- PostgreSQL Schema — Neon PostgreSQL Compatible
-- ============================================================

-- Create extension for UUID support (optional)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(50) UNIQUE NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);

-- ============================================================
-- TABLE: password_history
-- ============================================================
CREATE TABLE IF NOT EXISTS password_history (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    password_hash   VARCHAR(255) NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ph_user_id ON password_history(user_id);
CREATE INDEX idx_ph_created_at ON password_history(created_at DESC);

-- ============================================================
-- TABLE: password_analysis_logs
-- ============================================================
CREATE TABLE IF NOT EXISTS password_analysis_logs (
    id                  BIGSERIAL PRIMARY KEY,
    score               INTEGER NOT NULL CHECK (score >= 0 AND score <= 100),
    entropy             DOUBLE PRECISION NOT NULL,
    strength            VARCHAR(20) NOT NULL,
    weaknesses          VARCHAR(500),
    has_upper           BOOLEAN DEFAULT FALSE,
    has_lower           BOOLEAN DEFAULT FALSE,
    has_digit           BOOLEAN DEFAULT FALSE,
    has_special         BOOLEAN DEFAULT FALSE,
    password_length     INTEGER,
    is_compromised      BOOLEAN DEFAULT FALSE,
    analysis_timestamp  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pal_strength ON password_analysis_logs(strength);
CREATE INDEX idx_pal_score ON password_analysis_logs(score);
CREATE INDEX idx_pal_timestamp ON password_analysis_logs(analysis_timestamp DESC);

-- ============================================================
-- TABLE: breach_logs
-- ============================================================
CREATE TABLE IF NOT EXISTS breach_logs (
    id              BIGSERIAL PRIMARY KEY,
    password_hash   VARCHAR(255) NOT NULL,
    breach_count    BIGINT DEFAULT 0,
    risk_level      VARCHAR(20),
    checked_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bl_hash ON breach_logs(password_hash);
CREATE INDEX idx_bl_checked_at ON breach_logs(checked_at DESC);

-- ============================================================
-- Sample seed data
-- ============================================================
INSERT INTO users (username, email) VALUES
    ('demo_user', 'demo@example.com'),
    ('test_user', 'test@example.com')
ON CONFLICT DO NOTHING;
