
# Policy Renewal Service API - Use Case Analysis

## Executive Summary

The **Policy Renewal** feature is a **CRITICAL MISSING CAPABILITY** in the current Insurance Sales System. While the system supports policy creation and termination, it lacks automated renewal functionality for expiring policies. This document explains what policy renewal is, why it's essential for insurance operations, and how it should be implemented.

## Current State Analysis

### Existing Policy Operations

The current [`PolicyOperations`](policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/PolicyOperations.java) interface provides only 3 operations:

```java
public interface PolicyOperations {
    @Get("/{policyNumber}")
    GetPolicyDetailsQueryResult get(@NotNull String policyNumber);
    
    @Post
    CreatePolicyResult create(@Body @NotNull CreatePolicyCommand cmd);
    
    @Post("/terminate")
    TerminatePolicyResult terminate(@Body @NotNull TerminatePolicyCommand cmd);
}
```

**Available Operations**:
1. ✅ **GET** - Retrieve policy details
2. ✅ **CREATE** - Create new policy from offer
3. ✅ **TERMINATE** - End policy coverage

**Missing Operations**:
4. ❌ **RENEW** - Renew expiring policy for next term
5. ❌ **GET_RENEWAL_QUOTE** - Get premium quote before renewal

### Domain Model Analysis

The current [`Policy`](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/domain/Policy.java) and [`PolicyVersion`](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/domain/PolicyVersion.java) entities support versioning, which can be leveraged for renewals:

```java
@Entity
public class Policy {
    private String number;
    private AgentRef agent;
    
    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL)
    private Set<PolicyVersion> versions;  // ← Can support renewal versions
}

@Entity
public class PolicyVersion {
    private Long versionNumber;
    private DateRange coverPeriod;        // ← Current term dates
    private DateRange versionValidityPeriod;
    private BigDecimal totalPremiumAmount;
}
```

**Key Insight**: The versioned model can support renewals by creating a new `PolicyVersion` with an extended `coverPeriod` for the next term.

## What is Policy Renewal?

### Definition

**Policy Renewal** is the process of extending an insurance policy's coverage for an additional term (typically 1 year) when the current term expires. It maintains policy continuity while allowing for premium adjustments based on updated risk factors, claims history, and market conditions.

### Business Purpose

Policy renewals are essential for:

1. **Revenue Continuity**
   - Predictable recurring revenue
   - Customer lifetime value maximization
   - Reduced acquisition costs

2. **Customer Retention**
   - Seamless coverage continuation
   - No coverage gaps
   - Improved customer satisfaction

3. **Risk Management**
   - Re-evaluate risk factors
   - Adjust premiums based on claims
   - Update coverage terms

4. **Operational Efficiency**
   - Automated renewal workflows
   - Reduced manual processing
   - Proactive customer engagement

### Renewal vs. New Policy

| Aspect | Renewal | New Policy |
|--------|---------|------------|
| Policy Number | **Same** | New |
| Underwriting | Simplified/None | Full |
| Premium | Adjusted | Market rate |
| Coverage | Continuous | New start |
| Claims History | Considered | Not applicable |
| Processing Time | Minutes | Days |
| Customer Effort | Minimal | High |

## Renewal Types

### 1. Manual Renewal

**Process**: Agent-initiated renewal with customer approval

**Workflow**:
```
1. System identifies expiring policy (30-60 days before expiry)
2. Agent contacts customer
3. Agent requests renewal quote
4. System calculates new premium
5. Customer reviews and approves
6. Agent submits renewal
7. System creates new policy version
8. Customer receives renewal certificate
```

**Use Cases**:
- High-value policies
- Policies with claims history
- Coverage changes requested
- Premium increases >10%

### 2. Auto-Renewal

**Process**: System-initiated renewal with customer opt-out option

**Workflow**:
```
1. System identifies expiring policy (60 days before expiry)
2. System calculates renewal premium
3. System sends renewal notice to customer (45 days before)
4. Customer has 30 days to opt-out or modify
5. If no opt-out, system auto-renews (15 days before expiry)
6. System creates new policy version
7. Customer receives renewal confirmation
8. Payment schedule updated
```

**Use Cases**:
- Standard policies
- No claims in current term
- Premium change <10%
- Customer opted-in to auto-renewal

## Use Case Scenarios

### 1️⃣ Annual Policy Renewal (Manual)

**Scenario**: Life insurance policy expiring in 30 days

**Current Workaround** (Inefficient):
```
1. Agent manually tracks expiring policies
2. Agent creates new offer from scratch
3. Customer re-enters all information
4. Full underwriting process
5. New policy created with new number
6. Old policy terminated
7. Payment history disconnected
```

**Problems**:
- ❌ Time-consuming (2-3 hours)
- ❌ High risk of coverage gap
- ❌ New policy number confuses customer
- ❌ Payment history lost
- ❌ Poor customer experience
- ❌ High lapse rate

**With Renewal Feature** (Efficient):
```
1. System alerts agent 60 days before expiry
2. Agent requests renewal quote
3. System calculates new premium (considers claims, age, etc.)
4. Agent presents quote to customer
5. Customer approves
6. Agent submits renewal
7. System creates new policy version
8. Same policy number maintained
9. Payment schedule updated
10. Customer receives renewal certificate
```

**Benefits**:
- ✅ Fast (15-20 minutes)
- ✅ No coverage gap
- ✅ Same policy number
- ✅ Payment history preserved
- ✅ Excellent customer experience
- ✅ Low lapse rate

**API Calls**:

**Step 1: Get Renewal Quote**
```json
POST /api/policies/renewal/quote
{
  "policyNumber": "POL-2024-001",
  "renewalDate": "2025-01-01",
  "requestedChanges": {
    "coverageAmount": 500000  // Optional: customer wants to increase
  }
}

Response:
{
  "policyNumber": "POL-2024-001",
  "currentPremium": 1200.00,
  "renewalPremium": 1320.00,
  "premiumIncrease": 120.00,
  "increasePercentage": 10.0,
  "renewalTerm": {
    "from": "2025-01-01",
    "to": "2026-01-01"
  },
  "factors": [
    {
      "factor": "AGE_INCREASE",
      "impact": 50.00,
      "description": "Customer aged from 35 to 36"
    },
    {
      "factor": "CLAIMS_HISTORY",
      "impact": 0.00,
      "description": "No claims in current term"
    },
    {
      "factor": "MARKET_ADJUSTMENT",
      "impact": 70.00,
      "description": "General premium increase"
    }
  ],
  "quoteValidUntil": "2024-12-15"
}
```

**Step 2: Execute Renewal**
```json
POST /api/policies/renew
{
  "policyNumber": "POL-2024-001",
  "renewalDate": "2025-01-01",
  "acceptedPremium": 1320.00,
  "agentLogin": "agent001",
  "customerConfirmation": true,
  "paymentMethod": "AUTO_DEBIT"
}

Response:
{
  "policyNumber": "POL-2024-001",
  "newVersionNumber": 2,
  "renewalTerm": {
    "from": "2025-01-01",
    "to": "2026-01-01"
  },
  "premium": 1320.00,
  "status": "RENEWED",
  "certificateUrl": "/documents/POL-2024-001-renewal-cert.pdf"
}
```

### 2️⃣ Auto-Renewal Workflow

**Scenario**: Standard home insurance with auto-renewal enabled

**Automated Process**:

**Day -60 (60 days before expiry)**:
```
System Job: RenewalNotificationJob
1. Identifies policies expiring in 60 days
2. Calculates renewal premium
3. Generates renewal quote
4. Sends email to customer with quote
5. Provides opt-out link
```

**Day -45 (45 days before expiry)**:
```
System Job: RenewalReminderJob
1. Checks if customer opted out
2. If not, sends reminder email
3. Highlights premium changes
4. Reminds of opt-out deadline
```

**Day -30 (30 days before expiry)**:
```
System Job: RenewalFinalNoticeJob
1. Checks if customer opted out
2. If not, sends final notice
3. Confirms auto-renewal will proceed
4. Last chance to opt-out
```

**Day -15 (15 days before expiry)**:
```
System Job: AutoRenewalExecutionJob
1. Checks if customer opted out
2. If not opted out:
   - Executes renewal
   - Creates new policy version
   - Updates payment schedule
   - Sends confirmation email
   - Generates renewal certificate
```

**Day 0 (Expiry date)**:
```
System Job: RenewalVerificationJob
1. Verifies renewal completed
2. Confirms no coverage gap
3. Sends welcome back message
4. Updates dashboard metrics
```

**API Implementation**:

```json
POST /api/policies/auto-renew/configure
{
  "policyNumber": "POL-2024-001",
  "autoRenewEnabled": true,
  "maxPremiumIncreasePercent": 15.0,  // Auto-renew only if increase ≤15%
  "notificationPreferences": {
    "email": true,
    "sms": true,
    "daysBeforeExpiry": [60, 45, 30, 15]
  }
}
```

### 3️⃣ Renewal with Coverage Changes

**Scenario**: Customer wants to increase coverage during renewal

**Workflow**:
```
1. Customer requests renewal with higher coverage
2. System calculates new premium
3. May require simplified underwriting
4. Customer approves new terms
5. Renewal executed with updated coverage
```

**API Call**:
```json
POST /api/policies/renew
{
  "policyNumber": "POL-2024-001",
  "renewalDate": "2025-01-01",
  "coverageChanges": {
    "LIFE_COVER": {
      "currentAmount": 250000,
      "newAmount": 500000
    }
  },
  "underwritingRequired": true
}

Response:
{
  "policyNumber": "POL-2024-001",
  "status": "PENDING_UNDERWRITING",
  "estimatedPremium": 1800.00,
  "underwritingReference": "UW-2024-12345",
  "expectedDecisionDate": "2024-12-20"
}
```

### 4️⃣ Renewal Decline (Lapse)

**Scenario**: Customer chooses not to renew

**Workflow**:
```
1. Customer receives renewal notice
2. Customer opts out or doesn't respond
3. System marks policy for lapse
4. Final reminder sent
5. Policy lapses on expiry date
6. Grace period may apply
```

**API Call**:
```json
POST /api/policies/renewal/decline
{
  "policyNumber": "POL-2024-001",
  "declineReason": "FOUND_BETTER_RATE",
  "customerFeedback": "Competitor offered 20% lower premium"
}

Response:
{
  "policyNumber": "POL-2024-001",
  "status": "RENEWAL_DECLINED",
  "lapseDate": "2025-01-01",
  "gracePeriodDays": 30,
  "reinstatementEligible": true
}
```

## Proposed Implementation

### API Design

#### 1. PolicyRenewalOperations Interface

**File**: `policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/PolicyRenewalOperations.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1;

import org.springframework.web.bind.annotation.*;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.renewpolicy.*;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getrenewalquote.*;

import javax.validation.constraints.NotNull;

public interface PolicyRenewalOperations {
    
    /**
     * Get renewal quote for an expiring policy.
     * Calculates new premium based on risk factors and claims history.
     * 
     * @param query Query containing policy number and renewal date
     * @return Renewal quote with premium breakdown
     */
    @PostMapping("/renewal/quote")
    GetRenewalQuoteResult getRenewalQuote(
        @RequestBody @NotNull GetRenewalQuoteQuery query
    );
    
    /**
     * Renew a policy for the next term.
     * Creates new policy version with extended coverage period.
     * 
     * @param cmd Renewal command with policy number and terms
     * @return Result containing new version and renewal details
     */
    @PostMapping("/renew")
    RenewPolicyResult renew(
        @RequestBody @NotNull RenewPolicyCommand cmd
    );
    
    /**
     * Configure auto-renewal settings for a policy.
     * 
     * @param cmd Configuration command
     * @return Configuration result
     */
    @PostMapping("/renewal/auto-configure")
    ConfigureAutoRenewalResult configureAutoRenewal(
        @RequestBody @NotNull ConfigureAutoRenewalCommand cmd
    );
    
    /**
     * Decline renewal (customer opts out).
     * 
     * @param cmd Decline command with reason
     * @return Decline confirmation
     */
    @PostMapping("/renewal/decline")
    DeclineRenewalResult declineRenewal(
        @RequestBody @NotNull DeclineRenewalCommand cmd
    );
    
    /**
     * Get list of policies eligible for renewal.
     * 
     * @param daysBeforeExpiry Number of days before expiry
     * @return List of expiring policies
     */
    @GetMapping("/renewal/expiring")
    ExpiringPoliciesResult getExpiringPolicies(
        @RequestParam int daysBeforeExpiry
    );
}
```

#### 2. GetRenewalQuoteQuery

**File**: `policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/queries/getrenewalquote/GetRenewalQuoteQuery.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getrenewalquote;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Map;

public class GetRenewalQuoteQuery {
    
    @NotNull
    private String policyNumber;
    
    @NotNull
    private LocalDate renewalDate;
    
    // Optional: requested coverage changes
    private Map<String, Object> requestedChanges;
    
    // Constructors, getters, setters...
}
```

#### 3. GetRenewalQuoteResult

**File**: `policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/queries/getrenewalquote/GetRenewalQuoteResult.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getrenewalquote;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class GetRenewalQuoteResult {
    private String policyNumber;
    private BigDecimal currentPremium;
    private BigDecimal renewalPremium;
    private BigDecimal premiumDifference;
    private Double increasePercentage;
    private LocalDate renewalFrom;
    private LocalDate renewalTo;
    private List<PremiumFactor> factors;
    private LocalDate quoteValidUntil;
    private boolean underwritingRequired;
    
    // Nested class for premium factors
    public static class PremiumFactor {
        private String factor;
        private BigDecimal impact;
        private String description;
        // Getters, setters...
    }
    
    // Constructors, getters, setters...
}
```

#### 4. RenewPolicyCommand

**File**: `policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/commands/renewpolicy/RenewPolicyCommand.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.renewpolicy;

import pl.altkom.asc.lab.micronaut.poc.command.bus.api.Command;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public class RenewPolicyCommand implements Command<RenewPolicyResult> {
    
    @NotNull
    private String policyNumber;
    
    @NotNull
    private LocalDate renewalDate;
    
    @NotNull
    private BigDecimal acceptedPremium;
    
    private String agentLogin;
    
    private boolean customerConfirmation;
    
    private String paymentMethod;
    
    // Optional: coverage changes
    private Map<String, Object> coverageChanges;
    
    // Constructors, getters, setters...
}
```

#### 5. RenewPolicyResult

**File**: `policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/commands/renewpolicy/RenewPolicyResult.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.renewpolicy;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RenewPolicyResult {
    private String policyNumber;
    private Long newVersionNumber;
    private LocalDate renewalFrom;
    private LocalDate renewalTo;
    private BigDecimal premium;
    private String status;  // RENEWED, PENDING_UNDERWRITING, PENDING_PAYMENT
    private String certificateUrl;
    
    // Constructors, getters, setters...
}
```

### Domain Logic

#### 6. Policy Domain Enhancement

**File**: `policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/domain/Policy.java`

Add renewal method:

```java
public void renew(
    LocalDate renewalDate,
    LocalDate renewalEndDate,
    BigDecimal newPremium,
    Map<String, BigDecimal> coversPrices
) {
    PolicyVersion currentVersion = versions().lastVersion();
    
    // Validate renewal date is after current period
    if (!renewalDate.isEqual(currentVersion.getCoverPeriod().getTo().plusDays(1))) {
        throw new BusinessException("RENEWAL_DATE_MUST_BE_DAY_AFTER_EXPIRY");
    }
    
    // Validate policy is not already renewed
    if (currentVersion.getCoverPeriod().getTo().isAfter(LocalDate.now())) {
        // Check if there's already a future version
        boolean hasRenewal = versions().stream()
            .anyMatch(v -> v.getCoverPeriod().getFrom().isAfter(currentVersion.getCoverPeriod().getTo()));
        if (hasRenewal) {
            throw new BusinessException("POLICY_ALREADY_RENEWED");
        }
    }
    
    // Create renewal version
    Long newVersionNumber = currentVersion.getVersionNumber() + 1;
    versions().add(
        newVersionNumber,
        currentVersion.getProductCode(),
        currentVersion.getPolicyHolder(),
        currentVersion.getAccountNumber(),
        DateRange.between(renewalDate, renewalEndDate),
        DateRange.between(renewalDate, renewalEndDate),
        newPremium,
        coversPrices
    );
}

public boolean isEligibleForRenewal(LocalDate asOfDate) {
    PolicyVersion currentVersion = versions().lastVersion();
    LocalDate expiryDate = currentVersion.getCoverPeriod().getTo();
    
    // Eligible if expiring within next 90 days
    return asOfDate.isBefore(expiryDate) && 
           asOfDate.plusDays(90).isAfter(expiryDate);
}

public int getDaysUntilExpiry(LocalDate asOfDate) {
    PolicyVersion currentVersion = versions().lastVersion();
    return (int) ChronoUnit.DAYS.between(asOfDate, currentVersion.getCoverPeriod().getTo());
}
```

### Command Handlers

#### 7. GetRenewalQuoteHandler

**File**: `policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/queries/getrenewalquote/GetRenewalQuoteHandler.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.queries.getrenewalquote;

import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.domain.*;
import pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.restclient.PricingClient;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.queries.getrenewalquote.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class GetRenewalQuoteHandler {
    
    private final PolicyRepository policyRepository;
    private final PricingClient pricingClient;
    private final RenewalPremiumCalculator premiumCalculator;
    
    public GetRenewalQuoteHandler(
        PolicyRepository policyRepository,
        PricingClient pricingClient,
        RenewalPremiumCalculator premiumCalculator
    ) {
        this.policyRepository = policyRepository;
        this.pricingClient = pricingClient;
        this.premiumCalculator = premiumCalculator;
    }
    
    public GetRenewalQuoteResult handle(GetRenewalQuoteQuery query) {
        // 1. Get existing policy
        Policy policy = policyRepository.getByNumber(query.getPolicyNumber());
        PolicyVersion currentVersion = policy.versions().lastVersion();
        
        // 2. Validate renewal eligibility
        if (!policy.isEligibleForRenewal(LocalDate.now())) {
            throw new BusinessException("POLICY_NOT_ELIGIBLE_FOR_RENEWAL");
        }
        
        // 3. Calculate renewal premium
        RenewalQuote quote = premiumCalculator.calculateRenewalPremium(
            policy,
            query.getRenewalDate(),
            query.getRequestedChanges()
        );
        
        // 4. Build result
        BigDecimal currentPremium = currentVersion.getTotalPremiumAmount();
        BigDecimal difference = quote.getRenewalPremium().subtract(currentPremium);
        Double percentage = difference
            .divide(currentPremium, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .doubleValue();
        
        return new GetRenewalQuoteResult(
            policy.getNumber(),
            currentPremium,
            quote.getRenewalPremium(),
            difference,
            percentage,
            query.getRenewalDate(),
            query.getRenewalDate().plusYears(1),
            quote.getFactors(),
            LocalDate.now().plusDays(30),  // Quote valid for 30 days
            quote.isUnderwritingRequired()
        );
    }
}
```

#### 8. RenewPolicyHandler

**File**: `policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/commands/RenewPolicyHandler.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.commands;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pl.altkom.asc.lab.micronaut.poc.command.bus.CommandHandler;
import pl.altkom.asc.lab.micronaut.poc.policy.domain.*;
import pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.kafka.EventPublisher;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.renewpolicy.*;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events.PolicyRenewedEvent;

import java.time.LocalDate;

@Component
public class RenewPolicyHandler implements CommandHandler<RenewPolicyResult, RenewPolicyCommand> {
    
    private final PolicyRepository policyRepository;
    private final EventPublisher eventPublisher;
    
    public RenewPolicyHandler(
        PolicyRepository policyRepository,
        EventPublisher eventPublisher
    ) {
        this.policyRepository = policyRepository;
        this.eventPublisher = eventPublisher;
    }
    
    @Transactional
    @Override
    public RenewPolicyResult handle(RenewPolicyCommand cmd) {
        // 1. Get existing policy
        Policy policy = policyRepository.getByNumber(cmd.getPolicyNumber());
        
        // 2. Validate renewal
        validateRenewal(policy, cmd);
        
        // 3. Execute renewal
        LocalDate renewalEndDate = cmd.getRenewalDate().plusYears(1);
        policy.renew(
            cmd.getRenewalDate(),
            renewalEndDate,
            cmd.getAcceptedPremium(),
            extractCoversPrices(cmd)
        );
        
        // 4. Save policy
        policyRepository.save(policy);
        
        // 5. Publish event
        PolicyVersion newVersion = policy.versions().lastVersion();
        eventPublisher.policyRenewedEvent(
            policy.getNumber(),
            createRenewalEvent(policy, newVersion, cmd)
        );
        
        // 6. Return result
        return new RenewPolicyResult(
            policy.getNumber(),
            newVersion.getVersionNumber(),
            cmd.getRenewalDate(),
            renewalEndDate,
            cmd.getAcceptedPremium(),
            "RENEWED",
            generateCertificateUrl(policy.getNumber())
        );
    }
    
    private void validateRenewal(Policy policy, RenewPolicyCommand cmd) {
        PolicyVersion currentVersion = policy.versions().lastVersion();
        
        // Check if renewal date is correct
        LocalDate expectedRenewalDate = currentVersion.getCoverPeriod().getTo().plusDays(1);
        if (!cmd.getRenewalDate().isEqual(expectedRenewalDate)) {
            throw new BusinessException("INVALID_RENEWAL_DATE");
        }
        
        // Check if customer confirmation received
        if (!cmd.isCustomerConfirmation()) {
            throw new BusinessException("CUSTOMER_CONFIRMATION_REQUIRED");
        }
        
        // Check if policy is not already renewed
        if (policy.versions().stream()
            .anyMatch(v -> v.getCoverPeriod().getFrom().isAfter(currentVersion.getCoverPeriod().getTo()))) {
            throw new BusinessException("POLICY_ALREADY_RENEWED");
        }
    }
    
    private PolicyRenewedEvent createRenewalEvent(
        Policy policy, 
        PolicyVersion newVersion, 
        RenewPolicyCommand cmd
    ) {
        return new PolicyRenewedEvent(
            policy.getNumber(),
            newVersion.getVersionNumber(),
            cmd.getRenewalDate(),
            newVersion.getCoverPeriod().getTo(),
            cmd.getAcceptedPremium(),
            cmd.getAgentLogin()
        );
    }
    
    // Additional helper methods...
}
```

### Scheduled Jobs

#### 9. RenewalNotificationJob

**File**: `policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/adapters/jobs/RenewalNotificationJob.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.domain.*;

import java.time.LocalDate;
import java.util.List;

@Component
public class RenewalNotificationJob {
    
    private final PolicyRepository policyRepository;
    private final RenewalNotificationService notificationService;
    
    public RenewalNotificationJob(
        PolicyRepository policyRepository,
        RenewalNotificationService notificationService
    ) {
        this.policyRepository = policyRepository;
        this.notificationService = notificationService;
    }
    
    /**
     * Runs daily at 9 AM to identify and notify expiring policies
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void notifyExpiringPolicies() {
        LocalDate today = LocalDate.now();
        
        // Notify policies expiring in 60 days
        List<Policy> expiring60Days = policyRepository
            .findExpiringBetween(today.plusDays(59), today.plusDays(61));
        expiring60Days.forEach(policy -> 
            notificationService.sendRenewalNotice(policy, 60)
        );
        
        // Remind policies expiring in 45 days
        List<Policy> expiring45Days = policyRepository
            .findExpiringBetween(today.plusDays(44), today.plusDays(46));
        expiring45Days.forEach(policy -> 
            notificationService.sendRenewalReminder(policy, 45)
        );
        
        // Final notice for policies expiring in 30 days
        List<Policy> expiring30Days = policyRepository
            .findExpiringBetween(today.plusDays(29), today.plusDays(31));
        expiring30Days.forEach(policy -> 
            notificationService.sendRenewalFinalNotice(policy, 30)
        );
    }
}
```

#### 10. AutoRenewalExecutionJob

**File**: `policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/adapters/jobs/AutoRenewalExecutionJob.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.infrastructure.adapters.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import pl.altkom.asc.lab.micronaut.poc.policy.domain.*;
import pl.altkom.asc.lab.micronaut.poc.policy.commands.RenewPolicyHandler;
import pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.commands.renewpolicy.RenewPolicyCommand;

import java.time.LocalDate;
import java.util.List;

@Component
public class AutoRenewalExecutionJob {
    
    private final PolicyRepository policyRepository;
    private final AutoRenewalConfigRepository autoRenewalConfigRepository;
    private final RenewPolicyHandler renewPolicyHandler;
    private final RenewalPremiumCalculator premiumCalculator;
    
    public AutoRenewalExecutionJob(
        PolicyRepository policyRepository,
        AutoRenewalConfigRepository autoRenewalConfigRepository,
        RenewPolicyHandler renewPolicyHandler,
        RenewalPremiumCalculator premiumCalculator
    ) {
        this.policyRepository = policyRepository;
        this.autoRenewalConfigRepository = autoRenewalConfigRepository;
        this.renewPolicyHandler = renewPolicyHandler;
        this.premiumCalculator = premiumCalculator;
    }
    
    /**
     * Runs daily at 2 AM to execute auto-renewals
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void executeAutoRenewals() {
        LocalDate today = LocalDate.now();
        
        // Find policies expiring in 15 days
        List<Policy> expiringPolicies = policyRepository
            .findExpiringBetween(today.plusDays(14), today.plusDays(16));
        
        for (Policy policy : expiringPolicies) {
            // Check if auto-renewal is configured
            AutoRenewalConfig config = autoRenewalConfigRepository
                .findByPolicyNumber(policy.getNumber());
            
            if (config != null && config.isEnabled() && !config.isOptedOut()) {
                try {
                    // Calculate renewal premium
                    RenewalQuote quote = premiumCalculator.calculateRenewalPremium(
                        policy,
                        policy.versions().lastVersion().getCoverPeriod().getTo().plusDays(1),
                        null
                    );
                    
                    // Check if premium increase is within acceptable range
                    if (isPremiumIncreaseAcceptable(policy, quote, config)) {
                        // Execute auto-renewal
                        RenewPolicyCommand cmd = new RenewPolicyCommand(
                            policy.getNumber(),
                            policy.versions().lastVersion().getCoverPeriod().getTo().plusDays(1),
                            quote.getRenewalPremium(),
                            "SYSTEM_AUTO_RENEWAL",
                            true,
                            config.getPaymentMethod(),
                            null
                        );
                        
                        renewPolicyHandler.handle(cmd);
                        
                        log.info("Auto-renewed policy: {}", policy.getNumber());
                    } else {
                        log.warn("Auto-renewal skipped for policy {} - premium increase too high", 
                            policy.getNumber());
                        // Send notification to customer
                    }
                } catch (Exception e) {
                    log.error("Failed to auto-renew policy: {}", policy.getNumber(), e);
                    // Send notification to agent
                }
            }
        }
    }
    
    private boolean isPremiumIncreaseAcceptable(
        Policy policy, 
        RenewalQuote quote, 
        AutoRenewalConfig config
    ) {
        BigDecimal currentPremium = policy.versions().lastVersion().getTotalPremiumAmount();
        BigDecimal increase = quote.getRenewalPremium().subtract(currentPremium);
        double increasePercent = increase
            .divide(currentPremium, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .doubleValue();
        
        return increasePercent <= config.getMaxPremiumIncreasePercent();
    }
}
```

### Event Publishing

#### 11. PolicyRenewedEvent

**File**: `policy-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/service/api/v1/events/PolicyRenewedEvent.java`

```java
package pl.altkom.asc.lab.micronaut.poc.policy.service.api.v1.events;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PolicyRenewedEvent {
    private String policyNumber;
    private Long newVersionNumber;
    private LocalDate renewalFrom;
    private LocalDate renewalTo;
    private BigDecimal renewalPremium;
    private BigDecimal previousPremium;
    private String agentLogin;
    private boolean autoRenewal;
    
    // Constructors, getters, setters...
}
```

## Integration Points

### 1. Payment Service Integration

When a policy is renewed:

```java
// Payment Service listens to PolicyRenewedEvent
@KafkaListener(topics = "policy-renewed")
public void handlePolicyRenewed(PolicyRenewedEvent event) {
    PolicyAccount account = policyAccountRepository
        .findByPolicyNumber(event.getPolicyNumber());
    
    // Create expected payments for new term
    LocalDate paymentDate = event.getRenewalFrom();
    BigDecimal monthlyPremium = event.getRenewalPremium().divide(
        BigDecimal.valueOf(12), 
        2, 
        RoundingMode.HALF_UP
    );
    
    for (int month = 0; month < 12; month++) {
        account.expectedPayment(
            monthlyPremium,
            paymentDate.plusMonths(month)
        );
    }
    
    policyAccountRepository.save(account);
}
```

### 2. Dashboard Service Integration

```java
// Dashboard Service updates renewal metrics
@KafkaListener(topics = "policy-renewed")
public void handlePolicyRenewed(PolicyRenewedEvent event) {
    // Update renewal rate metrics
    updateRenewalRate(event.getPolicyNumber());
    
    // Update agent performance
    if (!event.isAutoRenewal()) {
        updateAgentRenewals(event.getAgentLogin());
    }
    
    // Track premium changes
    trackPremiumTrend(
        event.getPolicyNumber(),
        event.getPreviousPremium(),
        event.getRenewalPremium()
    );
}
```

### 3. Documents Service Integration

```java
// Generate renewal certificate
@KafkaListener(topics = "policy-renewed")
public void handlePolicyRenewed(PolicyRenewedEvent event) {
    generateDocument(
        "POLICY_RENEWAL_CERTIFICATE",
        event.getPolicyNumber(),
        event
    );
}
```

### 4. Notification Service Integration

```java
// Send renewal confirmation
@KafkaListener(topics = "policy-renewed")
public void handlePolicyRenewed(PolicyRenewedEvent event) {
    Policy policy = policyRepository.getByNumber(event.getPolicyNumber());
    
    // Email confirmation
    emailService.sendRenewalConfirmation(
        policy.versions().lastVersion().getPolicyHolder().getEmail(),
        policy,
        event
    );
    
    // SMS notification
    smsService.sendRenewalSMS(
        policy.versions().lastVersion().getPolicyHolder().getPhone(),
        policy.getNumber(),
        event.getRenewalFrom()
    );
}
```

## Business Rules

### Renewal Eligibility Rules

1. **Timing Rules**
   - Renewal can be initiated 90 days before expiry
   - Auto-renewal executes 15 days before expiry
   - Grace period of 30 days after expiry

2. **Policy Status Rules**
   - Policy must be active
   - No pending claims
   - Premium payments up to date
   - Not already renewed

3. **Premium Rules**
   - Premium recalculation based on:
     - Age increase
     - Claims history
     - Market adjustments
     - Coverage changes
   - Auto-renewal only if increase ≤ configured threshold

4. **Underwriting Rules**
   - No underwriting for standard renewals
   - Simplified underwriting if:
     - Coverage increase >20%
     - Claims in current term
     - Age >65
   - Full underwriting if:
     - Coverage increase >50%
     - Multiple claims
     - Health condition changes

### Auto-Renewal Rules

1. **Opt-In Required**
   - Customer must explicitly enable auto-renewal
   - Can be disabled anytime
   - Confirmation required at setup

2. **Premium Threshold**
   - Auto-renewal only if increase ≤ threshold (default 15%)
   - If exceeded, manual renewal required
   - Customer notified of threshold breach

3. **Notification Requirements**
   - 60 days notice with quote
   - 45 days reminder
   - 30 days final notice
   - 15 days execution confirmation

4. **Opt-Out Period**
   - Customer can opt-out until 15 days before expiry
   - Simple opt-out process (email link, portal)
   - Confirmation sent immediately

## Renewal Metrics & KPIs

### Key Metrics to Track

1. **Renewal Rate**
   ```
   Renewal Rate = (Renewed Policies / Expiring Policies) × 100
   Target: >85%
   ```

2. **Auto-Renewal Rate**
   ```
   Auto-Renewal Rate = (Auto-Renewed / Total Renewed) × 100
   Target: >60%
   ```

3. **Average Premium Change**
   ```
   Avg Premium Change = Σ(New Premium - Old Premium) / Count
   Target: <10% increase
   ```

4. **Lapse Rate**
   ```
   Lapse Rate = (Lapsed Policies / Expiring Policies) × 100
   Target: <15%
   ```

5. **Renewal Processing Time**
   ```
   Avg Time = Σ(Renewal Completion Time) / Count
   Target: <20 minutes
   ```

### Dashboard Widgets

1. **Expiring Policies Widget**
   - Count by days until expiry (30, 60, 90 days)
   - Total premium at risk
   - Renewal status breakdown

2. **Renewal Performance Widget**
   - Renewal rate trend
   - Auto-renewal adoption
   - Premium change distribution

3. **Agent Renewal Leaderboard**
   - Top agents by renewal count
   - Renewal rate by agent
   - Average premium increase

## Comparison: Current vs. With Renewal

### Scenario: Annual Policy Renewal

#### Current Process (Without Renewal Feature)

```
┌─────────────────────────────────────────────────────────────┐
│ 30 Days Before Expiry                                       │
├─────────────────────────────────────────────────────────────┤
│ ❌ No automated notification                                │
│ ❌ Agent must manually track expiring policies              │
│ ❌ Customer unaware of upcoming expiry                      │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ Customer Calls to Renew                                     │
├─────────────────────────────────────────────────────────────┤
│ 1. Agent creates new offer (30 min)                         │
│ 2. Customer re-enters information                           │
│ 3. Full underwriting required                               │
│ 4. Pricing recalculation                                    │
│ 5. New policy created (new number)                          │
│ 6. Old policy terminated                                    │
│ 7. Payment account recreated                                │
│ 8. Documents regenerated                                    │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ Result: Poor Experience                                     │
├─────────────────────────────────────────────────────────────┤
│ ⏱️  Time: 2-3 hours                                          │
│ 💰 Cost: High operational cost                              │
│ 😞 Satisfaction: Low                                         │
│ 📉 Lapse Rate: 25-30%                                        │
│ ❌ Coverage Gap Risk: High                                   │
└─────────────────────────────────────────────────────────────┘
```

#### With Renewal Feature

```
┌─────────────────────────────────────────────────────────────┐
│ 60 Days Before Expiry                                       │
├─────────────────────────────────────────────────────────────┤
│ ✅ System sends renewal notice with quote                   │
│ ✅ Customer reviews premium online                          │
│ ✅ One-click renewal option                                 │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 45 Days Before Expiry                                       │
├─────────────────────────────────────────────────────────────┤
│ ✅ Automated reminder sent                                  │
│ ✅ Customer can modify coverage                             │
│ ✅ Instant quote for changes                                │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 15 Days Before Expiry                                       │
├─────────────────────────────────────────────────────────────┤
│ ✅ Auto-renewal executes (if enabled)                       │
│ ✅ Same policy number maintained                            │
│ ✅ Payment schedule updated                                 │
│ ✅ Renewal certificate generated                            │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ Result: Excellent Experience                                │
├─────────────────────────────────────────────────────────────┤
│ ⏱️  Time: 2-3 minutes (auto) or 15-20 min (manual)          │
│ 💰 Cost: Minimal operational cost                           │
│ 😊 Satisfaction: High                                        │
│ 📈 Lapse Rate: 10-15%                