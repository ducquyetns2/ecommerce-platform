package com.ducquyet.ecommerce_platform.infrustructure.outbox.repository;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class OutboxRepositoryCustomImpl implements OutboxRepositoryCustom {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<OutboxEvent> claimBatch(int batchSize) {
        return jdbcTemplate.query("""
                WITH selected AS (
                    SELECT o.event_id
                    FROM outbox_events o
                    WHERE o.status = 'PENDING'
                      AND (o.next_retry_at IS NULL OR o.next_retry_at <= NOW())
                    ORDER BY o.created_at
                    LIMIT ?
                    FOR UPDATE SKIP LOCKED
                )
                UPDATE outbox_events o
                SET status = 'PROCESSING',
                    locked_until = NOW() + INTERVAL '2 minutes'
                FROM selected s
                WHERE s.event_id = o.event_id
                RETURNING o.*
                """, this::mapRow, batchSize);
    }

    @Override
    public int markPublished(String eventId) {
        return jdbcTemplate.update("""
                UPDATE outbox_events
                SET status = 'PUBLISHED',
                    published_at = NOW(),
                    locked_until = NULL
                WHERE event_id = ?
                  AND status = 'PROCESSING'
                """, eventId);
    }

    @Override
    public int scheduleRetry(String eventId, int retryCount, long delaySeconds) {
        return jdbcTemplate.update("""
                UPDATE outbox_events
                SET status = 'PENDING',
                    retry_count = ?,
                    next_retry_at = NOW() + (? * INTERVAL '1 second'),
                    locked_until = NULL
                WHERE event_id = ?
                  AND status = 'PROCESSING'
                """, retryCount, delaySeconds, eventId);
    }

    @Override
    public int markFailed(String eventId, int retryCount) {
        return jdbcTemplate.update("""
                UPDATE outbox_events
                SET status = 'FAILED',
                    retry_count = ?,
                    locked_until = NULL
                WHERE event_id = ?
                  AND status = 'PROCESSING'
                """, retryCount, eventId);
    }

    @Override
    public int recoverExpiredEvents() {
        return jdbcTemplate.update("""
                UPDATE outbox_events
                SET status = 'PENDING',
                    locked_until = NULL,
                    next_retry_at = NOW()
                WHERE status = 'PROCESSING'
                  AND locked_until < NOW()
                """);
    }

    @Override
    public int deletePublishedEvents(int batchSize, int retentionDays) {
        return jdbcTemplate.update("""
                WITH expired AS (
                    SELECT event_id
                    FROM outbox_events
                    WHERE status = 'PUBLISHED'
                      AND published_at < NOW() - (? * INTERVAL '1 day')
                    LIMIT ?
                    FOR UPDATE SKIP LOCKED
                )
                DELETE FROM outbox_events o
                USING expired e
                WHERE o.event_id = e.event_id
                """, retentionDays, batchSize);
    }

    private OutboxEvent mapRow(ResultSet rs, int rowNum) throws SQLException {

        OutboxEvent event = new OutboxEvent();

        event.setEventId(rs.getString("event_id"));

        event.setAggregateType(rs.getString("aggregate_type"));

        event.setAggregateId(rs.getString("aggregate_id"));

        event.setTopic(rs.getString("topic"));

        event.setPayload(rs.getString("payload"));

        event.setStatus(OutboxStatus.valueOf(rs.getString("status")));

        event.setRetryCount(rs.getInt("retry_count"));

        return event;
    }
}
