package io.github.sarthakkanungo.claimflow.claim.application;

import java.util.UUID;

public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(UUID claimId) {
        super("Claim %s not found".formatted(claimId));
    }
}
