package com.saba.financing.application.service;

import com.saba.financing.domain.model.*;
import com.saba.financing.domain.policy.FinancingPolicy;
import com.saba.financing.domain.pricing.FinancingCalculator;
import com.saba.financing.domain.pricing.RiskBasedPricingStrategy;
import com.saba.financing.domain.repository.DebtorRepository;
import com.saba.financing.domain.repository.FinancedInvoiceRepository;
import com.saba.financing.domain.rule.*;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class FinancingDecisionService {

    private final DebtorRepository debtorRepository;

    private final FinancedInvoiceRepository
            financedInvoiceRepository;

    private final EligibilityRuleEngine eligibilityRuleEngine;

    private final RiskBasedPricingStrategy pricingStrategy;

    private final FinancingCalculator financingCalculator;

    private final ExposureRule exposureRule;

    private final FinancialTermsRule financialTermsRule;

    private final FinancingPolicy policy;

    private final Clock clock;

    public FinancingDecisionService(
            DebtorRepository debtorRepository,
            FinancedInvoiceRepository financedInvoiceRepository,
            EligibilityRuleEngine eligibilityRuleEngine,
            RiskBasedPricingStrategy pricingStrategy,
            FinancingCalculator financingCalculator,
            ExposureRule exposureRule,
            FinancialTermsRule financialTermsRule,
            FinancingPolicy policy,
            Clock clock) {

        this.debtorRepository = debtorRepository;
        this.financedInvoiceRepository = financedInvoiceRepository;
        this.eligibilityRuleEngine = eligibilityRuleEngine;
        this.pricingStrategy = pricingStrategy;
        this.financingCalculator = financingCalculator;
        this.exposureRule = exposureRule;
        this.financialTermsRule = financialTermsRule;
        this.policy = policy;
        this.clock = clock;
    }

    public FinancingDecision evaluate(Invoice invoice) {

        LocalDate decisionDate = LocalDate.now(clock);

        validateInvoice(invoice, decisionDate);

        long tenorDays = ChronoUnit.DAYS.between(
                decisionDate,
                invoice.dueDate()
        );

        Optional<DebtorProfile> debtor =
                debtorRepository.findById(
                        invoice.debtorId()
                );

        boolean previouslyFinanced =
                financedInvoiceRepository
                        .existsBySupplierIdAndInvoiceId(
                                invoice.supplierId(),
                                invoice.invoiceId()
                        );

        EligibilityContext context =
                new EligibilityContext(
                        invoice,
                        debtor,
                        policy,
                        tenorDays,
                        previouslyFinanced
                );

        List<DecisionReason> eligibilityReasons =
                eligibilityRuleEngine.evaluate(context);

        if (!eligibilityReasons.isEmpty()) {

            return FinancingDecision.decline(
                    invoice,
                    tenorDays,
                    policy.policyVersion(),
                    eligibilityReasons
            );
        }

        DebtorProfile debtorProfile = debtor.orElseThrow();

        FinancingPolicy.RiskPricing pricing =
                pricingStrategy.determinePricing(
                        debtorProfile.riskLevel(),
                        policy
                );

        FinancingTerms terms =
                financingCalculator.calculate(
                        invoice.amount(),
                        tenorDays,
                        pricing
                );

        List<DecisionReason> financialReasons =
                new ArrayList<>();

        exposureRule.evaluate(
                debtorProfile,
                terms,
                policy
        ).ifPresent(financialReasons::add);

        financialTermsRule.evaluate(terms)
                .ifPresent(financialReasons::add);

        if (!financialReasons.isEmpty()) {

            return FinancingDecision.decline(
                    invoice,
                    tenorDays,
                    policy.policyVersion(),
                    financialReasons
            );
        }

        return FinancingDecision.finance(
                invoice,
                tenorDays,
                policy.policyVersion(),
                terms
        );
    }

    private void validateInvoice(
            Invoice invoice,
            LocalDate decisionDate) {

        Objects.requireNonNull(
                invoice, "Invoice is required"
        );

        validateIdentifier(
                invoice.invoiceId(), "Invoice ID"
        );

        validateIdentifier(
                invoice.supplierId(), "Supplier ID"
        );

        validateIdentifier(
                invoice.debtorId(), "Debtor ID"
        );

        if (invoice.amount() == null
                || invoice.amount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Invoice amount must be positive."
            );
        }

        if (invoice.amount()
                .stripTrailingZeros().scale() > 2) {

            throw new IllegalArgumentException(
                    "Invoice amount must have at most two decimal places."
            );
        }

        if (invoice.currency() == null) {

            throw new IllegalArgumentException(
                    "Invoice currency is required."
            );
        }

        if (invoice.issueDate() == null
                || invoice.dueDate() == null) {

            throw new IllegalArgumentException(
                    "Invoice issue date and due date are required."
            );
        }

        if (invoice.issueDate().isAfter(decisionDate)) {

            throw new IllegalArgumentException(
                    "Invoice issue date cannot be in the future."
            );
        }

        if (invoice.dueDate().isBefore(invoice.issueDate())) {

            throw new IllegalArgumentException(
                    "Due date cannot be before the issue date."
            );
        }
    }

    private void validateIdentifier(
            String value,
            String fieldName) {

        if (value == null || value.isBlank()) {

            throw new IllegalArgumentException(
                    fieldName + " is required."
            );
        }
    }
}