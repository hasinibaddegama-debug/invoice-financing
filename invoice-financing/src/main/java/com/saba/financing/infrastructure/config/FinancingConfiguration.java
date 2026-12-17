package com.saba.financing.infrastructure.config;

import com.saba.financing.domain.policy.FinancingPolicy;
import com.saba.financing.domain.pricing.FinancingCalculator;
import com.saba.financing.domain.pricing.RiskBasedPricingStrategy;
import com.saba.financing.domain.rule.EligibilityRuleEngine;
import com.saba.financing.domain.rule.ExposureRule;
import com.saba.financing.domain.rule.FinancialTermsRule;
import com.saba.financing.domain.rule.rules.*;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
@EnableConfigurationProperties(FinancingProperties.class)
public class FinancingConfiguration {

    @Bean
    public FinancingPolicy financingPolicy(
            FinancingProperties properties) {

        return properties.toDomainPolicy();
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public EligibilityRuleEngine eligibilityRuleEngine() {

        return new EligibilityRuleEngine(
                List.of(
                        new DisputedInvoiceRule(),
                        new InvoiceVerificationRule(),
                        new CurrencyRule(),
                        new InvoiceAmountRule(),
                        new TenorRule(),
                        new DuplicateInvoiceRule(),
                        new KnownDebtorRule(),
                        new DebtorRiskRule()
                )
        );
    }

    @Bean
    public RiskBasedPricingStrategy riskBasedPricingStrategy() {
        return new RiskBasedPricingStrategy();
    }

    @Bean
    public FinancingCalculator financingCalculator() {
        return new FinancingCalculator();
    }

    @Bean
    public ExposureRule exposureRule() {
        return new ExposureRule();
    }

    @Bean
    public FinancialTermsRule financialTermsRule() {
        return new FinancialTermsRule();
    }
}