package io.github.sarthakkanungo.claimflow.claim.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import io.github.sarthakkanungo.claimflow.claim.domain.ClaimEvent;

/** Sends claim events to Kafka once the claim itself is committed. */
@Component
public class ClaimEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventPublisher.class);

    private final KafkaTemplate<String, Object> kafka;
    private final String topic;

    public ClaimEventPublisher(KafkaTemplate<String, Object> kafka,
            @Value("${claimflow.topics.claim-events}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    @TransactionalEventListener
    public void publish(ClaimEvent event) {
        // Keyed by policy, so all events of one policy stay in order.
        kafka.send(topic, event.policyNumber(), event).whenComplete((result, error) -> {
            if (error != null) {
                log.error("Event {} for claim {} was not sent", event.eventId(), event.claimId(), error);
            }
        });
    }

    @Configuration
    static class Topics {

        @Bean
        NewTopic claimEvents(@Value("${claimflow.topics.claim-events}") String topic) {
            return TopicBuilder.name(topic).partitions(3).replicas(1).build();
        }
    }
}
