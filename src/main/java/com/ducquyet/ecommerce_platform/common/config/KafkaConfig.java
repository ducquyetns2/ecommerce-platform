package com.ducquyet.ecommerce_platform.common.config;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.config.EventTopicProperties;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;

@Configuration
@EnableKafka
public class KafkaConfig {
    @Bean
    CommonErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate,
                                         EventTopicProperties topics) {
        var recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, exception) -> new TopicPartition(topics.deadLetterTopic(), record.partition()));
        var backOff = new ExponentialBackOffWithMaxRetries(3);
        backOff.setInitialInterval(1_000);
        backOff.setMultiplier(2.0);
        backOff.setMaxInterval(10_000);
        return new DefaultErrorHandler(recoverer, backOff);
    }

    @Bean
    NewTopic eventsTopic(EventTopicProperties topics) {
        return TopicBuilder.name(topics.topic()).partitions(topics.partitions())
                .replicas(topics.replicationFactor()).build();
    }

    @Bean
    NewTopic eventsDeadLetterTopic(EventTopicProperties topics) {
        return TopicBuilder.name(topics.deadLetterTopic()).partitions(topics.partitions())
                .replicas(topics.replicationFactor()).build();
    }

    @Bean
    NewTopic emailVerificationRequestedTopic(EventTopicProperties topics) {
        return TopicBuilder.name("auth.email_verification_requested").partitions(topics.partitions())
                .replicas(topics.replicationFactor()).build();
    }

    @Bean
    NewTopic userCreatedTopic(EventTopicProperties topics) {
        return TopicBuilder.name("auth.user_created").partitions(topics.partitions())
                .replicas(topics.replicationFactor()).build();
    }

    @Bean
    NewTopic emailChangedTopic(EventTopicProperties topics) {
        return TopicBuilder.name("auth.email_changed").partitions(topics.partitions())
                .replicas(topics.replicationFactor()).build();
    }

    @Bean
    NewTopic passwordChangedTopic(EventTopicProperties topics) {
        return TopicBuilder.name("auth.password_changed").partitions(topics.partitions())
                .replicas(topics.replicationFactor()).build();
    }
}
