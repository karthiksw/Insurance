# Payment Reconciliation & Exception Handling Analysis

## Overview

This document analyzes the Payment Reconciliation and Exception Handling mechanisms in the **Payment Service** and **Dashboard Service** of the Insurance Sales System.

## 1. Payment Service - Reconciliation Architecture

### 1.1 Core Components

#### A. Domain Model

**File**: [`payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java)

The [`PolicyAccount`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java:14) entity is the central aggregate for payment reconciliation:

```java
@Entity
@Table(name = "policy_account")
public class PolicyAccount {
    @Id
    @GeneratedValue
    private Long id;
    
    @Column(name = "policy_number")
    private String policyNumber;
    
    @Column(name = "policy_account_number")
    private String policyAccountNumber;
    
    @OneToMany(mappedBy = "policyAccount", cascade = CascadeType.ALL)
    private List<AccountingEntry> entries;
}
```

**Key Methods**:
- [`expectedPayment()`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java:44) - Records expected premium payments
- [`inPayment()`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java:48) - Records actual incoming payments from bank
- [`outPayment()`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java:52) - Records outgoing payments (claims, refunds)
- [`balanceAt()`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java:56) - Calculates account balance at any point in time

#### B. Accounting Entry Hierarchy

**Base Class**: [`AccountingEntry`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/AccountingEntry.java:11)

```java
@Entity
@Inheritance
@Table(name = "accounting_entry")
@DiscriminatorColumn(name = "entry_type")
public abstract class AccountingEntry {
    @Column(name = "creation_date")
    private LocalDate creationDate;
    
    @Column(name = "effective_date")
    private LocalDate effectiveDate;
    
    @Column(name = "amount")
    private BigDecimal amount;
    
    public abstract BigDecimal apply(BigDecimal state);
}
```

**Concrete Implementations**:

1. **[`ExpectedPayment`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/ExpectedPayment.java:10)** - Premium due
   ```java
   @Override
   public BigDecimal apply(BigDecimal state) {
       return state.subtract(getAmount()); // Decreases balance (liability)
   }
   ```

2. **[`InPayment`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/InPayment.java:10)** - Payment received
   ```java
   @Override
   public BigDecimal apply(BigDecimal state) {
       return state.add(getAmount()); // Increases balance (asset)
   }
   ```

3. **[`OutPayment`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/OutPayment.java)** - Payment sent out
   ```java
   @Override
   public BigDecimal apply(BigDecimal state) {
       return state.subtract(getAmount()); // Decreases balance
   }
   ```

### 1.2 Reconciliation Process

#### A. Bank Statement Import Job

**File**: [`BankStatementImportJob.java`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/infrastructure/adapters/jobs/BankStatementImportJob.java:11)

```java
@Component
public class BankStatementImportJob {
    
    @Scheduled(fixedRate = 28800000) // Runs every 8 hours
    public void importBankStatement() {
        log.info("Starting bank statement import job");
        inPaymentRegistrationService.registerInPayments(
            jobCfg.getImportDir(), 
            LocalDate.now()
        );
    }
}
```

**Reconciliation Flow**:
1. **Scheduled Execution**: Runs every 8 hours automatically
2. **File Location**: Reads from configured import directory
3. **Date-based**: Processes files for current date
4. **Automated**: No manual intervention required

#### B. Payment Registration Service

**File**: [`InPaymentRegistrationService.java`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/InPaymentRegistrationService.java:11)

```java
@Service
public class InPaymentRegistrationService {
    
    @Transactional
    public void registerInPayments(String directory, LocalDate date) {
        // 1. Locate bank statement file
        BankStatementFile fileToImport = new BankStatementFile(directory, date);
        
        // 2. Check if file exists
        if (!fileToImport.exists()) {
            return; // Silent failure - no exception thrown
        }
        
        // 3. Read all bank statements
        List<BankStatement> bankStatements = fileToImport.read();
        
        // 4. Register each payment
        bankStatements.forEach(this::registerInPayment);
        
        // 5. Mark file as processed
        fileToImport.markProcessed();
    }
    
    private void registerInPayment(BankStatement bankStatement) {
        policyAccountRepository
            .findByPolicyAccountNumber(bankStatement.getAccountNumber())
            .ifPresent(account -> {
                account.inPayment(
                    bankStatement.getAmount(), 
                    bankStatement.getAccountingDate()
                );
            });
    }
}
```

**Reconciliation Logic**:
1. **File-based**: Reads CSV files from bank
2. **Account Matching**: Matches by policy account number
3. **Automatic Recording**: Creates InPayment entries
4. **File Management**: Renames processed files with `_processed_` prefix
5. **Idempotency**: Processed files are skipped on subsequent runs

#### C. Bank Statement File Handler

**File**: [`BankStatementFile.java`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/BankStatementFile.java:16)

```java
class BankStatementFile {
    
    // File naming convention: bankStatements_YYYY_M_D.csv
    private String constructFileNameFromDate(LocalDate importDate) {
        return String.format(
            "bankStatements_%d_%d_%d.csv", 
            importDate.getYear(), 
            importDate.getMonthValue(), 
            importDate.getDayOfMonth()
        );
    }
    
    // CSV Format: RFC4180 with headers
    List<BankStatement> read() {
        Iterable<CSVRecord> records = CSVFormat
            .RFC4180
            .withFirstRecordAsHeader()
            .parse(reader);
        // Columns: [0]=?, [1]=?, [2]=accountingDate, 
        //          [3]=accountNumber, [4]=amount
    }
    
    // Marks file as processed
    void markProcessed() {
        new File(fullPath()).renameTo(
            new File(processedFullPath())
        );
    }
}
```

**CSV File Structure**:
```csv
Column1,Column2,AccountingDate,AccountNumber,Amount
?,?,2024-01-15,POL-12345-ACC,1500.00
?,?,2024-01-15,POL-67890-ACC,2000.00
```

### 1.3 Balance Calculation

**Algorithm**: Event Sourcing Pattern

```java
public BigDecimal balanceAt(LocalDate effectiveDate) {
    // 1. Get all entries up to effective date
    List<AccountingEntry> effectiveEntries = entries.stream()
        .sorted(Comparator.comparing(AccountingEntry::getCreationDate))
        .filter(e -> e.isEffectiveOn(effectiveDate))
        .collect(Collectors.toList());
    
    // 2. Apply each entry in sequence
    BigDecimal balance = BigDecimal.ZERO;
    for (AccountingEntry entry : effectiveEntries) {
        balance = entry.apply(balance);
    }
    
    return balance;
}
```

**Balance Calculation Example**:
```
Initial Balance: 0.00

1. ExpectedPayment(1000.00, due: 2024-01-01)
   Balance: 0.00 - 1000.00 = -1000.00 (customer owes)

2. InPayment(1000.00, received: 2024-01-05)
   Balance: -1000.00 + 1000.00 = 0.00 (paid in full)

3. ExpectedPayment(1000.00, due: 2024-02-01)
   Balance: 0.00 - 1000.00 = -1000.00 (next premium due)

4. InPayment(500.00, received: 2024-02-03)
   Balance: -1000.00 + 500.00 = -500.00 (partial payment)
```

## 2. Exception Handling

### 2.1 Payment Service Exceptions

#### A. Custom Exception Hierarchy

**File**: [`payment-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/service/api/v1/exceptions/`](payment-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/service/api/v1/exceptions/)

**Exception Types**:

1. **[`PolicyAccountNotFound`](payment-service-api/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/service/api/v1/exceptions/PolicyAccountNotFound.java)**
   - **Thrown When**: Account balance requested for non-existent account
   - **HTTP Status**: 404 Not Found
   - **Usage**: [`PaymentController.accountBalance()`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/infrastructure/adapters/web/PaymentController.java:28)
   ```java
   @Override
   public PolicyAccountBalanceDto accountBalance(String accountNumber) {
       return policyAccountRepository
           .findByPolicyAccountNumber(accountNumber)
           .map(account -> new PolicyAccountBalanceDto(...))
           .orElseThrow(() -> new PolicyAccountNotFound(accountNumber));
   }
   ```

2. **[`BankStatementsFileNotFound`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/BankStatementFile.java:45)**
   - **Thrown When**: Bank statement CSV file doesn't exist
   - **Handling**: Logged and wrapped in custom exception
   ```java
   catch (FileNotFoundException ex) {
       log.error("Bank statement file not found. Looking for " + path, ex);
       throw new BankStatementsFileNotFound(ex);
   }
   ```

3. **[`BankStatementsFileReadingError`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/BankStatementFile.java:48)**
   - **Thrown When**: Error reading/parsing CSV file
   - **Handling**: Logged and wrapped in custom exception
   ```java
   catch (IOException ex) {
       log.error("Error while processing file " + path, ex);
       throw new BankStatementsFileReadingError(ex);
   }
   ```

#### B. Exception Handling Strategy

**1. Silent Failures** (Reconciliation Job):
```java
@Transactional
public void registerInPayments(String directory, LocalDate date) {
    BankStatementFile fileToImport = new BankStatementFile(directory, date);
    
    if (!fileToImport.exists()) {
        return; // No exception - just skip
    }
    // ... process file
}
```

**Rationale**: 
- Scheduled job runs every 8 hours
- Missing file is expected (not all days have statements)
- Prevents job failure spam in logs

**2. Graceful Degradation** (Payment Registration):
```java
private void registerInPayment(BankStatement bankStatement) {
    policyAccountRepository
        .findByPolicyAccountNumber(bankStatement.getAccountNumber())
        .ifPresent(account -> {
            account.inPayment(amount, date);
        });
    // If account not found, payment is silently skipped
}
```

**Rationale**:
- Bank statement may contain payments for accounts not in system
- Partial processing is better than complete failure
- Unmatched payments can be investigated separately

**3. Explicit Exceptions** (API Endpoints):
```java
@Override
public PolicyAccountBalanceDto accountBalance(String accountNumber) {
    return policyAccountRepository
        .findByPolicyAccountNumber(accountNumber)
        .orElseThrow(() -> new PolicyAccountNotFound(accountNumber));
}
```

**Rationale**:
- User-facing API requires clear error messages
- 404 status helps client handle missing resources
- Explicit exception for debugging

### 2.2 Transaction Management

**Spring `@Transactional` Usage**:

```java
@Service
public class InPaymentRegistrationService {
    
    @Transactional
    public void registerInPayments(String directory, LocalDate date) {
        // All operations in single transaction
        // Rollback on any exception
    }
}
```

**Transaction Boundaries**:
- **Scope**: Entire file processing
- **Rollback**: Any exception rolls back all payments from that file
- **Isolation**: Prevents partial reconciliation
- **Consistency**: All-or-nothing guarantee

## 3. Dashboard Service Integration

### 3.1 Event-Driven Architecture

**File**: [`DashboardRegistry.java`](dashboard-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/dashboard/infrastructure/adapters/bus/DashboardRegistry.java:9)

```java
@Singleton
public class DashboardRegistry extends Registry {
    public DashboardRegistry(ApplicationContext applicationContext) {
        super(applicationContext);
    }
}
```

**Integration Pattern**:
- Dashboard service listens to events via Kafka
- Payment events trigger dashboard updates
- Asynchronous processing
- Eventually consistent

### 3.2 Payment Data Flow

```
┌─────────────────┐
│  Bank Statement │
│   CSV File      │
└────────┬────────┘
         │
         ▼
┌─────────────────────────┐
│ BankStatementImportJob  │
│  (Every 8 hours)        │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────┐
│ InPaymentRegistration   │
│      Service            │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────┐
│   PolicyAccount         │
│   (Domain Model)        │
└────────┬────────────────┘
         │
         ├──────────────────┐
         │                  │
         ▼                  ▼
┌─────────────────┐  ┌──────────────┐
│  MongoDB        │  │  Kafka Event │
│  (Persistence)  │  │  (Optional)  │
└─────────────────┘  └──────┬───────┘
                            │
                            ▼
                     ┌──────────────┐
                     │  Dashboard   │
                     │   Service    │
                     └──────────────┘
```

## 4. Reconciliation Scenarios

### 4.1 Happy Path

**Scenario**: Customer pays premium on time

```
1. Policy Created
   → ExpectedPayment(-1000.00, due: 2024-01-01)
   → Balance: -1000.00

2. Customer Pays
   → Bank processes payment

3. Bank Statement Import (8 hours later)
   → InPayment(+1000.00, received: 2024-01-01)
   → Balance: 0.00

4. Reconciliation Complete
   → Account balanced
   → No exceptions
```

### 4.2 Late Payment

**Scenario**: Customer pays after due date

```
1. Policy Created
   → ExpectedPayment(-1000.00, due: 2024-01-01)
   → Balance: -1000.00

2. Due Date Passes
   → Balance still: -1000.00 (overdue)

3. Customer Pays Late (2024-01-15)
   → Bank processes payment

4. Bank Statement Import
   → InPayment(+1000.00, received: 2024-01-15)
   → Balance: 0.00

5. Reconciliation Complete
   → Account balanced (late)
   → Late fee logic would be separate
```

### 4.3 Partial Payment

**Scenario**: Customer pays less than expected

```
1. Policy Created
   → ExpectedPayment(-1000.00, due: 2024-01-01)
   → Balance: -1000.00

2. Customer Pays Partial
   → Bank processes 500.00

3. Bank Statement Import
   → InPayment(+500.00, received: 2024-01-01)
   → Balance: -500.00

4. Reconciliation Shows Shortfall
   → Account still has negative balance
   → Follow-up required
```

### 4.4 Overpayment

**Scenario**: Customer pays more than expected

```
1. Policy Created
   → ExpectedPayment(-1000.00, due: 2024-01-01)
   → Balance: -1000.00

2. Customer Overpays
   → Bank processes 1500.00

3. Bank Statement Import
   → InPayment(+1500.00, received: 2024-01-01)
   → Balance: +500.00

4. Reconciliation Shows Credit
   → Account has positive balance
   → Credit applied to next premium
```

### 4.5 Unmatched Payment

**Scenario**: Payment for unknown account

```
1. Bank Statement Contains
   → AccountNumber: UNKNOWN-123
   → Amount: 1000.00

2. Bank Statement Import
   → findByPolicyAccountNumber("UNKNOWN-123")
   → Returns empty Optional

3. Payment Silently Skipped
   → ifPresent() not executed
   → No exception thrown
   → No database entry created

4. Manual Investigation Required
   → Review unprocessed payments
   → Identify correct account
   → Manual correction
```

### 4.6 File Processing Error

**Scenario**: Corrupted CSV file

```
1. Bank Statement File Corrupted
   → Invalid CSV format
   → Missing columns

2. Bank Statement Import
   → CSVFormat.parse() throws IOException

3. Exception Handling
   → Caught in BankStatementFile.read()
   → Logged: "Error while processing file"
   → Throws BankStatementsFileReadingError

4. Transaction Rollback
   → @Transactional rolls back
   → No partial data saved
   → File NOT marked as processed

5. Retry on Next Run
   → File still available
   → Will retry in 8 hours
   → Manual intervention may be needed
```

## 5. Key Design Patterns

### 5.1 Event Sourcing (Simplified)

- All account changes stored as immutable events
- Balance calculated by replaying events
- Audit trail automatically maintained
- Time-travel queries possible

### 5.2 Domain-Driven Design

- Rich domain model ([`PolicyAccount`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/PolicyAccount.java))
- Business logic in domain entities
- Repository pattern for persistence
- Clear bounded context

### 5.3 Strategy Pattern

- [`AccountingEntry.apply()`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/AccountingEntry.java:40) is abstract
- Different strategies for different entry types
- Extensible for new payment types

### 5.4 Template Method Pattern

- [`BankStatementFile`](payment-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/payment/domain/BankStatementFile.java) defines process
- Subclasses can override specific steps
- Consistent file handling

## 6. Strengths & Weaknesses

### Strengths ✅

1. **Automated Reconciliation**
   - Scheduled job runs automatically
   - No manual intervention needed
   - Consistent processing

2. **Audit Trail**
   - All entries immutable
   - Complete history maintained
   - Easy to trace discrepancies

3. **Flexible Balance Calculation**
   - Point-in-time queries
   - Historical analysis possible
   - Supports complex scenarios

4. **Transaction Safety**
   - All-or-nothing processing
   - No partial reconciliation
   - Data consistency guaranteed

5. **Graceful Degradation**
   - Missing files don't break system
   - Unmatched payments skipped
   - System remains operational

### Weaknesses ⚠️

1. **Silent Failures**
   - Unmatched payments silently skipped
   - No notification of issues
   - Manual monitoring required

2. **No Retry Logic**
   - Failed files wait 8 hours
   - No exponential backoff
   - No dead letter queue

3. **Limited Error Reporting**
   - No dashboard for failed reconciliations
   - No alerting mechanism
   - Logs are only indicator

4. **File-Based Integration**
   - Depends on file system
   - No real-time processing
   - 8-hour delay possible

5. **No Idempotency Checks**
   - Same file could be processed twice if rename fails
   - No duplicate detection
   - Potential for double-counting

## 7. Recommendations

### 7.1 Immediate Improvements

1. **Add Unmatched Payment Tracking**
   ```java
   private void registerInPayment(BankStatement bankStatement) {
       Optional<PolicyAccount> account = policyAccountRepository
           .findByPolicyAccountNumber(bankStatement.getAccountNumber());
       
       if (account.isPresent()) {
           account.get().inPayment(amount, date);
       } else {
           // NEW: Track unmatched payments
           unmatchedPaymentRepository.save(
               new UnmatchedPayment(bankStatement)
           );
           log.warn("Unmatched payment: {}", bankStatement);
       }
   }
   ```

2. **Add Reconciliation Dashboard**
   - Show unmatched payments
   - Display processing errors
   - Alert on anomalies

3. **Implement Retry Logic**
   ```java
   @Retryable(
       value = {BankStatementsFileReadingError.class},
       maxAttempts = 3,
       backoff = @Backoff(delay = 1000)
   )
   public void registerInPayments(String directory, LocalDate date) {
       // ... existing code
   }
   ```

### 7.2 Long-Term Enhancements

1. **Real-Time Integration**
   - Replace file-based with API integration
   - Webhook notifications from bank
   - Immediate reconciliation

2. **Event Sourcing Framework**
   - Use Axon Framework or EventStore
   - Proper event versioning
   - Snapshot support

3. **Monitoring & Alerting**
   - Prometheus metrics
   - Grafana dashboards
   - PagerDuty integration

4. **Idempotency**
   - Add unique transaction IDs
   - Detect and skip duplicates
   - Prevent double-processing

## 8. Summary

The Payment Service implements a **robust but basic reconciliation system** with the following characteristics:

**Reconciliation Approach**:
- ✅ Automated via scheduled job (every 8 hours)
- ✅ File-based bank statement import
- ✅ Account matching by policy account number
- ✅ Event sourcing for audit trail
- ✅ Transaction safety with rollback

**Exception Handling**:
- ✅ Custom exceptions for API errors
- ✅ Graceful degradation for missing files
- ⚠️ Silent failures for unmatched payments
- ⚠️ Limited error reporting
- ⚠️ No retry mechanism

**Dashboard Integration**:
- ✅ Event-driven architecture via Kafka
- ✅ Asynchronous updates
- ⚠️ No direct reconciliation reporting
- ⚠️ Limited visibility into payment issues

The system is **production-ready for basic scenarios** but would benefit from enhanced monitoring, error reporting, and real-time integration for enterprise-scale operations.