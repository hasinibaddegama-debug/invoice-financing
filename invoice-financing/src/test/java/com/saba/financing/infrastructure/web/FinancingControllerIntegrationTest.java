package com.saba.financing.infrastructure.web;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(FinancingControllerIntegrationTest.FixedClockConfiguration.class)
class FinancingControllerIntegrationTest {

    private static final String ENDPOINT =
            "/api/v1/financing/decisions";

    @Autowired
    private MockMvc mockMvc;

    @TestConfiguration
    static class FixedClockConfiguration {

        @Bean
        @Primary
        Clock fixedClock() {

            return Clock.fixed(
                    Instant.parse("2026-12-17T10:00:00Z"),
                    ZoneOffset.UTC
            );
        }
    }

    private String validRequest() {

        return """
                {
                  "invoiceId": "INV-1001",
                  "supplierId": "SUP-001",
                  "debtorId": "DEB-001",
                  "amount": 100000.00,
                  "currency": "EUR",
                  "issueDate": "2026-12-07",
                  "dueDate": "2027-02-15",
                  "disputed": false,
                  "verified": true
                }
                """;
    }

    @Test
    void shouldFinanceEligibleInvoice() throws Exception {

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validRequest())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("FINANCE"))
                .andExpect(jsonPath("$.invoiceId").value("INV-1001"))
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.tenorDays").value(60))
                .andExpect(jsonPath("$.policyVersion").value("1.0"))
                .andExpect(jsonPath("$.terms.advanceAmount").value(90000.00))
                .andExpect(jsonPath("$.terms.financingFee").value(1500.00))
                .andExpect(jsonPath("$.terms.remainingSettlement").value(8500.00))
                .andExpect(jsonPath("$.reasons").isEmpty());
    }

    @Test
    void shouldDeclineDisputedInvoice() throws Exception {

        String request = validRequest()
                .replace(
                        "\"disputed\": false",
                        "\"disputed\": true"
                );

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andExpect(jsonPath("$.terms").doesNotExist())
                .andExpect(jsonPath("$.reasons[0].code")
                        .value("INVOICE_DISPUTED"));
    }

    @Test
    void shouldDeclineLongTenorInvoice() throws Exception {

        String request = validRequest()
                .replace(
                        "2027-02-15",
                        "2027-06-15"
                );

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andExpect(jsonPath("$.tenorDays").value(180))
                .andExpect(jsonPath("$.reasons[0].code")
                        .value("TENOR_LIMIT_EXCEEDED"));
    }

    @Test
    void shouldDeclineExcessiveExposure() throws Exception {

        String request = validRequest()
                .replace("DEB-001", "DEB-004");

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andExpect(jsonPath("$.reasons[0].code")
                        .value("DEBTOR_EXPOSURE_LIMIT_EXCEEDED"));
    }

    @Test
    void shouldDeclineUnknownDebtor() throws Exception {

        String request = validRequest()
                .replace("DEB-001", "UNKNOWN");

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andExpect(jsonPath("$.reasons[0].code")
                        .value("UNKNOWN_DEBTOR"));
    }

    @Test
    void shouldRejectNegativeAmount() throws Exception {

        String request = validRequest()
                .replace("100000.00", "-1000.00");

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field")
                        .value("amount"));
    }

    @Test
    void shouldRejectMissingVerificationStatus() throws Exception {

        String request = validRequest()
                .replace("\"verified\": true", "\"verified\": null");

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field")
                        .value("verified"));
    }

    @Test
    void shouldRejectInvalidCurrencyCode() throws Exception {

        String request = validRequest()
                .replace("\"EUR\"", "\"ZZZ\"");

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Invalid invoice request"));
    }

    @Test
    void shouldRejectDueDateBeforeIssueDate() throws Exception {

        String request = validRequest()
                .replace("2027-02-15", "2026-12-01");

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Invalid invoice request"));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        mockMvc.perform(
                        post(ENDPOINT)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{ invalid json }")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Malformed request"));
    }
}