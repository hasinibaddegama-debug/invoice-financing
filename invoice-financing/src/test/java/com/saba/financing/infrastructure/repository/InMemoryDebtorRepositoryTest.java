package com.saba.financing.infrastructure.repository;

import com.saba.financing.domain.model.DebtorProfile;
import com.saba.financing.domain.model.RiskLevel;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDebtorRepositoryTest {

    private final InMemoryDebtorRepository repository =
            new InMemoryDebtorRepository();

    @Test
    void shouldReturnExistingDebtor() {

        Optional<DebtorProfile> result =
                repository.findById("DEB-001");

        assertTrue(result.isPresent());

        DebtorProfile debtor = result.orElseThrow();

        assertEquals("DEB-001", debtor.debtorId());

        assertEquals(RiskLevel.LOW, debtor.riskLevel());

        assertEquals(
                new BigDecimal("50000.00"),
                debtor.existingExposure()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownDebtor() {

        Optional<DebtorProfile> result =
                repository.findById("UNKNOWN");

        assertTrue(result.isEmpty());
    }
}