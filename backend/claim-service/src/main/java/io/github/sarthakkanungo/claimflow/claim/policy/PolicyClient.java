package io.github.sarthakkanungo.claimflow.claim.policy;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class PolicyClient {

    private final RestClient http;

    public PolicyClient(RestClient.Builder builder, @Value("${claimflow.policy-service.url}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    public Optional<PolicySnapshot> find(String policyNumber) {
        try {
            return Optional.ofNullable(http.get()
                    .uri("/api/policies/{policyNumber}", policyNumber)
                    .retrieve()
                    .body(PolicySnapshot.class));
        }
        catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        }
        catch (RestClientException ex) {
            throw new PolicyServiceUnavailableException(ex);
        }
    }
}
