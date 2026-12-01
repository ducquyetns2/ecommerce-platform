CREATE TABLE outbox_events (
    id varchar(36) NOT NULL CONSTRAINT pk_outbox_events PRIMARY KEY,
    event_id varchar(36) NOT NULL,
    aggregate_type varchar(120) NOT NULL,
    aggregate_id varchar(160) NOT NULL,
    event_type varchar(200) NOT NULL,
    event_version int NOT NULL,
    payload nvarchar(max) NOT NULL,
    status varchar(20) NOT NULL CONSTRAINT df_outbox_status DEFAULT 'PENDING',
    retry_count int NOT NULL CONSTRAINT df_outbox_retry_count DEFAULT 0,
    created_at datetime2(7) NOT NULL,
    published_at datetime2(7) NULL,
    next_retry_at datetime2(7) NULL,
    processing_started_at datetime2(7) NULL,
    lease_until datetime2(7) NULL,
    error_message nvarchar(2000) NULL,
    CONSTRAINT uq_outbox_event_id UNIQUE (event_id),
    CONSTRAINT ck_outbox_status CHECK (status IN ('PENDING', 'PROCESSING', 'PUBLISHED', 'FAILED')),
    CONSTRAINT ck_outbox_retry_count CHECK (retry_count >= 0)
);

CREATE INDEX ix_outbox_claim ON outbox_events (status, next_retry_at, created_at)
    INCLUDE (event_id, aggregate_type, aggregate_id, event_type, event_version, retry_count, lease_until);
CREATE INDEX ix_outbox_published_retention ON outbox_events (status, published_at);

CREATE TABLE processed_events (
    event_id varchar(36) NOT NULL CONSTRAINT pk_processed_events PRIMARY KEY,
    event_type varchar(200) NOT NULL,
    processed_at datetime2(7) NOT NULL
);
