CREATE TABLE devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    jkt VARCHAR(43) NOT NULL,
    user_agent VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT devices_jkt_length CHECK (char_length(jkt) = 43),
    CONSTRAINT devices_user_jkt_unique UNIQUE (user_id, jkt)
);

CREATE INDEX devices_last_seen_at_idx ON devices (last_seen_at);

CREATE TABLE dpop_proof_jtis (
    jkt VARCHAR(43) NOT NULL,
    jti VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (jkt, jti)
);

CREATE INDEX dpop_proof_jtis_expires_at_idx ON dpop_proof_jtis (expires_at);
