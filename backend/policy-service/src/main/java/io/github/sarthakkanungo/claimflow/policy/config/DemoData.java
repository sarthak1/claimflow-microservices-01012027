package io.github.sarthakkanungo.claimflow.policy.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.sarthakkanungo.claimflow.policy.domain.Policy;
import io.github.sarthakkanungo.claimflow.policy.domain.PolicyRepository;
import io.github.sarthakkanungo.claimflow.policy.domain.PolicyStatus;
import io.github.sarthakkanungo.claimflow.policy.domain.PolicyType;

/** Loads made-up policies so that the demo has something to show. */
@Configuration
public class DemoData {

    @Bean
    ApplicationRunner loadDemoPolicies(PolicyRepository policies) {
        return args -> {
            if (policies.count() > 0) {
                return;
            }
            policies.saveAll(List.of(
                    new Policy("POL-1001", "Asha Demo", PolicyType.HEALTH, PolicyStatus.ACTIVE,
                            new BigDecimal("500000.00")),
                    new Policy("POL-1002", "Ravi Demo", PolicyType.MOTOR, PolicyStatus.ACTIVE,
                            new BigDecimal("150000.00")),
                    new Policy("POL-1003", "Meera Demo", PolicyType.HOME, PolicyStatus.LAPSED,
                            new BigDecimal("900000.00"))));
        };
    }
}
