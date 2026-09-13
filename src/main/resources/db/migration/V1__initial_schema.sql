CREATE TABLE rate_limit_policies (
    id UUID PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE,
    capacity BIGINT NOT NULL CHECK (capacity > 0),
    refill_rate DOUBLE PRECISION NOT NULL CHECK (refill_rate > 0),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE api_clients (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    key_hash VARCHAR(64) NOT NULL UNIQUE,
    key_prefix VARCHAR(16) NOT NULL,
    policy_id UUID NOT NULL REFERENCES rate_limit_policies(id),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    last_used_at TIMESTAMPTZ
);

CREATE INDEX idx_client_policy ON api_clients(policy_id);
CREATE INDEX idx_policy_name ON rate_limit_policies(name);
