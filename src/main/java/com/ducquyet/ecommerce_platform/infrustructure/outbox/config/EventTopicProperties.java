package com.ducquyet.ecommerce_platform.infrustructure.outbox.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.events")
public record EventTopicProperties(String topic, String deadLetterTopic, int partitions, short replicationFactor) {
    public EventTopicProperties {
        if (partitions < 1 || replicationFactor < 1) {
            throw new IllegalArgumentException("Kafka topic partitions and replication factor must be positive");
        }
    }
}
