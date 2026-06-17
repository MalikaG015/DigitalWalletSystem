-- Add authentication and authorization fields to users

ALTER TABLE users
    ADD COLUMN password_hash VARCHAR(255),
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER';

ALTER TABLE users
    ADD CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'));

CREATE INDEX idx_users_role ON users (role);

-- Existing users without passwords cannot authenticate until reset
UPDATE users SET password_hash = NULL WHERE password_hash IS NULL;
