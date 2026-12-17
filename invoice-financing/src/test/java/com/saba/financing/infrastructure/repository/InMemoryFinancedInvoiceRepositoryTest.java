package com.saba.financing.infrastructure.repository;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryFinancedInvoiceRepositoryTest {

    private final InMemoryFinancedInvoiceRepository repository =
            new InMemoryFinancedInvoiceRepository();

    @Test
    void shouldDetectPreviouslyFinancedInvoice() {

        assertTrue(
                repository.existsBySupplierIdAndInvoiceId(
                        "SUP-001",
                        "INV-9001"
                )
        );
    }

    @Test
    void shouldReturnFalseForNewInvoice() {

        assertFalse(
                repository.existsBySupplierIdAndInvoiceId(
                        "SUP-001",
                        "INV-1001"
                )
        );
    }

    @Test
    void shouldAllowSameInvoiceIdForDifferentSupplier() {

        assertFalse(
                repository.existsBySupplierIdAndInvoiceId(
                        "SUP-002",
                        "INV-9001"
                )
        );
    }
}