package io.github.sarthakkanungo.claimflow.claim.domain;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    List<Claim> findByStatus(ClaimStatus status, Sort sort);
}
