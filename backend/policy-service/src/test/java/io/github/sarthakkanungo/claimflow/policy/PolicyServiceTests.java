package io.github.sarthakkanungo.claimflow.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.web.servlet.MockMvc;

import io.github.sarthakkanungo.claimflow.policy.domain.PolicyRepository;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class PolicyServiceTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    PolicyRepository policies;

    @Autowired
    EmbeddedKafkaBroker broker;

    @Test
    void listsPolicies() throws Exception {
        mvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].policyNumber").value("POL-1001"));
    }

    @Test
    void returnsProblemDetailForUnknownPolicy() throws Exception {
        mvc.perform(get("/api/policies/NOPE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Policy NOPE not found"));
    }

    @Test
    void approvedClaimReducesCoverOnlyOnceEvenWhenRedelivered() {
        String first = approved(UUID.randomUUID(), "10000.00");
        String second = approved(UUID.randomUUID(), "5000.00");

        try (KafkaProducer<String, String> producer = producer()) {
            producer.send(new ProducerRecord<>("claim-events", "POL-1002", first));
            producer.send(new ProducerRecord<>("claim-events", "POL-1002", first));
            producer.send(new ProducerRecord<>("claim-events", "POL-1002", second));
        }

        // The last event is applied only after both copies of the first were consumed.
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() -> assertThat(
                policies.findById("POL-1002").orElseThrow().getRemainingCover())
                .isEqualByComparingTo("135000.00"));
    }

    private KafkaProducer<String, String> producer() {
        return new KafkaProducer<>(Map.of(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class,
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class));
    }

    private static String approved(UUID eventId, String amount) {
        return """
                {"eventId":"%s","type":"APPROVED","claimId":"%s","policyNumber":"POL-1002",
                 "amount":%s,"occurredAt":"2027-01-01T06:00:00Z"}
                """.formatted(eventId, UUID.randomUUID(), amount);
    }
}
