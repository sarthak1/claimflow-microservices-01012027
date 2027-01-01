package io.github.sarthakkanungo.claimflow.claim.policy;

import java.math.BigDecimal;

/** The few policy fields that this service needs. */
public record PolicySnapshot(String policyNumber, String status, BigDecimal remainingCover) {

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
