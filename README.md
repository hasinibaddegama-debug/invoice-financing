# Invoice Financing Decision Engine

A rule-based invoice financing decision engine developed for the Saba Software Engineer technical assessment.

## 1. Overview

The application evaluates whether an invoice is eligible for financing and, if approved, calculates the proposed financing terms based on invoice characteristics, debtor risk and existing financial exposure.

The engine returns one of two decisions:

- **FINANCE:** The invoice is eligible, and the response includes the proposed advance rate, advance amount, financing fee, reserve and remaining settlement.
- **DECLINE:** The invoice does not satisfy the financing policy, and the response includes structured reasons explaining the decision.

The objective is to provide a transparent, deterministic and extensible decision-making tool rather than a complete financing platform.

## 2. Technology Stack

- Java 21
- Spring Boot 4.2.0
- Maven
- REST API
- Jakarta Bean Validation
- JUnit and Mockito
- In-memory repositories
- YAML-based policy configuration

No external database, API credentials or deployment infrastructure is required.

## 3. Getting Started

### Prerequisites

- Java 21 or later
- Maven
- Postman or another HTTP client (optional)

### Build and test

```bash
mvn clean test
```

### Run the application

```bash
mvn spring-boot:run
```

The application runs locally at:

```text
http://localhost:8080
```

## 4. API Usage

### Evaluate an invoice

```http
POST /api/v1/financing/decisions
Content-Type: application/json
```

### Example request

```json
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
```

The example assumes an evaluation date of 17 December 2026. When running the application on another date, adjust the issue and due dates so that the invoice has 60 days remaining until payment.

### Successful financing response

```json
{
  "invoiceId": "INV-1001",
  "decision": "FINANCE",
  "currency": "EUR",
  "tenorDays": 60,
  "policyVersion": "1.0",
  "terms": {
    "advanceRate": 0.9,
    "advanceAmount": 90000.00,
    "feeRatePer30Days": 0.0075,
    "financingFee": 1500.00,
    "reserveAmount": 10000.00,
    "remainingSettlement": 8500.00,
    "totalSupplierProceeds": 98500.00
  },
  "reasons": []
}
```

### Declined financing response

For the same invoice with `disputed` set to `true`:

```json
{
  "invoiceId": "INV-1001",
  "decision": "DECLINE",
  "currency": "EUR",
  "tenorDays": 60,
  "policyVersion": "1.0",
  "terms": null,
  "reasons": [
    {
      "code": "INVOICE_DISPUTED",
      "message": "Disputed invoices are not eligible for financing.",
      "policyReference": "ELG-001"
    }
  ]
}
```

### HTTP status codes

| Status | Description |
|---|---|
| 200 OK | A valid request resulting in either FINANCE or DECLINE |
| 400 Bad Request | Invalid or missing request information |

A declined financing decision is a valid business outcome rather than an HTTP error.

## 5. Architecture and Design Decisions

The application follows a layered, hexagonal-inspired architecture that separates business logic from infrastructure.

```text
com.saba.financing
├── application
│   └── service
├── domain
│   ├── model
│   ├── policy
│   ├── pricing
│   ├── repository
│   └── rule
└── infrastructure
    ├── config
    ├── repository
    └── web
```

### Decision workflow

```mermaid
flowchart TD
    A[Invoice Request] --> B[Request Validation]
    B --> C[Retrieve Debtor and Invoice History]
    C --> D[Evaluate Eligibility Rules]
    D --> E{Eligible?}
    E -->|No| F[DECLINE with Reasons]
    E -->|Yes| G[Risk-Based Pricing]
    G --> H[Calculate Financing Terms]
    H --> I[Exposure and Financial Terms Checks]
    I --> J{Checks Passed?}
    J -->|No| F
    J -->|Yes| K[FINANCE with Terms]
```

### Key design decisions

- **Rule-based decision engine:** Individual eligibility rules are separated into dedicated classes, allowing new rules to be introduced without rewriting existing rules.
- **Separation of concerns:** Eligibility, pricing, financial calculations and decision orchestration are handled independently.
- **Repository abstractions:** The decision engine depends on repository interfaces, allowing in-memory implementations to be replaced with persistent storage or external integrations.
- **Configurable policy:** Financial thresholds and pricing parameters are externalised in `application.yml`.
- **Fail-fast configuration validation:** Invalid financing policy values are checked during application initialisation.
- **Explainability:** Declined decisions include machine-readable reason codes, human-readable messages and policy references.
- **Financial precision:** Monetary calculations use `BigDecimal` with explicit rounding.
- **Testability:** Constructor injection and an injectable `Clock` support isolated and repeatable testing.

### Why a rule-based approach?

I chose a deterministic rule-based approach because financing decisions require consistency, explainability and predictable behaviour.

Given the same invoice, debtor information, evaluation date and policy, the engine should produce the same decision.

An AI-based approach would introduce unnecessary uncertainty for the scope of this exercise. Explicit rules also make it easier to understand why an invoice was declined and to modify the policy as business requirements evolve.

## 6. Assumptions and Rationale

The following assumptions were introduced deliberately to establish a manageable scope for the prototype.

These are illustrative business policies, not Saba's actual underwriting criteria or statistically calibrated lending thresholds.

### Financing eligibility

| Assumption | Policy | Rationale |
|---|---|---|
| Supported currency | EUR only | Avoids foreign exchange risk and cross-currency exposure calculations. |
| Minimum invoice amount | €1,000 | Small transactions may not justify operational and administrative costs. |
| Maximum invoice amount | €500,000 | Introduces a transaction-level risk limit. |
| Maximum remaining tenor | 120 days | Limits the period for which capital remains outstanding. |
| Due or overdue invoices | Decline | An overdue receivable may indicate collection difficulties. |
| Disputed invoices | Decline | Payment entitlement and collection are uncertain. |
| Unverified invoices | Decline | Reduces the risk of financing invalid or fraudulent receivables. |
| Unknown debtors | Decline | Financing should not proceed without sufficient credit information. |
| Previously financed invoices | Decline | Reduces duplicate financing risk within the available records. |
| Maximum debtor exposure | €250,000 | Limits the amount of capital exposed to a single debtor. |

The 120-day tenor limit is measured from the decision date to the invoice due date, rather than from the invoice issue date.

I chose remaining tenor because it represents the expected period during which the financing provider's capital will be outstanding.

### Risk-based pricing

| Debtor risk | Advance rate | Fee per 30 days |
|---|---:|---:|
| LOW | 90% | 0.75% |
| MEDIUM | 80% | 1.25% |
| HIGH | Not eligible | Not applicable |

A lower advance rate reduces the amount of capital at risk, while a higher fee compensates for increased assumed credit risk.

High-risk debtors are declined rather than financed at increasingly expensive rates.

The specific percentages are illustrative. In a real financing business, pricing should be calibrated using funding costs, historical defaults, recovery rates, operational costs and commercial objectives.

### Fee calculation

I assumed a single financing fee calculated against the full invoice value and prorated according to the remaining tenor.

Real invoice finance products may use separate service fees and interest-like charges calculated against the amount advanced. A single fee keeps this prototype understandable and easy to verify.

The proposed settlement assumes that the debtor pays the full invoice amount on the due date.

Late payments, partial payments, defaults, recovery costs and additional charges are outside the current scope.

### Invoice verification and debtor information

The application assumes that the invoice verification status is supplied by a trusted upstream process.

Debtor risk classifications and existing exposure are obtained from seeded repository data rather than being supplied by the invoice requester.

The prototype does not independently verify invoice authenticity or perform credit assessments.

### Exposure management

Exposure is defined as the outstanding advanced principal associated with a debtor.

```text
Projected exposure = Existing exposure + Proposed advance
```

If projected exposure exceeds the configured limit, the invoice is declined.

I chose to decline the invoice rather than automatically reduce the advance rate. Offering a reduced advance based on remaining credit capacity would be a useful future enhancement.

### Duplicate financing

An invoice is identified using the combination of `supplierId` and `invoiceId`, since different suppliers may legitimately use the same invoice number.

The engine checks whether this combination already exists in the financed invoice repository.

This check is limited to the records available to the application and does not guarantee detection of financing through another provider.

## 7. Financial Calculations

The engine calculates financing terms using the following formulas:

```text
Advance amount = Invoice amount × Advance rate

Financing fee = Invoice amount × Fee rate per 30 days
                × Remaining tenor / 30

Reserve amount = Invoice amount − Advance amount

Remaining settlement = Reserve amount − Financing fee

Total supplier proceeds = Advance amount
                          + Remaining settlement
```

All monetary outputs are rounded to two decimal places using `RoundingMode.HALF_UP`.

The engine also declines financing if the calculated fee exceeds the available reserve.

### Worked example

For a €100,000 invoice with a low-risk debtor and a remaining tenor of 60 days:

| Component | Calculation | Amount |
|---|---|---:|
| Invoice value | | €100,000.00 |
| Advance | €100,000 × 90% | €90,000.00 |
| Financing fee | €100,000 × 0.75% × 60/30 | €1,500.00 |
| Reserve | €100,000 − €90,000 | €10,000.00 |
| Remaining settlement | €10,000 − €1,500 | €8,500.00 |
| Total supplier proceeds | €90,000 + €8,500 | €98,500.00 |

The supplier receives €90,000 immediately and a further €8,500 after full collection of the invoice, assuming the proposed financing is accepted and executed.

The financing provider receives a gross fee of €1,500, before funding costs, operational costs and any credit losses.

## 8. Risk Scenarios and Edge Cases

### Disputed invoice

A disputed invoice is declined regardless of the debtor's risk classification because the underlying payment obligation may be uncertain.

Reason code: `INVOICE_DISPUTED`

### 180-day tenor

An invoice with 180 days remaining is declined because it exceeds the configured maximum of 120 days.

Reason code: `TENOR_LIMIT_EXCEEDED`

### Excessive debtor exposure

Consider a debtor with €200,000 in existing exposure and a new invoice worth €100,000.

```text
Existing exposure:       €200,000
Proposed advance:         €90,000
Projected exposure:      €290,000
Maximum permitted:       €250,000
Excess exposure:          €40,000
```

Although the invoice may satisfy all other eligibility requirements, financing is declined because the projected exposure exceeds the permitted limit.

Reason code: `DEBTOR_EXPOSURE_LIMIT_EXCEEDED`

### Additional scenarios

| Scenario | Expected behaviour |
|---|---|
| Unverified invoice | DECLINE |
| Unknown debtor | DECLINE |
| High-risk debtor | DECLINE |
| Unsupported currency | DECLINE |
| Previously financed invoice | DECLINE |
| Negative or zero invoice amount | HTTP 400 |
| Missing verification status | HTTP 400 |
| Future invoice issue date | HTTP 400 |
| Due date before issue date | HTTP 400 |
| Financing fee exceeding reserve | DECLINE |

## 9. Sample Debtor Data

The application includes the following synthetic debtor profiles for local testing.

| Debtor ID | Risk level | Existing exposure |
|---|---|---:|
| DEB-001 | LOW | €50,000 |
| DEB-002 | MEDIUM | €30,000 |
| DEB-003 | HIGH | €10,000 |
| DEB-004 | LOW | €200,000 |
| DEB-005 | LOW | €250,000 |

Invoice `INV-9001` belonging to supplier `SUP-001` is available as a previously financed invoice for testing duplicate detection.

## 10. Testing

The application includes unit and integration tests covering:

- Eligibility rules and boundary conditions.
- Risk-based pricing.
- Financial calculations and rounding.
- Debtor exposure assessment.
- Financial terms validation.
- Repository behaviour.
- Decision workflow orchestration.
- Financing policy validation.
- REST API request validation and error handling.

### Test results

The latest recorded Maven test execution completed successfully:

```text
Tests run: 62
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

### Manual API testing

Ten scenarios were also exercised using Postman.

| Scenario | Observed result |
|---|---|
| Eligible invoice | FINANCE |
| Disputed invoice | DECLINE |
| 180-day tenor | DECLINE |
| Excessive debtor exposure | DECLINE |
| Unverified invoice | DECLINE |
| Unknown debtor | DECLINE |
| Unsupported currency | DECLINE |
| Negative invoice amount | Validation error |
| Missing verification status | Validation error |
| Previously financed invoice | DECLINE |

## 11. What Surprised Me About Receivables Finance

Before exploring receivables finance, I initially viewed invoice financing as a relatively straightforward calculation: advance a percentage of an invoice and deduct a fee when payment is received.

What surprised me was how much of the decision depends on factors beyond the invoice amount.

### The importance of the debtor

The supplier receives the financing, but the debtor is expected to make the underlying invoice payment. Therefore, assessing the debtor's creditworthiness is particularly important.

A financially sound supplier can still present a risky receivable if its customer is unlikely to pay.

This influenced my decision to separate debtor information from invoice information in the domain model.

### A good invoice is not necessarily a good financing decision

An invoice can be verified, undisputed and associated with a low-risk debtor, yet still be unsuitable for financing because the provider already has significant exposure to that debtor.

This introduced the concept of concentration risk and demonstrated why financing decisions must consider existing portfolio exposure rather than individual invoices in isolation.

### The advance rate is a risk management mechanism

The portion of the invoice that is not advanced creates a financial buffer.

A lower advance rate reduces the provider's initial capital exposure and leaves a larger reserve against fees and potential reductions in the amount collected.

This helped me understand why pricing and advance rates should be connected to risk rather than treated as fixed percentages.

### A financing fee is not the same as profit

The fee earned on an invoice does not directly represent the financing provider's profit.

The provider must also consider its own funding costs, credit losses, operational expenses and the length of time its capital remains outstanding.

This is why the pricing model in this implementation is intentionally presented as a simplified assumption rather than a commercially validated pricing strategy.

Overall, the exercise helped me understand that receivables finance is primarily a risk assessment and capital allocation problem, supported by financial calculations.

## 12. What I Would Build Next With Another Week

With another week, I would prioritise improvements that strengthen financial correctness and operational reliability rather than introduce unnecessary infrastructure.

### 1. Persistent storage and transactional exposure management

Replace the in-memory repositories with PostgreSQL-backed implementations.

Introduce a separate financing acceptance workflow that atomically records the financed invoice and updates debtor exposure.

This would help prevent concurrent requests from exceeding credit limits or financing the same invoice multiple times.

### 2. Improved credit risk and pricing

Integrate with an external credit information provider and incorporate additional risk indicators, including:

- Historical payment behaviour.
- Probability of default.
- Expected credit losses.
- Supplier and debtor financial information.
- Cost of capital.
- Portfolio concentration.

I would also explore offering a reduced advance when a debtor has limited remaining credit capacity.

### 3. Invoice verification and fraud prevention

Introduce stronger verification through accounting platform integrations, invoice document validation and checks against previously submitted receivables.

This would reduce reliance on a caller-provided verification flag.

### 4. Auditability and manual review

Persist decision records together with the evaluation date, input data, policy version, calculated terms and decision reasons.

Introduce a manual review workflow for cases where automatic approval or rejection is inappropriate.

This would allow financing specialists to investigate borderline decisions and provide a stronger audit trail.

### 5. Settlement lifecycle

Extend the application to handle actual invoice collections, partial payments, overdue balances, defaults and reserve releases.

The current engine proposes financing terms but does not manage the subsequent financing lifecycle.
