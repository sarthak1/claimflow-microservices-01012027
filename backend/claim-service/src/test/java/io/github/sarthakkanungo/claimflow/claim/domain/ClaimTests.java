package io.github.sarthakkanungo.claimflow.claim.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ClaimTests {

    private final Claim claim = Claim.submit("POL-1001", "Hospital bill", new BigDecimal("25000.00"));

    @Test
    void newClaimWaitsForADecision() {
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.SUBMITTED);
        assertThat(claim.getDecidedAt()).isNull();
    }

    @Test
    void approvedClaimCannotBeRejectedLater() {
        claim.approve();

        assertThatThrownBy(() -> claim.reject("Changed my mind"))
                .isInstanceOf(ClaimAlreadyDecidedException.class);
        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(claim.getRejectionReason()).isNull();
    }

    @Test
    void rejectionKeepsTheReason() {
        claim.reject("Bill is missing");

        assertThat(claim.getStatus()).isEqualTo(ClaimStatus.REJECTED);
        assertThat(claim.getRejectionReason()).isEqualTo("Bill is missing");
    }

    @Test
    void amountMustBePositive() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Claim.submit("POL-1001", "Nothing", BigDecimal.ZERO));
    }
}
