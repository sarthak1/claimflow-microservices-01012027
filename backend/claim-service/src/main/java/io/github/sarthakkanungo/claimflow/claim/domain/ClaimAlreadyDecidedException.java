package io.github.sarthakkanungo.claimflow.claim.domain;

import java.util.UUID;

public class ClaimAlreadyDecidedException extends RuntimeException {

    public ClaimAlreadyDecidedException(UUID claimId, ClaimStatus status) {
        super("Claim %s is already %s".formatted(claimId, status));
    }
}
