package io.github.sarthakkanungo.claimflow.claim.policy;

public class PolicyServiceUnavailableException extends RuntimeException {

    public PolicyServiceUnavailableException(Throwable cause) {
        super("The policy could not be checked right now, please try again", cause);
    }
}
