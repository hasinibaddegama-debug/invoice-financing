package com.saba.financing.infrastructure.repository;

import com.saba.financing.domain.repository.FinancedInvoiceRepository;

import org.springframework.stereotype.Repository;

import java.util.Set;

@Repository
public class InMemoryFinancedInvoiceRepository
        implements FinancedInvoiceRepository {

    private record InvoiceKey(
            String supplierId,
            String invoiceId
    ) {
    }

    private final Set<InvoiceKey> financedInvoices = Set.of(

            new InvoiceKey("SUP-001", "INV-9001"),

            new InvoiceKey("SUP-002", "INV-9002")
    );

    @Override
    public boolean existsBySupplierIdAndInvoiceId(
            String supplierId,
            String invoiceId) {

        return financedInvoices.contains(
                new InvoiceKey(supplierId, invoiceId)
        );
    }
}