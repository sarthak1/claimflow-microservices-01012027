package io.github.sarthakkanungo.claimflow.claim.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import io.github.sarthakkanungo.claimflow.claim.domain.Claim;
import io.github.sarthakkanungo.claimflow.claim.domain.ClaimStatus;

public record ClaimResponse(UUID id, String policyNumber, String description, BigDecimal amount,
        ClaimStatus status, String rejectionReason, Instant submittedAt, Instant decidedAt) {

    static ClaimResponse from(Claim claim) {
        return new ClaimResponse(claim.getId(), claim.getPolicyNumber(), claim.getDescription(),
                claim.getAmount(), claim.getStatus(), claim.getRejectionReason(), claim.getSubmittedAt(),
                claim.getDecidedAt());
    }
}
