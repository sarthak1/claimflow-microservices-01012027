package io.github.sarthakkanungo.claimflow.policy.messaging;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** This service's own view of the events that claim-service publishes. */
public record ClaimEvent(UUID eventId, String type, UUID claimId, String policyNumber, BigDecimal amount,
        Instant occurredAt) {

    public static final String APPROVED = "APPROVED";
}
