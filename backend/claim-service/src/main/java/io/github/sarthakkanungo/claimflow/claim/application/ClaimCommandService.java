package io.github.sarthakkanungo.claimflow.claim.application;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github.sarthakkanungo.claimflow.claim.domain.Claim;
import io.github.sarthakkanungo.claimflow.claim.domain.ClaimRepository;
import io.github.sarthakkanungo.claimflow.claim.policy.PolicyClient;
import io.github.sarthakkanungo.claimflow.claim.policy.PolicySnapshot;

/**
 * Write side. There is no surrounding transaction on purpose: the remote policy lookup must not hold a
 * database connection, and saving the aggregate is a transaction of its own.
 */
@Service
public class ClaimCommandService {

    private final ClaimRepository claims;
    private final PolicyClient policies;

    public ClaimCommandService(ClaimRepository claims, PolicyClient policies) {
        this.claims = claims;
        this.policies = policies;
    }

    public Claim submit(String policyNumber, String description, BigDecimal amount) {
        checkCover(policyNumber, amount);
        return claims.save(Claim.submit(policyNumber, description, amount));
    }

    public Claim approve(UUID claimId) {
        Claim claim = load(claimId);
        claim.approve();
        // Cover may have been used by another claim since this one was submitted.
        checkCover(claim.getPolicyNumber(), claim.getAmount());
        return claims.save(claim);
    }

    public Claim reject(UUID claimId, String reason) {
        Claim claim = load(claimId);
        claim.reject(reason);
        return claims.save(claim);
    }

    private Claim load(UUID claimId) {
        return claims.findById(claimId).orElseThrow(() -> new ClaimNotFoundException(claimId));
    }

    private void checkCover(String policyNumber, BigDecimal amount) {
        PolicySnapshot policy = policies.find(policyNumber)
                .orElseThrow(() -> new ClaimNotCoveredException("Policy %s does not exist".formatted(policyNumber)));
        if (!policy.isActive()) {
            throw new ClaimNotCoveredException("Policy %s is not active".formatted(policyNumber));
        }
        if (amount.compareTo(policy.remainingCover()) > 0) {
            throw new ClaimNotCoveredException("Policy %s has only %s cover left"
                    .formatted(policyNumber, policy.remainingCover().toPlainString()));
        }
    }
}
