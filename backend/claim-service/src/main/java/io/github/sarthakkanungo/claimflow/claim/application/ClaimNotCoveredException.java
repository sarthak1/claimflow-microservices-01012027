package io.github.sarthakkanungo.claimflow.claim.application;

public class ClaimNotCoveredException extends RuntimeException {

    public ClaimNotCoveredException(String message) {
        super(message);
    }
}
