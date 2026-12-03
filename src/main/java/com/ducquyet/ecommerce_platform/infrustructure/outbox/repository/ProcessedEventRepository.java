package com.ducquyet.ecommerce_platform.infrustructure.outbox.repository;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.ProcessedEvent;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {

    @Transactional
    @Modifying(flushAutomatically = true)
    @Query(value = """
                INSERT INTO processed_events(event_id, consumer_name, processed_at)
                VALUES (:eventId, :consumerName, NOW())
                ON CONFLICT(event_id, consumer_name)
                DO NOTHING
            """, nativeQuery = true)
    int markProcessed(String eventId, String consumerName);

    @Transactional
    @Modifying(flushAutomatically = true)
    @Query(value = """
             WITH expired AS (
                    SELECT event_id
                    FROM processed_events
                    WHERE processed_at < NOW() - (:retentionDays * INTERVAL '1 day')
                    LIMIT :batchSize
                    FOR UPDATE SKIP LOCKED
                )
                DELETE FROM processed_events p
                USING expired e
                WHERE p.event_id = e.event_id
            """, nativeQuery = true)
    int deleteBatch(int batchSize, int retentionDays);
}
