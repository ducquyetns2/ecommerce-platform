package com.ducquyet.ecommerce_platform.infrustructure.outbox.repository;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String>, OutboxRepositoryCustom {
}
