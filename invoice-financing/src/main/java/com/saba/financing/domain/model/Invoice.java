package com.saba.financing.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

public record Invoice(

        String invoiceId,
        String supplierId,
        String debtorId,
        BigDecimal amount,
        Currency currency,
        LocalDate issueDate,
        LocalDate dueDate,
        boolean disputed,
        boolean verified

) {
}
