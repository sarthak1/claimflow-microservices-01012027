package io.github.sarthakkanungo.claimflow.claim.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.sarthakkanungo.claimflow.claim.application.ClaimCommandService;
import io.github.sarthakkanungo.claimflow.claim.application.ClaimQueryService;
import io.github.sarthakkanungo.claimflow.claim.domain.ClaimStatus;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimCommandService commands;
    private final ClaimQueryService queries;

    public ClaimController(ClaimCommandService commands, ClaimQueryService queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @GetMapping
    public List<ClaimResponse> list(@RequestParam(required = false) ClaimStatus status) {
        return queries.list(status).stream().map(ClaimResponse::from).toList();
    }

    @GetMapping("/{claimId}")
    public ClaimResponse get(@PathVariable UUID claimId) {
        return ClaimResponse.from(queries.get(claimId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submit(@Valid @RequestBody SubmitClaimRequest request) {
        return ClaimResponse.from(
                commands.submit(request.policyNumber(), request.description(), request.amount()));
    }

    @PostMapping("/{claimId}/approve")
    public ClaimResponse approve(@PathVariable UUID claimId) {
        return ClaimResponse.from(commands.approve(claimId));
    }

    @PostMapping("/{claimId}/reject")
    public ClaimResponse reject(@PathVariable UUID claimId, @Valid @RequestBody RejectClaimRequest request) {
        return ClaimResponse.from(commands.reject(claimId, request.reason()));
    }
}
