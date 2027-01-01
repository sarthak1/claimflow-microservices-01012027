package io.github.sarthakkanungo.claimflow.claim.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ClaimEvent(UUID eventId, ClaimStatus type, UUID claimId, String policyNumber, BigDecimal amount,
        Instant occurredAt) {

    static ClaimEvent of(Claim claim) {
        return new ClaimEvent(UUID.randomUUID(), claim.getStatus(), claim.getId(), claim.getPolicyNumber(),
                claim.getAmount(), Instant.now());
    }
}
