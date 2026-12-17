package com.saba.financing.domain.rule;

import com.saba.financing.domain.model.*;
import com.saba.financing.domain.policy.FinancingPolicy;
import com.saba.financing.domain.rule.rules.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EligibilityRuleEngineTest {

    private final FinancingPolicy policy =
            new FinancingPolicy(
                    "1.0",
                    new FinancingPolicy.Eligibility(
                            Currency.getInstance("EUR"),
                            new BigDecimal("1000.00"),
                            new BigDecimal("500000.00"),
                            120
                    ),
                    new FinancingPolicy.Exposure(
                            new BigDecimal("250000.00")
                    ),
                    new FinancingPolicy.Pricing(
                            new FinancingPolicy.RiskPricing(
                                    new BigDecimal("0.90"),
                                    new BigDecimal("0.0075")
                            ),
                            new FinancingPolicy.RiskPricing(
                                    new BigDecimal("0.80"),
                                    new BigDecimal("0.0125")
                            )
                    )
            );

    private final EligibilityRuleEngine engine =
            new EligibilityRuleEngine(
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

    private EligibilityContext createContext(
            boolean disputed,
            long tenorDays,
            boolean previouslyFinanced,
            RiskLevel riskLevel) {

        LocalDate decisionDate =
                LocalDate.of(2026, 12, 17);

        Invoice invoice = new Invoice(
                "INV-1001",
                "SUP-001",
                "DEB-001",
                new BigDecimal("100000.00"),
                Currency.getInstance("EUR"),
                decisionDate.minusDays(10),
                decisionDate.plusDays(tenorDays),
                disputed,
                true
        );

        DebtorProfile debtor = new DebtorProfile(
                "DEB-001",
                riskLevel,
                new BigDecimal("50000.00")
        );

        return new EligibilityContext(
                invoice,
                Optional.of(debtor),
                policy,
                tenorDays,
                previouslyFinanced
        );
    }

    @Test
    void shouldPassAllRulesForEligibleInvoice() {

        var context = createContext(
                false, 60, false, RiskLevel.LOW
        );

        assertTrue(engine.evaluate(context).isEmpty());
    }

    @Test
    void shouldDeclineDisputedInvoice() {

        var context = createContext(
                true, 60, false, RiskLevel.LOW
        );

        var reasons = engine.evaluate(context);

        assertEquals(1, reasons.size());
        assertEquals(
                "INVOICE_DISPUTED",
                reasons.getFirst().code()
        );
    }

    @Test
    void shouldDeclineInvoiceWith180DayTenor() {

        var context = createContext(
                false, 180, false, RiskLevel.LOW
        );

        var reasons = engine.evaluate(context);

        assertEquals(1, reasons.size());
        assertEquals(
                "TENOR_LIMIT_EXCEEDED",
                reasons.getFirst().code()
        );
    }

    @Test
    void shouldAcceptExactly120Days() {

        var context = createContext(
                false, 120, false, RiskLevel.LOW
        );

        assertTrue(engine.evaluate(context).isEmpty());
    }

    @Test
    void shouldDeclineOverdueInvoice() {

        var context = createContext(
                false, -5, false, RiskLevel.LOW
        );

        var reasons = engine.evaluate(context);

        assertEquals(
                "INVOICE_DUE_OR_OVERDUE",
                reasons.getFirst().code()
        );
    }

    @Test
    void shouldDeclineDuplicateInvoice() {

        var context = createContext(
                false, 60, true, RiskLevel.LOW
        );

        var reasons = engine.evaluate(context);

        assertEquals(
                "INVOICE_ALREADY_FINANCED",
                reasons.getFirst().code()
        );
    }

    @Test
    void shouldDeclineHighRiskDebtor() {

        var context = createContext(
                false, 60, false, RiskLevel.HIGH
        );

        var reasons = engine.evaluate(context);

        assertEquals(
                "HIGH_RISK_DEBTOR",
                reasons.getFirst().code()
        );
    }

    @Test
    void shouldReturnMultipleDeclineReasons() {

        var context = createContext(
                true, 180, true, RiskLevel.HIGH
        );

        var reasons = engine.evaluate(context);

        assertEquals(4, reasons.size());

        var codes = reasons.stream()
                .map(DecisionReason::code)
                .toList();

        assertTrue(codes.contains("INVOICE_DISPUTED"));
        assertTrue(codes.contains("TENOR_LIMIT_EXCEEDED"));
        assertTrue(codes.contains("INVOICE_ALREADY_FINANCED"));
        assertTrue(codes.contains("HIGH_RISK_DEBTOR"));
    }
}