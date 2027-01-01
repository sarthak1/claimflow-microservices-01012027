package io.github.sarthakkanungo.claimflow.claim.application;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.sarthakkanungo.claimflow.claim.domain.Claim;
import io.github.sarthakkanungo.claimflow.claim.domain.ClaimRepository;
import io.github.sarthakkanungo.claimflow.claim.domain.ClaimStatus;

/** Read side. */
@Service
@Transactional(readOnly = true)
public class ClaimQueryService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "submittedAt");

    private final ClaimRepository claims;

    public ClaimQueryService(ClaimRepository claims) {
        this.claims = claims;
    }

    public List<Claim> list(ClaimStatus status) {
        return status == null ? claims.findAll(NEWEST_FIRST) : claims.findByStatus(status, NEWEST_FIRST);
    }

    public Claim get(UUID claimId) {
        return claims.findById(claimId).orElseThrow(() -> new ClaimNotFoundException(claimId));
    }
}
