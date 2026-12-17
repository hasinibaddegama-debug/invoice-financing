package com.saba.financing.domain.repository;

public interface FinancedInvoiceRepository {

    boolean existsBySupplierIdAndInvoiceId(
            String supplierId,
            String invoiceId
    );
}