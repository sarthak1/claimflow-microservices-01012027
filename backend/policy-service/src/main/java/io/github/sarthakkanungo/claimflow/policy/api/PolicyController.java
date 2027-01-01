package io.github.sarthakkanungo.claimflow.policy.api;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.sarthakkanungo.claimflow.policy.domain.PolicyRepository;

@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyRepository policies;

    public PolicyController(PolicyRepository policies) {
        this.policies = policies;
    }

    @GetMapping
    public List<PolicyResponse> list() {
        return policies.findAll(Sort.by("policyNumber")).stream().map(PolicyResponse::from).toList();
    }

    @GetMapping("/{policyNumber}")
    public PolicyResponse get(@PathVariable String policyNumber) {
        return policies.findById(policyNumber)
                .map(PolicyResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Policy %s not found".formatted(policyNumber)));
    }
}
