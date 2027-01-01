package io.github.sarthakkanungo.claimflow.claim.api;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.sarthakkanungo.claimflow.claim.application.ClaimNotCoveredException;
import io.github.sarthakkanungo.claimflow.claim.application.ClaimNotFoundException;
import io.github.sarthakkanungo.claimflow.claim.domain.ClaimAlreadyDecidedException;
import io.github.sarthakkanungo.claimflow.claim.policy.PolicyServiceUnavailableException;

/** Maps business errors to RFC 9457 responses. Spring's own errors are covered by configuration. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler
    ProblemDetail notFound(ClaimNotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler
    ProblemDetail notCovered(ClaimNotCoveredException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(422), ex.getMessage());
    }

    @ExceptionHandler
    ProblemDetail alreadyDecided(ClaimAlreadyDecidedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler
    ProblemDetail changedMeanwhile(OptimisticLockingFailureException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The claim was changed by someone else");
    }

    @ExceptionHandler
    ProblemDetail policyServiceDown(PolicyServiceUnavailableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
    }
}
