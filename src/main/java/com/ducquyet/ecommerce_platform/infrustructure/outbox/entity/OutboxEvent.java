package com.ducquyet.ecommerce_platform.infrustructure.outbox.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.enumeration.OutboxStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
public class OutboxEvent extends AuditableEntity {
    @Column(nullable = false)
    String aggregateType;
    @Column(nullable = false)
    String eventType;
    @Column(nullable = false)
    String payload;
    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    OutboxStatus status;

    public static OutboxEvent pending(String aggregateType, String eventType, String payload) {
        OutboxEvent event = new OutboxEvent();
        event.setAggregateType(aggregateType);
        event.setEventType(eventType);
        event.setPayload(payload);
        event.setStatus(OutboxStatus.PENDING);
        return event;
    }
}
