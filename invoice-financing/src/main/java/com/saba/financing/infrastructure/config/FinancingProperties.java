package com.saba.financing.infrastructure.config;

import com.saba.financing.domain.policy.FinancingPolicy;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "financing")
public record FinancingProperties(

        String policyVersion,
        FinancingPolicy.Eligibility eligibility,
        FinancingPolicy.Exposure exposure,
        FinancingPolicy.Pricing pricing

) {

    public FinancingPolicy toDomainPolicy() {

        return new FinancingPolicy(
                policyVersion,
                eligibility,
                exposure,
                pricing
        );
    }
}