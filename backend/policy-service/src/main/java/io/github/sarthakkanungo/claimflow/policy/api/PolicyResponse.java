package io.github.sarthakkanungo.claimflow.policy.api;

import java.math.BigDecimal;

import io.github.sarthakkanungo.claimflow.policy.domain.Policy;
import io.github.sarthakkanungo.claimflow.policy.domain.PolicyStatus;
import io.github.sarthakkanungo.claimflow.policy.domain.PolicyType;

public record PolicyResponse(String policyNumber, String holderName, PolicyType type, PolicyStatus status,
        BigDecimal sumInsured, BigDecimal remainingCover) {

    static PolicyResponse from(Policy policy) {
        return new PolicyResponse(policy.getPolicyNumber(), policy.getHolderName(), policy.getType(),
                policy.getStatus(), policy.getSumInsured(), policy.getRemainingCover());
    }
}
