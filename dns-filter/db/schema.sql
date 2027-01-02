CREATE TABLE queries (
    id          BIGSERIAL PRIMARY KEY,
    queried_at  TIMESTAMPTZ NOT NULL,
    client      VARCHAR(45) NOT NULL,
    domain      VARCHAR(1024) NOT NULL,
    record_type VARCHAR(20) NOT NULL,
    result      VARCHAR(10) NOT NULL,
    reason      VARCHAR(10),
    rule        VARCHAR(1024),
    score       DOUBLE PRECISION
);

CREATE INDEX idx_queries_queried_at ON queries (queried_at);

CREATE TABLE domain_rules (
    id         BIGSERIAL PRIMARY KEY,
    domain     VARCHAR(253) NOT NULL UNIQUE,
    action     VARCHAR(5) NOT NULL CHECK (action IN ('ALLOW', 'BLOCK')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE feeds (
    name         VARCHAR(100) PRIMARY KEY,
    url          VARCHAR(500) NOT NULL,
    domain_count INTEGER NOT NULL,
    updated_at   TIMESTAMPTZ NOT NULL
);

INSERT INTO domain_rules (domain, action) VALUES
    ('example.net', 'BLOCK'),
    ('www.example.net', 'ALLOW');
