package io.github.sarthakkanungo.claimflow.claim.api;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SubmitClaimRequest(
        @NotBlank String policyNumber,
        @NotBlank @Size(max = 255) String description,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal amount) {
}
