package io.github.sarthakkanungo.claimflow.claim.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.AbstractAggregateRoot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Aggregate root. Every state change goes through a method here and registers an event. */
@Entity
@Table(name = "claims")
public class Claim extends AbstractAggregateRoot<Claim> {

    @Id
    private UUID id;

    private String policyNumber;

    private String description;

    @Column(precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    private String rejectionReason;

    private Instant submittedAt;

    private Instant decidedAt;

    @Version
    private Long version;

    protected Claim() {
    }

    public static Claim submit(String policyNumber, String description, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Claim amount must be positive");
        }
        Claim claim = new Claim();
        claim.id = UUID.randomUUID();
        claim.policyNumber = policyNumber;
        claim.description = description;
        claim.amount = amount;
        claim.status = ClaimStatus.SUBMITTED;
        claim.submittedAt = Instant.now();
        claim.registerEvent(ClaimEvent.of(claim));
        return claim;
    }

    public void approve() {
        decide(ClaimStatus.APPROVED);
    }

    public void reject(String reason) {
        decide(ClaimStatus.REJECTED);
        rejectionReason = reason;
    }

    private void decide(ClaimStatus decision) {
        if (status != ClaimStatus.SUBMITTED) {
            throw new ClaimAlreadyDecidedException(id, status);
        }
        status = decision;
        decidedAt = Instant.now();
        registerEvent(ClaimEvent.of(this));
    }

    public UUID getId() {
        return id;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
