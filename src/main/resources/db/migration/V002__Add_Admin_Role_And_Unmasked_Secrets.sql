-- =====================================================
-- V002: Add Admin Role and Unmasked Secrets Support
-- =====================================================
-- Migration to add user management and unmasked secret storage

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'VIEWER',
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create index on email for faster lookups
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

-- Add unmasked_value column to findings table
ALTER TABLE findings ADD COLUMN IF NOT EXISTS unmasked_value TEXT;

-- Add indexes for new column
CREATE INDEX IF NOT EXISTS idx_findings_unmasked_value ON findings(unmasked_value);

-- Add comment for findings table
COMMENT ON COLUMN findings.masked_value IS 'Safe to display to all users - shows partial value with asterisks';
COMMENT ON COLUMN findings.unmasked_value IS 'Complete secret value - only visible to admin users';
COMMENT ON TABLE users IS 'Application users with role-based access control';
