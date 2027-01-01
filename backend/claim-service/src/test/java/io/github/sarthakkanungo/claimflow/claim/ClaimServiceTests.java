package io.github.sarthakkanungo.claimflow.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import io.github.sarthakkanungo.claimflow.claim.policy.PolicyClient;
import io.github.sarthakkanungo.claimflow.claim.policy.PolicySnapshot;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(partitions = 1, bootstrapServersProperty = "spring.kafka.bootstrap-servers")
class ClaimServiceTests {

    @Autowired
    MockMvc mvc;

    @Autowired
    EmbeddedKafkaBroker broker;

    @MockitoBean
    PolicyClient policies;

    @BeforeEach
    void policies() {
        when(policies.find("POL-1001")).thenReturn(
                Optional.of(new PolicySnapshot("POL-1001", "ACTIVE", new BigDecimal("50000.00"))));
        when(policies.find("POL-1003")).thenReturn(
                Optional.of(new PolicySnapshot("POL-1003", "LAPSED", new BigDecimal("50000.00"))));
    }

    @Test
    void approvingAClaimPublishesAnEvent() throws Exception {
        String id = idOf(submit("POL-1001", "20000.00").andExpect(status().isCreated()));

        mvc.perform(post("/api/claims/{id}/approve", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        assertThat(eventTypesFor(id)).containsExactly("SUBMITTED", "APPROVED");
    }

    @Test
    void aClaimIsDecidedOnlyOnce() throws Exception {
        String id = idOf(submit("POL-1001", "100.00").andExpect(status().isCreated()));

        mvc.perform(post("/api/claims/{id}/reject", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Bill is missing\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/claims/{id}/approve", id)).andExpect(status().isConflict());
    }

    @Test
    void refusesAClaimAboveTheRemainingCover() throws Exception {
        submit("POL-1001", "50000.01")
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("Policy POL-1001 has only 50000.00 cover left"));
    }

    @Test
    void refusesAClaimOnALapsedPolicy() throws Exception {
        submit("POL-1003", "10.00")
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.detail").value("Policy POL-1003 is not active"));
    }

    @Test
    void refusesANegativeAmount() throws Exception {
        submit("POL-1001", "-5").andExpect(status().isBadRequest());
    }

    private ResultActions submit(String policyNumber, String amount) throws Exception {
        return mvc.perform(post("/api/claims")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"policyNumber":"%s","description":"Hospital bill","amount":%s}
                        """.formatted(policyNumber, amount)));
    }

    private static String idOf(ResultActions result) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private List<String> eventTypesFor(String claimId) {
        List<String> types = new ArrayList<>();
        try (KafkaConsumer<String, String> consumer = new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, broker.getBrokersAsString(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-" + claimId,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class))) {
            consumer.subscribe(List.of("claim-events"));
            await().atMost(Duration.ofSeconds(30)).pollInSameThread().until(() -> {
                consumer.poll(Duration.ofMillis(500)).forEach(event -> {
                    if (claimId.equals(JsonPath.read(event.value(), "$.claimId"))) {
                        types.add(JsonPath.read(event.value(), "$.type"));
                    }
                });
                return types.size() >= 2;
            });
        }
        return types;
    }
}
