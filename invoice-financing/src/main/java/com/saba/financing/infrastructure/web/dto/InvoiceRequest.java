package com.saba.financing.infrastructure.web.dto;

import com.saba.financing.domain.model.Invoice;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

public record InvoiceRequest(

        @NotBlank
        @Size(max = 100)
        String invoiceId,

        @NotBlank
        @Size(max = 100)
        String supplierId,

        @NotBlank
        @Size(max = 100)
        String debtorId,

        @NotNull
        @Positive
        @Digits(integer = 15, fraction = 2)
        BigDecimal amount,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String currency,

        @NotNull
        @PastOrPresent
        LocalDate issueDate,

        @NotNull
        LocalDate dueDate,

        @NotNull
        Boolean disputed,

        @NotNull
        Boolean verified

) {

    public Invoice toDomain() {

        return new Invoice(
                invoiceId,
                supplierId,
                debtorId,
                amount,
                Currency.getInstance(currency),
                issueDate,
                dueDate,
                disputed,
                verified
        );
    }
}