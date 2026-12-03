CREATE TABLE outbox_events (
    event_id varchar(36) NOT NULL CONSTRAINT pk_outbox_events PRIMARY KEY,
    aggregate_type varchar(120) NOT NULL,
    aggregate_id varchar(160) NOT NULL,
    topic varchar(200) NOT NULL,
    payload text NOT NULL,
    status varchar(20) NOT NULL CONSTRAINT df_outbox_status DEFAULT 'PENDING',
    retry_count int NOT NULL CONSTRAINT df_outbox_retry_count DEFAULT 0,
    next_retry_at timestamptz(7) NULL,
    created_at timestamptz(7) NOT NULL,
    published_at timestamptz(7) NULL,
    locked_until timestamptz(7) NULL,
    CONSTRAINT ck_outbox_status CHECK (status IN ('PENDING', 'PROCESSING', 'PUBLISHED', 'FAILED')),
    CONSTRAINT ck_outbox_retry_count CHECK (retry_count >= 0)
);

CREATE INDEX ix_outbox_claim ON outbox_events (status, next_retry_at, created_at)
    INCLUDE (event_id, aggregate_type, aggregate_id, topic, retry_count, locked_until);
CREATE INDEX ix_outbox_published_retention ON outbox_events (status, published_at);

CREATE TABLE processed_events (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_id varchar(36) NOT NULL,
    consumer_name varchar(200) NOT NULL,
    processed_at timestamptz(7) NOT NULL,
    CONSTRAINT uk_processed_event UNIQUE (event_id, consumer_name)
);
