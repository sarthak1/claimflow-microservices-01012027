package io.github.sarthakkanungo.claimflow.policy.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "policies")
public class Policy {

    @Id
    private String policyNumber;

    private String holderName;

    @Enumerated(EnumType.STRING)
    private PolicyType type;

    @Enumerated(EnumType.STRING)
    private PolicyStatus status;

    @Column(precision = 14, scale = 2)
    private BigDecimal sumInsured;

    @Column(precision = 14, scale = 2)
    private BigDecimal remainingCover;

    @Version
    private Long version;

    protected Policy() {
    }

    public Policy(String policyNumber, String holderName, PolicyType type, PolicyStatus status,
            BigDecimal sumInsured) {
        this.policyNumber = policyNumber;
        this.holderName = holderName;
        this.type = type;
        this.status = status;
        this.sumInsured = sumInsured;
        this.remainingCover = sumInsured;
    }

    /** Reduces the cover left on the policy after a claim is approved. */
    public void consumeCover(BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount.compareTo(remainingCover) > 0) {
            throw new IllegalStateException(
                    "Policy %s has only %s cover left".formatted(policyNumber, remainingCover));
        }
        remainingCover = remainingCover.subtract(amount);
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public PolicyType getType() {
        return type;
    }

    public PolicyStatus getStatus() {
        return status;
    }

    public BigDecimal getSumInsured() {
        return sumInsured;
    }

    public BigDecimal getRemainingCover() {
        return remainingCover;
    }
}
