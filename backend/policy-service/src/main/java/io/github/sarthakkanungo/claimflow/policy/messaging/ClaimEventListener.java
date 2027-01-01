package io.github.sarthakkanungo.claimflow.policy.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import io.github.sarthakkanungo.claimflow.policy.domain.Policy;
import io.github.sarthakkanungo.claimflow.policy.domain.PolicyRepository;

@Component
public class ClaimEventListener {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventListener.class);

    private final PolicyRepository policies;
    private final ProcessedEventRepository processedEvents;

    public ClaimEventListener(PolicyRepository policies, ProcessedEventRepository processedEvents) {
        this.policies = policies;
        this.processedEvents = processedEvents;
    }

    @KafkaListener(topics = "${claimflow.topics.claim-events}")
    @Transactional
    public void on(ClaimEvent event) {
        if (!ClaimEvent.APPROVED.equals(event.type())) {
            return;
        }
        if (processedEvents.existsById(event.eventId())) {
            log.info("Event {} was already handled, skipping", event.eventId());
            return;
        }
        Policy policy = policies.findById(event.policyNumber())
                .orElseThrow(() -> new IllegalStateException("Unknown policy " + event.policyNumber()));
        policy.consumeCover(event.amount());
        processedEvents.save(new ProcessedEvent(event.eventId()));
        log.info("Claim {} used {} of policy {}, {} left", event.claimId(), event.amount(),
                policy.getPolicyNumber(), policy.getRemainingCover());
    }

    @Configuration
    static class Topics {

        /** Same definition as in claim-service, so either service can start first. */
        @Bean
        NewTopic claimEvents(@Value("${claimflow.topics.claim-events}") String topic) {
            return TopicBuilder.name(topic).partitions(3).replicas(1).build();
        }
    }
}
