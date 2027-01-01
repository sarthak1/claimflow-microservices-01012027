package io.github.sarthakkanungo.claimflow.claim.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectClaimRequest(@NotBlank @Size(max = 255) String reason) {
}
