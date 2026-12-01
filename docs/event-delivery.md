# Event delivery: SQL Server outbox and Kafka

## Repository fit

This repository currently builds as one Spring Boot application rather than a Maven multi-module project. The implementation keeps that build shape and adds separate `event_contract`, `infrastructure.outbox`, `infrastructure.consumer`, and `modules.notify` packages. Creating a second Maven module now would add build/module boundaries the codebase does not yet have.

The database is SQL Server. Flyway migration `V1__create_event_delivery_tables.sql` creates the two delivery tables. Existing databases without a Flyway history are baselined at version 0 so V1 can run. Hibernate validates the schema outside `dev`; the existing development profile uses `update` to preserve the application's current local schema workflow. `create-drop` has been removed because it destroys application and outbox data on shutdown.

## Registration transaction and event lifecycle

`AuthService.register` creates the credential, profile, role, verification OTP, and `auth.email-verification-requested` outbox row in one SQL Server transaction. `OutboxWriter` uses `Propagation.MANDATORY`, so it fails if called without that transaction. JSON serialization and AES-GCM encryption happen before the outbox insert; any failure propagates and rolls back registration. The OTP stays hashed in the OTP table and the copy needed by the mailer is encrypted in the outbox payload using the required 32-byte `OUTBOX_ENCRYPTION_KEY`.

The relay claims batches in a short SQL Server transaction using `UPDLOCK`, `READPAST`, and `ROWLOCK`, commits the claim, then sends asynchronously to Kafka with `aggregateId` as the record key. A completion callback marks the row `PUBLISHED` only after the broker acknowledges. Failure records the error, increments retry count, and sets exponential backoff with jitter. The maximum is configurable. Expired `PROCESSING` leases become retryable `FAILED` rows. Rows past the retry limit remain `FAILED`; they are never automatically deleted. Earlier unpublished rows for an aggregate block later rows to preserve per-aggregate order across app instances.

The delivery promise is **at least once**. If Kafka accepts a message and the app exits before recording `PUBLISHED`, the event is sent again after lease expiry. Producer idempotence reduces duplicate records within supported producer retry behavior; it does not provide application-level exactly-once processing. Consumers deduplicate using the stable `eventId` in `processed_events` and save that marker in the same database transaction as the event handler.

The notification handler sends SMTP mail, an external side effect that cannot share the SQL transaction. If SMTP accepts a message and the database transaction then fails, that email can be sent again when Kafka retries. Production email workflows that require stronger control should first persist a notification job in the same consumer transaction and send it from a second relay with a provider idempotency key where supported.

## Contract and versioning

Kafka records use the immutable `EventEnvelope`: `eventId`, stable `eventType`, `eventVersion`, `aggregateType`, `aggregateId`, `occurredAt`, and a JSON payload. Do not serialize JPA entities or include password hashes, passwords, access/refresh tokens, or other authentication secrets. To evolve an event, add a new version and compatible handler. Keep the old handler while old records or retained topics can still contain the previous version; consumers route on the `(eventType, eventVersion)` pair.

## States and operations

| State | Meaning |
| --- | --- |
| `PENDING` | Newly committed and ready to claim. |
| `PROCESSING` | Claimed with a lease; Kafka send is in progress. |
| `PUBLISHED` | Kafka acknowledged the record. Eligible for retention cleanup. |
| `FAILED` | Last attempt failed. Retried after `next_retry_at` until the configured limit; then retained for operator action. |

Inspect queues with SQL Server:

```sql
SELECT status, COUNT_BIG(*) AS event_count,
       MIN(created_at) AS oldest_created_at
FROM outbox_events
GROUP BY status;

SELECT event_id, aggregate_type, aggregate_id, event_type, retry_count,
       next_retry_at, error_message, created_at
FROM outbox_events
WHERE status = 'FAILED'
ORDER BY created_at;
```

After correcting the cause, an operator can explicitly requeue one failed row:

```sql
UPDATE outbox_events
SET status = 'PENDING', retry_count = 0, next_retry_at = SYSUTCDATETIME(),
    error_message = NULL, processing_started_at = NULL, lease_until = NULL
WHERE event_id = '<event-uuid>' AND status = 'FAILED';
```

The scheduled cleanup deletes only `PUBLISHED` rows older than `app.outbox.retention-days` (30 days by default), in batches of 1,000. Failed rows and consumer idempotency records are retained for investigation and replay safety. Plan archival and processed-event retention against the longest permitted Kafka/DLT replay window before enabling a purge.

## Kafka and local development

`spring.kafka.*` configures JSON-as-String records, `acks=all`, producer idempotence, bounded in-flight requests, manual offset commit by record, and `read_committed`. Topics are created by Spring Kafka: `ecommerce.events.v1` and `ecommerce.events.v1.dlt`, three partitions and replication factor 1 by default. Use at least three replicas and appropriate broker `min.insync.replicas` in a multi-broker production cluster. Host clients use `localhost:29092`; the app container uses `kafka:9092`. Configure `KAFKA_SECURITY_PROTOCOL`, SASL mechanism, and JAAS config from a secret store in production; local Compose defaults to plaintext.

PowerShell local setup (provide an SMTP service separately if you want to receive mail):

```powershell
$env:DATABASE_PASSWORD = '<strong SQL Server password>'
$env:JWT_SECRET_KEY = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:OUTBOX_ENCRYPTION_KEY = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:DATABASE_URL = 'localhost:1433'
$env:DATABASE_NAME = 'ecommerce_platform'
$env:DATABASE_USER = 'sa'
$env:SEVER_PORT = '9880'
$env:CLIENT_HOST = 'http://localhost:9881'
$env:JWT_ACCESS_TOKEN_EXPIRATION = '30'
$env:JWT_REFRESH_TOKEN_EXPIRATION = '4'
$env:JWT_ADDITIONAL_VALIDITY_MILLIS = '2'
$env:OTP_EXPIRATION = '5'
$env:FILE_UPLOAD_STORAGE_LOCATION = './upload'
docker compose up -d sql-server redis kafka
```

Create the `ecommerce_platform` database in SQL Server if it does not already exist, then start the app from the host with `./mvnw.cmd spring-boot:run`. For Compose, use the same required secrets in the environment and start with `docker compose up --build`; the `container` profile uses service DNS names. The SQL Server image EULA must be accepted separately under Microsoft's image terms.

## Configuration and observability

Outbox batch size, poll delay, lease length, retry limit, backoff bounds, and retention are `app.outbox.*` properties. Database gauges and publish/retry counters are exposed through Micrometer at `/actuator/metrics`: `outbox.events` tagged by state, `outbox.pending.oldest.age`, `outbox.publish`, and `outbox.retry`. Kafka consumer processing logs include event ID, aggregate ID, and type, never the serialized payload. Check DLT backlog with Kafka's consumer group/topic tooling; the DLT retains original records for investigation.

## Operational cautions

- Preserve `OUTBOX_ENCRYPTION_KEY` across restarts and backups. Rotating it requires a planned re-encryption migration for unpublished rows; losing it makes encrypted pending payloads unreadable.
- Keep transport encryption enabled between application and Kafka, and use TLS for SQL Server in production.
- `spring.jpa.hibernate.ddl-auto=validate` is the production default. Existing application tables still need an established migration baseline; this change only adds the event-delivery schema and does not invent migrations for the rest of the database.
- SMTP is not provisioned in Compose. Set SMTP host, port, and credentials before using registration email in a real environment.
- SQL Server/Kafka concurrency coverage runs with Testcontainers; the lightweight H2 test only smoke-loads the Spring context and does not validate SQL Server locking.
