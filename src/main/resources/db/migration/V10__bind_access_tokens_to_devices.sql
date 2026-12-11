DELETE FROM access_tokens;

ALTER TABLE access_tokens
    ADD COLUMN device_id UUID NOT NULL REFERENCES devices (id) ON DELETE CASCADE;

CREATE INDEX idx_access_tokens_device_id ON access_tokens (device_id);
