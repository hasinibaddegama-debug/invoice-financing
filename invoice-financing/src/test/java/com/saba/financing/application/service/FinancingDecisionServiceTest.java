package com.saba.financing.application.service;

import com.saba.financing.domain.model.*;
import com.saba.financing.domain.policy.FinancingPolicy;
import com.saba.financing.domain.pricing.*;
import com.saba.financing.domain.repository.*;
import com.saba.financing.domain.rule.*;
import com.saba.financing.domain.rule.rules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.*;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinancingDecisionServiceTest {

    private static final LocalDate DECISION_DATE =
            LocalDate.of(2026, 12, 17);

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-17T10:00:00Z"),
            ZoneOffset.UTC
    );

    private final DebtorRepository debtorRepository =
            mock(DebtorRepository.class);

    private final FinancedInvoiceRepository
            financedInvoiceRepository =
            mock(FinancedInvoiceRepository.class);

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

    private FinancingDecisionService service;

    @BeforeEach
    void setUp() {

        EligibilityRuleEngine engine =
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

        service = new FinancingDecisionService(
                debtorRepository,
                financedInvoiceRepository,
                engine,
                new RiskBasedPricingStrategy(),
                new FinancingCalculator(),
                new ExposureRule(),
                new FinancialTermsRule(),
                policy,
                clock
        );

        mockDebtor(RiskLevel.LOW, "50000.00");
    }

    private void mockDebtor(
            RiskLevel riskLevel,
            String exposure) {

        when(debtorRepository.findById("DEB-001"))
                .thenReturn(
                        Optional.of(
                                new DebtorProfile(
                                        "DEB-001",
                                        riskLevel,
                                        new BigDecimal(exposure)
                                )
                        )
                );
    }

    private Invoice createInvoice(
            boolean disputed,
            long tenorDays) {

        return new Invoice(
                "INV-1001",
                "SUP-001",
                "DEB-001",
                new BigDecimal("100000.00"),
                Currency.getInstance("EUR"),
                DECISION_DATE.minusDays(10),
                DECISION_DATE.plusDays(tenorDays),
                disputed,
                true
        );
    }

    @Test
    void shouldFinanceEligibleInvoice() {

        var decision = service.evaluate(
                createInvoice(false, 60)
        );

        assertEquals(
                DecisionStatus.FINANCE,
                decision.decision()
        );

        assertEquals(60, decision.tenorDays());

        assertEquals("1.0", decision.policyVersion());

        assertNotNull(decision.terms());

        assertEquals(
                new BigDecimal("90000.00"),
                decision.terms().advanceAmount()
        );

        assertEquals(
                new BigDecimal("1500.00"),
                decision.terms().financingFee()
        );

        assertTrue(decision.reasons().isEmpty());
    }

    @Test
    void shouldFinanceMediumRiskDebtor() {

        mockDebtor(RiskLevel.MEDIUM, "30000.00");

        var decision = service.evaluate(
                createInvoice(false, 60)
        );

        assertEquals(
                DecisionStatus.FINANCE,
                decision.decision()
        );

        assertEquals(
                new BigDecimal("80000.00"),
                decision.terms().advanceAmount()
        );

        assertEquals(
                new BigDecimal("2500.00"),
                decision.terms().financingFee()
        );
    }

    @Test
    void shouldDeclineDisputedInvoice() {

        var decision = service.evaluate(
                createInvoice(true, 60)
        );

        assertDeclined(
                decision,
                "INVOICE_DISPUTED"
        );
    }

    @Test
    void shouldDecline180DayInvoice() {

        var decision = service.evaluate(
                createInvoice(false, 180)
        );

        assertDeclined(
                decision,
                "TENOR_LIMIT_EXCEEDED"
        );
    }

    @Test
    void shouldDeclineExcessiveDebtorExposure() {

        mockDebtor(RiskLevel.LOW, "200000.00");

        var decision = service.evaluate(
                createInvoice(false, 60)
        );

        assertDeclined(
                decision,
                "DEBTOR_EXPOSURE_LIMIT_EXCEEDED"
        );
    }

    @Test
    void shouldDeclineUnknownDebtor() {

        when(debtorRepository.findById("DEB-001"))
                .thenReturn(Optional.empty());

        var decision = service.evaluate(
                createInvoice(false, 60)
        );

        assertDeclined(
                decision,
                "UNKNOWN_DEBTOR"
        );
    }

    @Test
    void shouldDeclinePreviouslyFinancedInvoice() {

        when(financedInvoiceRepository
                .existsBySupplierIdAndInvoiceId(
                        "SUP-001",
                        "INV-1001"
                ))
                .thenReturn(true);

        var decision = service.evaluate(
                createInvoice(false, 60)
        );

        assertDeclined(
                decision,
                "INVOICE_ALREADY_FINANCED"
        );
    }

    @Test
    void shouldDeclineHighRiskDebtor() {

        mockDebtor(RiskLevel.HIGH, "10000.00");

        var decision = service.evaluate(
                createInvoice(false, 60)
        );

        assertDeclined(
                decision,
                "HIGH_RISK_DEBTOR"
        );
    }

    @Test
    void shouldRejectFutureInvoiceIssueDate() {

        Invoice invoice = new Invoice(
                "INV-1001",
                "SUP-001",
                "DEB-001",
                new BigDecimal("100000.00"),
                Currency.getInstance("EUR"),
                DECISION_DATE.plusDays(1),
                DECISION_DATE.plusDays(60),
                false,
                true
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.evaluate(invoice)
        );

        verifyNoInteractions(financedInvoiceRepository);
    }

    private void assertDeclined(
            FinancingDecision decision,
            String expectedCode) {

        assertEquals(
                DecisionStatus.DECLINE,
                decision.decision()
        );

        assertNull(decision.terms());

        assertTrue(
                decision.reasons()
                        .stream()
                        .anyMatch(reason ->
                                reason.code().equals(expectedCode))
        );
    }
}