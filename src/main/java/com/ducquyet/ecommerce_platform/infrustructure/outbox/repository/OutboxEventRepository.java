package com.ducquyet.ecommerce_platform.infrustructure.outbox.repository;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    @Query("""
            SELECT o FROM OutboxEvent o where o.status = "PENDING"
            """)
    List<OutboxEvent> findPendingEvents(Pageable pageable);
}
