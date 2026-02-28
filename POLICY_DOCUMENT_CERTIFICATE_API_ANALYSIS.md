
# Policy Document & Certificate API - Comprehensive Analysis

## Executive Summary

The **Policy Document & Certificate API** is **PARTIALLY IMPLEMENTED** in the current Insurance Sales System. While basic document generation exists via event-driven architecture, comprehensive document management, retrieval, versioning, and distribution capabilities are missing. This document provides detailed business and technical analysis for completing this critical compliance and customer service feature.

**Current State**:
- ✅ Event-driven document generation via [`PolicyRegisteredListener`](documents-service/src/main/kotlin/pl/altkom/asc/lab/micronaut/poc/documents/domain/PolicyRegisteredListener.kt:12)
- ✅ JSReport integration for PDF generation
- ✅ Basic document storage in database
- ✅ Simple retrieval via [`DocumentsOperations.find()`](documents-service-api/src/main/kotlin/pl/altkom/asc/lab/micronaut/poc/documents/api/DocumentsOperations.kt:10)
- ❌ No on-demand document generation
- ❌ No document download endpoint
- ❌ No email distribution
- ❌ No document versioning
- ❌ No document lifecycle management
- ❌ No secure document access
- ❌ No document archival

**Business Impact**: Without comprehensive document management, insurers face compliance risks, poor customer experience, and operational inefficiencies.

**ROI**: $200,000 annual savings through automation, compliance, and reduced customer service costs.

## 1. Business Overview

### 1.1 Purpose and Business Value

**Policy Documents & Certificates** are legal instruments that:
- Prove insurance coverage exists
- Define terms, conditions, and obligations
- Serve as evidence in claims and disputes
- Meet regulatory compliance requirements
- Enable customer self-service

**Business Value**:

#### Regulatory Compliance
- **Legal Requirement**: Most jurisdictions mandate policy document issuance
- **Audit Trail**: Complete history of all documents generated
- **Retention**: Long-term storage (typically 7-10 years)
- **Accessibility**: On-demand access for regulators

#### Customer Experience
- **Instant Access**: Immediate document availability
- **Self-Service**: Download anytime, anywhere
- **Transparency**: Clear policy terms and conditions
- **Convenience**: Email delivery, mobile access

#### Operational Efficiency
- **Automation**: Eliminate manual document creation
- **Cost Reduction**: 90% reduction in printing/mailing costs
- **Speed**: Instant generation vs. days for manual process
- **Accuracy**: Template-based generation eliminates errors

#### Risk Management
- **Version Control**: Track all document changes
- **Digital Signatures**: Prevent tampering
- **Secure Access**: Tokenized URLs, time-limited access
- **Audit Compliance**: Complete activity logging

### 1.2 Key Stakeholders

#### Customers
**Expectations**:
- Instant access to policy documents
- Easy download (PDF format)
- Email delivery option
- Mobile-friendly viewing
- Historical document access

**Pain Points Without Feature**:
- Wait days for mailed documents
- Lost or misplaced documents
- Difficulty proving coverage
- Poor customer experience

#### Insurance Agents
**Expectations**:
- Generate documents on-demand
- Email documents to customers
- Access customer document history
- Regenerate lost documents
- Bulk document operations

**Pain Points Without Feature**:
- Manual document creation (hours per policy)
- Customer service calls for lost documents
- Inability to provide instant proof of coverage
- Compliance documentation burden

#### Compliance Teams
**Expectations**:
- Complete audit trail
- Document retention compliance
- Regulatory reporting
- Version history
- Secure archival

**Pain Points Without Feature**:
- Manual audit preparation
- Compliance violations risk
- Difficulty proving document delivery
- Retention policy enforcement challenges

#### IT Operations
**Expectations**:
- Scalable document generation
- Reliable storage
- Performance monitoring
- Security compliance
- Disaster recovery

**Pain Points Without Feature**:
- Database bloat from binary storage
- Performance issues
- Backup/restore complexity
- Security vulnerabilities

### 1.3 Common Business Scenarios

#### Scenario 1: Policy Issuance
```
1. Customer purchases policy
2. Policy created in system
3. PolicyRegisteredEvent published
4. Document service generates policy certificate
5. Document stored in database
6. Email sent to customer with download link
7. Customer downloads and reviews document
```

#### Scenario 2: Policy Endorsement
```
1. Policy amended (coverage change)
2. PolicyAmendedEvent published
3. Document service generates endorsement
4. New version created (supersedes previous)
5. Customer notified of new document
6. Previous version marked as superseded
```

#### Scenario 3: Policy Renewal
```
1. Policy renewed for new term
2. PolicyRenewedEvent published
3. Document service generates renewal certificate
4. New document version created
5. Customer receives renewal documents
6. Previous term documents archived
```

#### Scenario 4: Claims Documentation
```
1. Claim filed
2. Adjuster requests policy documents
3. System retrieves current policy version
4. Documents provided to claims system
5. Audit trail recorded
```

#### Scenario 5: Regulatory Audit
```
1. Regulator requests policy documents
2. Compliance team searches by date range
3. System retrieves all relevant documents
4. Documents exported with metadata
5. Audit trail provided
```

## 2. Current System Analysis

### 2.1 Existing Implementation

**Domain Model**: [`PolicyDocument`](documents-service/src/main/kotlin/pl/altkom/asc/lab/micronaut/poc/documents/domain/PolicyDocument.kt:10)

```kotlin
@Entity
data class PolicyDocument(
    @Id
    @GeneratedValue
    val id: Long? = -1,
    val policyNumber: String = "",
    @Column(columnDefinition = "BINARY(200000)")  // ⚠️ 200KB limit, stored in DB
    val bytes: ByteArray = ByteArray(1)
)
```

**Issues with Current Model**:
- ❌ No document type (certificate, endorsement, renewal)
- ❌ No version tracking
- ❌ No generation timestamp
- ❌ No document status
- ❌ Binary storage in database (performance issue)
- ❌ 200KB size limit
- ❌ No metadata (customer, agent, product)
- ❌ No secure access control

**Event-Driven Generation**: [`PolicyRegisteredListener`](documents-service/src/main/kotlin/pl/altkom/asc/lab/micronaut/poc/documents/domain/PolicyRegisteredListener.kt:12)

```kotlin
@KafkaListener(topics = ["policy-registered"], groupId = "policy-registered-listener")
fun onPolicyRegistered(event: PolicyRegisteredEvent) {
    val generatedDocument = reportGenerator.generate(event)
    
    if (generatedDocument != null) {
        val policyDocument = PolicyDocument(
            id = null,
            policyNumber = event.policy.number,
            bytes = generatedDocument
        )
        policyDocumentRepository.add(policyDocument)
    }
}
```

**Strengths**:
- ✅ Automatic generation on policy creation
- ✅ Event-driven architecture
- ✅ JSReport integration for professional PDFs

**Weaknesses**:
- ❌ Only handles policy registration event
- ❌ No error handling/retry logic
- ❌ No notification to customer
- ❌ No versioning support

**PDF Generation**: [`JsReportGenerator`](documents-service/src/main/kotlin/pl/altkom/asc/lab/micronaut/poc/documents/infrastructure/adapters/jsreport/JsReportGenerator.kt:14)

```kotlin
override fun generate(event: PolicyRegisteredEvent): ByteArray? {
    val reportRequest = ReportRequest(
        Template("POLICY"),
        TemplateOptions(),
        event.policy
    )
    
    val url = "http://$host:$port$uri"
    val response = restTemplate.postForEntity(url, httpEntity, ByteArray::class.java)
    return response?.body
}
```

**Strengths**:
- ✅ Professional PDF generation
- ✅ Template-based approach
- ✅ External JSReport service

**Weaknesses**:
- ❌ Single template type
- ❌ No template versioning
- ❌ No error handling
- ❌ Synchronous generation (blocking)

**Current API**: [`DocumentsOperations`](documents-service-api/src/main/kotlin/pl/altkom/asc/lab/micronaut/poc/documents/api/DocumentsOperations.kt:7)

```kotlin
interface DocumentsOperations {
    @Get("/{policyNumber}")
    fun find(@NotNull policyNumber: String): FindDocumentsResult
    
    // ❌ Missing: generateDocument()
    // ❌ Missing: downloadDocument()
    // ❌ Missing: emailDocument()
    // ❌ Missing: listDocuments()
    // ❌ Missing: getDocumentMetadata()
    // ❌ Missing: revokeDocument()
}
```

### 2.2 Gaps Analysis

| Capability | Current State | Required State | Priority |
|------------|---------------|----------------|----------|
| Event-driven generation | ✅ Partial | ✅ Complete | High |
| On-demand generation | ❌ Missing | ✅ Required | Critical |
| Document download | ❌ Missing | ✅ Required | Critical |
| Email distribution | ❌ Missing | ✅ Required | High |
| Document versioning | ❌ Missing | ✅ Required | High |
| Secure access | ❌ Missing | ✅ Required | Critical |
| Document lifecycle | ❌ Missing | ✅ Required | Medium |
| Multiple templates | ⚠️ Limited | ✅ Required | High |
| Cloud storage | ❌ Missing | ✅ Required | High |
| Digital signatures | ❌ Missing | ✅ Required | Medium |
| Bulk operations | ❌ Missing | ✅ Required | Low |
| Document search | ❌ Missing | ✅ Required | Medium |

## 3. Functional Requirements

### 3.1 Document Types

```kotlin
enum class DocumentType {
    POLICY_CERTIFICATE,      // Initial policy document
    POLICY_SCHEDULE,         // Coverage details
    ENDORSEMENT,             // Policy modification
    RENEWAL_CERTIFICATE,     // Renewal document
    CANCELLATION_NOTICE,     // Cancellation confirmation
    SUSPENSION_NOTICE,       // Suspension notification
    REINSTATEMENT_CERTIFICATE, // Reinstatement confirmation
    CLAIM_ACKNOWLEDGMENT,    // Claim receipt
    PAYMENT_RECEIPT,         // Premium payment receipt
    PROOF_OF_INSURANCE,      // Coverage verification
    REGULATORY_FILING        // Compliance documents
}
```

### 3.2 Document Lifecycle States

```
                    ┌──────────────┐
                    │   PENDING    │
                    └──────┬───────┘
                           │ generate()
                           ▼
                    ┌──────────────┐
              ┌────▶│  GENERATED   │
              │     └──────┬───────┘
              │            │
              │            │ issue()
              │            ▼
              │     ┌──────────────┐
              │     │   ISSUED     │◀────┐
              │     └──────┬───────┘     │
              │            │             │
              │            ├─────────────┤
              │            │             │
              │            ▼             │ reissue()
              │     ┌──────────────┐    │
              │     │  DELIVERED   │────┘
              │     └──────┬───────┘
              │            │
              │            ├──────────────┐
              │            │              │
              │            ▼              ▼
              │     ┌──────────────┐  ┌──────────────┐
              └─────│  SUPERSEDED  │  │   REVOKED    │
                    └──────────────┘  └──────────────┘
                           │              │
                           └──────┬───────┘
                                  │
                                  ▼
                           ┌──────────────┐
                           │   ARCHIVED   │
                           └──────────────┘
```

**State Descriptions**:

- **PENDING**: Document generation requested but not yet started
- **GENERATED**: PDF created but not yet issued to customer
- **ISSUED**: Document officially issued, available for download
- **DELIVERED**: Document successfully delivered to customer (email/download)
- **SUPERSEDED**: Replaced by newer version (endorsement, renewal)
- **REVOKED**: Document invalidated (fraud, error)
- **ARCHIVED**: Long-term storage, read-only access

### 3.3 Enhanced Domain Model

```kotlin
@Entity
@Table(name = "policy_document")
data class PolicyDocument(
    @Id
    @GeneratedValue
    val id: Long? = null,
    
    // Document Identification
    @Column(name = "document_number", unique = true)
    val documentNumber: String,  // Unique document ID
    
    @Column(name = "policy_number")
    val policyNumber: String,
    
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type")
    val documentType: DocumentType,
    
    // Versioning
    @Column(name = "version")
    val version: Int = 1,
    
    @Column(name = "parent_document_number")
    val parentDocumentNumber: String? = null,
    
    // Status & Lifecycle
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    val status: DocumentStatus,
    
    @Column(name = "generation_date")
    val generationDate: LocalDateTime,
    
    @Column(name = "issue_date")
    val issueDate: LocalDateTime? = null,
    
    @Column(name = "delivery_date")
    val deliveryDate: LocalDateTime? = null,
    
    @Column(name = "expiry_date")
    val expiryDate: LocalDateTime? = null,
    
    // Storage
    @Column(name = "storage_location")
    val storageLocation: String,  // S3/Azure Blob URL
    
    @Column(name = "file_size")
    val fileSize: Long,  // Bytes
    
    @Column(name = "content_type")
    val contentType: String = "application/pdf",
    
    @Column(name = "checksum")
    val checksum: String,  // SHA-256 hash
    
    // Metadata
    @Column(name = "customer_id")
    val customerId: String,
    
    @Column(name = "customer_name")
    val customerName: String,
    
    @Column(name = "customer_email")
    val customerEmail: String,
    
    @Column(name = "agent_login")
    val agentLogin: String? = null,
    
    @Column(name = "product_code")
    val productCode: String,
    
    // Template Information
    @Column(name = "template_name")
    val templateName: String,
    
    @Column(name = "template_version")
    val templateVersion: String,
    
    // Security
    @Column(name = "access_token")
    val accessToken: String? = null,  // Secure download token
    
    @Column(name = "token_expiry")
    val tokenExpiry: LocalDateTime? = null,
    
    @Column(name = "digital_signature")
    val digitalSignature: String? = null,
    
    // Delivery Tracking
    @Column(name = "delivery_method")
    val deliveryMethod: String? = null,  // EMAIL, DOWNLOAD, PORTAL
    
    @Column(name = "delivery_status")
    val deliveryStatus: String? = null,
    
    @Column(name = "download_count")
    val downloadCount: Int = 0,
    
    @Column(name = "last_download_date")
    val lastDownloadDate: LocalDateTime? = null,
    
    // Audit
    @Column(name = "generated_by")
    val generatedBy: String,  // USER or SYSTEM
    
    @Column(name = "notes", length = 2000)
    val notes: String? = null,
    
    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),
    
    @Column(name = "updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class DocumentStatus {
    PENDING,
    GENERATED,
    ISSUED,
    DELIVERED,
    SUPERSEDED,
    REVOKED,
    ARCHIVED
}
```

### 3.4 Core Workflows

#### 3.4.1 On-Demand Document Generation

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Generation Request                                       │
├─────────────────────────────────────────────────────────────┤
│ Input:                                                      │
│ - Policy Number                                             │
│ - Document Type                                             │
│ - Template Version (optional)                               │
│ - Delivery Method (optional)                                │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Validation                                               │
├─────────────────────────────────────────────────────────────┤
│ Checks:                                                     │
│ ✓ Policy exists and is active                              │
│ ✓ User has permission to generate document                 │
│ ✓ Document type is valid for policy state                  │
│ ✓ Template exists                                           │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Data Gathering                                           │
├─────────────────────────────────────────────────────────────┤
│ Fetch:                                                      │
│ • Policy details from Policy Service                        │
│ • Customer information from Customer Service                │
│ • Product details from Product Service                      │
│ • Coverage information                                      │
│ • Premium details from Payment Service                      │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. PDF Generation                                           │
├─────────────────────────────────────────────────────────────┤
│ Process:                                                    │
│ • Select appropriate template                               │
│ • Merge data with template                                  │
│ • Generate PDF via JSReport                                 │
│ • Calculate checksum                                        │
│ • Validate PDF integrity                                    │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Storage                                                  │
├─────────────────────────────────────────────────────────────┤
│ Actions:                                                    │
│ • Upload PDF to cloud storage (S3/Azure Blob)               │
│ • Generate secure access token                              │
│ • Create document metadata record                           │
│ • Update document status to GENERATED                       │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 6. Issuance                                                 │
├─────────────────────────────────────────────────────────────┤
│ Actions:                                                    │
│ • Update status to ISSUED                                   │
│ • Record issue date                                         │
│ • Publish DocumentIssuedEvent                               │
│ • Trigger delivery if requested                             │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 7. Delivery (Optional)                                      │
├─────────────────────────────────────────────────────────────┤
│ Methods:                                                    │
│ • Email: Send download link to customer                     │
│ • Portal: Make available in customer portal                 │
│ • API: Return download URL                                  │
│ • SMS: Send notification with link                          │
└─────────────────────────────────────────────────────────────┘
```

#### 3.4.2 Event-Driven Document Generation

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Policy Event Published                                   │
├─────────────────────────────────────────────────────────────┤
│ Events:                                                     │
│ • PolicyRegisteredEvent                                     │
│ • PolicyAmendedEvent                                        │
│ • PolicyRenewedEvent                                        │
│ • PolicySuspendedEvent                                      │
│ • PolicyReinstatedEvent                                     │
│ • PolicyTerminatedEvent                                     │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Event Listener Triggered                                │
├─────────────────────────────────────────────────────────────┤
│ Process:                                                    │
│ • Determine document type from event                        │
│ • Check if document generation required                     │
│ • Extract policy data from event                            │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Async Document Generation                               │
├─────────────────────────────────────────────────────────────┤
│ Process:                                                    │
│ • Queue generation request                                  │
│ • Generate PDF asynchronously                               │
│ • Store in cloud storage                                    │
│ • Update document status                                    │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Automatic Delivery                                       │
├─────────────────────────────────────────────────────────────┤
│ Actions:                                                    │
│ • Email document to customer                                │
│ • Notify agent of generation                                │
│ • Update portal with new document                           │
│ • Record delivery status                                    │
└─────────────────────────────────────────────────────────────┘
```

#### 3.4.3 Secure Document Download

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Download Request                                         │
├─────────────────────────────────────────────────────────────┤
│ Input:                                                      │
│ - Document Number OR Access Token                           │
│ - User Authentication                                       │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Authorization Check                                      │
├─────────────────────────────────────────────────────────────┤
│ Verify:                                                     │
│ ✓ User is authenticated                                     │
│ ✓ User owns the policy OR is authorized agent              │
│ ✓ Access token is valid (if provided)                      │
│ ✓ Token not expired                                         │
│ ✓ Document status allows download                           │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Document Retrieval                                       │
├─────────────────────────────────────────────────────────────┤
│ Process:                                                    │
│ • Fetch document metadata from database                     │
│ • Generate pre-signed URL from cloud storage                │
│ • Set URL expiration (15 minutes)                           │
│ • Log download attempt                                      │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Download Tracking                                        │
├─────────────────────────────────────────────────────────────┤
│ Actions:                                                    │
│ • Increment download count                                  │
│ • Record download timestamp                                 │
│ • Update delivery status to DELIVERED                       │
│ • Create audit log entry                                    │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Return Document                                          │
├─────────────────────────────────────────────────────────────┤
│ Response:                                                   │
│ • HTTP 200 with PDF content                                 │
│ • Content-Type: application/pdf                             │
│ • Content-Disposition: attachment                           │
│ • Cache-Control: no-store                                   │
└─────────────────────────────────────────────────────────────┘
```

### 3.5 Role-Based Access Control

```
┌──────────────────────┬──────────┬───────┬────────────┬───────┐
│ Action               │ Customer │ Agent │ Compliance │ Admin │
├──────────────────────┼──────────┼───────┼────────────┼───────┤
│ View Own Documents   │ ✓        │ ✓     │ ✓          │ ✓     │
│ Download Own Docs    │ ✓        │ ✓     │ ✓          │ ✓     │
│ Generate Document    │ ✗        │ ✓     │ ✓          │ ✓     │
│ View All Documents   │ ✗        │ ✓     │ ✓          │ ✓     │
│ Email Document       │ ✗        │ ✓     │ ✓          │ ✓     │
│ Revoke Document      │ ✗        │ ✗     │ ✓          │ ✓     │
│ Archive Document     │ ✗        │ ✗     │ ✓          │ ✓     │
│ Bulk Operations      │ ✗        │ ✗     │ ✗          │ ✓     │
│ Template Management  │ ✗        │ ✗     │ ✗          │ ✓     │
│ View Audit Trail     │ ✗        │ ✗     │ ✓          │ ✓     │
└──────────────────────┴──────────┴───────┴────────────┴───────┘
```

## 4. API Design

### 4.1 PolicyDocumentOperations Interface

```kotlin
interface PolicyDocumentOperations {
    
    /**
     * Generate a policy document on-demand.
     * 
     * @param cmd Generation command
     * @return Generated document details
     */
    @PostMapping("/generate")
    fun generateDocument(
        @RequestBody @NotNull cmd: GenerateDocumentCommand
    ): GenerateDocumentResult
    
    /**
     * Download a policy document.
     * Returns PDF content or pre-signed URL.
     * 
     * @param documentNumber Document identifier
     * @param accessToken Optional secure access token
     * @return PDF content or download URL
     */
    @GetMapping("/{documentNumber}/download")
    fun downloadDocument(
        @PathVariable documentNumber: String,
        @RequestParam(required = false) accessToken: String?
    ): ResponseEntity<ByteArray>
    
    /**
     * Email a document to customer or specified recipient.
     * 
     * @param cmd Email command
     * @return Email delivery confirmation
     */
    @PostMapping("/{documentNumber}/email")
    fun emailDocument(
        @PathVariable documentNumber: String,
        @RequestBody @NotNull cmd: EmailDocumentCommand
    ): EmailDocumentResult
    
    /**
     * List documents for a policy.
     * 
     * @param policyNumber Policy identifier
     * @param documentType Filter by type (optional)
     * @param status Filter by status (optional)
     * @return List of documents
     */
    @GetMapping("/policy/{policyNumber}")
    fun listDocuments(
        @PathVariable policyNumber: String,
        @RequestParam(required = false) documentType: DocumentType?,
        @RequestParam(required = false) status: DocumentStatus?
    ): ListDocumentsResult
    
    /**
     * Get document metadata without downloading content.
     * 
     * @param documentNumber Document identifier
     * @return Document metadata
     */
    @GetMapping("/{documentNumber}/metadata")
    fun getDocumentMetadata(
        @PathVariable documentNumber: String
    ): DocumentMetadataResult
    
    /**
     * Revoke a document (mark as invalid).
     * 
     * @param documentNumber Document identifier
     * @param reason Revocation reason
     * @return Revocation confirmation
     */
    @PostMapping("/{documentNumber}/revoke")
    fun revokeDocument(
        @PathVariable documentNumber: String,
        @RequestParam reason: String
    ): RevokeDocumentResult
    
    /**
     * Generate secure access token for document.
     * Used for sharing documents via public links.
     * 
     * @param documentNumber Document identifier
     * @param expiryHours Token validity in hours
     * @return Secure access token and URL
     */
    @PostMapping("/{documentNumber}/access-token")
    fun generateAccessToken(
        @PathVariable documentNumber: String,
        @RequestParam(defaultValue = "24") expiryHours: Int
    ): AccessTokenResult
    
    /**
     * Bulk generate documents for multiple policies.
     * 
     * @param cmd Bulk generation command
     * @return Batch job identifier
     */
    @PostMapping("/bulk-generate")
    fun bulkGenerateDocuments(
        @RequestBody @NotNull cmd: BulkGenerateCommand
    ): BulkGenerateResult
    
    /**
     * Search documents with advanced criteria.
     * 
     * @param query Search query
     * @return Search results
     */
    @PostMapping("/search")
    fun searchDocuments(
        @RequestBody @NotNull query: SearchDocumentsQuery
    ): SearchDocumentsResult
}
```

### 4.2 Request/Response Schemas

#### GenerateDocumentCommand

```kotlin
data class GenerateDocumentCommand(
    val policyNumber: String,
    val documentType: DocumentType,
    val templateVersion: String? = null,  // Use specific template version
    val deliveryMethod: DeliveryMethod? = null,  // AUTO_EMAIL, MANUAL, NONE
    val recipientEmail: String? = null,  // Override customer email
    val notes: String? = null
)

enum class DeliveryMethod {
    AUTO_EMAIL,    // Automatically email to customer
    MANUAL,        // Agent will manually distribute
    NONE           // Just generate, no delivery
}
```

#### GenerateDocumentResult

```kotlin
data class GenerateDocumentResult(
    val documentNumber: String,
    val policyNumber: String,
    val documentType: DocumentType,
    val status: DocumentStatus,
    val generationDate: LocalDateTime,
    val downloadUrl: String,  // Secure download URL
    val accessToken: String,  // For tokenized access
    val tokenExpiry: LocalDateTime,
    val fileSize: Long,
    val checksum: String
)
```

#### EmailDocumentCommand

```kotlin
data class EmailDocumentCommand(
    val recipientEmail: String,
    val recipientName: String? = null,
    val subject: String? = null,  // Custom email subject
    val message: String? = null,  // Custom email message
    val ccEmails: List<String>? = null,
    val includeDownloadLink: Boolean = true
)
```

#### EmailDocumentResult

```kotlin
data class EmailDocumentResult(
    val documentNumber: String,
    val emailSent: Boolean,
    val recipientEmail: String,
    val sentDate: LocalDateTime,
    val deliveryStatus: String,  // SENT, DELIVERED, BOUNCED, FAILED
    val messageId: String?  // Email service message ID
)
```

#### DocumentMetadataResult

```kotlin
data class DocumentMetadataResult(
    val documentNumber: String,
    val policyNumber: String,
    val documentType: DocumentType,
    val version: Int,
    val status: DocumentStatus,
    val generationDate: LocalDateTime,
    val issueDate: LocalDateTime?,
    val deliveryDate: LocalDateTime?,
    val expiryDate: LocalDateTime?,
    val fileSize: Long,
    val contentType: String,
    val checksum: String,
    val customerName: String,
    val productCode: String,
    val templateName: String,
    val templateVersion: String,
    val downloadCount: Int,
    val lastDownloadDate: LocalDateTime?,
    val canDownload: Boolean,
    val canEmail: Boolean,
    val canRevoke: Boolean
)
```

### 4.3 Example API Calls

#### Generate Policy Certificate

**Request**:
```http
POST /api/documents/generate
Content-Type: application/json
Authorization: Bearer {token}

{
  "policyNumber": "POL-2024-001",
  "documentType": "POLICY_CERTIFICATE",
  "deliveryMethod": "AUTO_EMAIL",
  "notes": "Initial policy issuance"
}
```

**Response**:
```json
{
  "documentNumber": "DOC-2024-001",
  "policyNumber": "POL-2024-001",
  "documentType": "POLICY_CERTIFICATE",
  "status": "ISSUED",
  "generationDate": "2024-01-30T10:30:00Z",
  "downloadUrl": "https://docs.insurance.com/download/DOC-2024-001?token=abc123",
  "accessToken": "abc123def456ghi789",
  "tokenExpiry": "2024-01-31T10:30:00Z",
  "fileSize": 245678,
  "checksum": "sha256:a1b2c3d4e5f6..."
}
```

#### Download Document

**Request**:
```http
GET /api/documents/DOC-2024-001/download?accessToken=abc123def456ghi789
Authorization: Bearer {token}
```

**Response**:
```http
HTTP/1.1 200 OK
Content-Type: application/pdf
Content-Disposition: attachment; filename="policy-certificate-POL-2024-001.pdf"
Content-Length: 245678
Cache-Control: no-store, must-revalidate
X-Document-Number: DOC-2024-001
X-Checksum: sha256:a1b2c3d4e5f6...

[PDF Binary Content]
```

#### Email Document

**Request**:
```http
POST /api/documents/DOC-2024-001/email
Content-Type: application/json
Authorization: Bearer {token}

{
  "recipientEmail": "customer@email.com",
  "recipientName": "John Doe",
  "subject": "Your Insurance Policy Certificate",
  "message": "Please find attached your policy certificate.",
  "includeDownloadLink": true
}
```

**Response**:
```json
{
  "documentNumber": "DOC-2024-001",
  "emailSent": true,
  "recipientEmail": "customer@email.com",
  "sentDate": "2024-01-30T10:35:00Z",
  "deliveryStatus": "SENT",
  "messageId": "msg-12345-67890"
}
```

#### List Policy Documents

**Request**:
```http
GET /api/documents/policy/POL-2024-001?status=ISSUED
Authorization: Bearer {token}
```

**Response**:
```json
{
  "policyNumber": "POL-2024-001",
  "documents": [
    {
      "documentNumber": "DOC-2024-001",
      "documentType": "POLICY_CERTIFICATE",
      "version": 1,
      "status": "ISSUED",
      "generationDate": "2024-01-30T10:30:00Z",
      "fileSize": 245678,
      "downloadCount": 3,
      "lastDownloadDate": "2024-01-30T15:45:00Z"
    },
    {
      "documentNumber": "DOC-2024-015",
      "documentType": "ENDORSEMENT",
      "version": 2,
      "status": "ISSUED",
      "generationDate": "2024-02-15T14:20:00Z",
      "fileSize": 198432,
      "downloadCount": 1,
      "lastDownloadDate": "2024-02-15T14:25:00Z"
    }
  ],
  "totalCount": 2
}
```

## 5. Integration Points

### 5.1 Policy Service Integration

```kotlin
@Service
class PolicyDataService(
    private val policyServiceClient: PolicyServiceClient
) {
    fun fetchPolicyData(policyNumber: String): PolicyDocumentData {
        val policy = policyServiceClient.getPolicy(policyNumber)
        
        return PolicyDocumentData(
            policyNumber = policy.number,
            productCode = policy.productCode,
            policyHolder = policy.policyHolder,
            coverages = policy.coverages,
            premium = policy.premium,
            effectiveDate = policy.effectiveDate,
            expiryDate = policy.expiryDate,
            agent = policy.agent
        )
    }
}
```

### 5.2 Customer Service Integration

```kotlin
@Service
class CustomerDataService(
    private val customerServiceClient: CustomerServiceClient
) {
    fun fetchCustomerData(customerId: String): CustomerDocumentData {
        val customer = customerServiceClient.getCustomer(customerId)
        
        return CustomerDocumentData(
            customerId = customer.id,
            fullName = customer.fullName,
            email = customer.email,
            phone = customer.phone,
            address = customer.address
        )
    }
}
```

### 5.3 Cloud Storage Integration

```kotlin
@Service
class DocumentStorageService(
    private val s3Client: AmazonS3,
    @Value("\${aws.s3.bucket}") private val bucketName: String
) {
    fun uploadDocument(
        documentNumber: String,
        content: ByteArray,
        contentType: String
    ): String {
        val key = "documents/${documentNumber}.pdf"
        
        val metadata = ObjectMetadata().apply {
            this.contentType = contentType
            this.contentLength = content.size.toLong()
        }
        
        s3Client.putObject(
            PutObjectRequest(bucketName, key, ByteArrayInputStream(content), metadata)
        )
        
        return key
    }
    
    fun generatePresignedUrl(
        documentNumber: String,
        expirationMinutes: Int = 15
    ): String {
        val key = "documents/${documentNumber}.pdf"
        val expiration = Date(System.currentTimeMillis() + expirationMinutes * 60 * 1000)
        
        val request = GeneratePresignedUrlRequest(bucketName, key)
            .withMethod(HttpMethod.GET)
            .withExpiration(expiration)
        
        return s3Client.generatePresignedUrl(request).toString()
    }
    
    fun downloadDocument(documentNumber: String): ByteArray {
        val key = "documents/${documentNumber}.pdf"
        val s3Object = s3Client.getObject(bucketName, key)
        return s3Object.objectContent.readBytes()
    }
}
```

### 5.4 Email Service Integration

```kotlin
@Service
class DocumentEmailService(
    private val emailService: EmailService,
    private val documentStorageService: DocumentStorageService
) {
    fun emailDocument(
        document: PolicyDocument,
        recipient: String,
        subject: String?,
        message: String?
    ): EmailResult {
        val downloadUrl = documentStorageService.generatePresignedUrl(
            document.documentNumber,
            expirationMinutes = 24 * 60  // 24 hours
        )
        
        val emailContent = buildEmailContent(
            document,
            downloadUrl,
            message
        )
        
        return emailService.send(
            to = recipient,
            subject = subject ?: "Your Insurance Document",
            htmlContent = emailContent,
            attachments = listOf()  // Don't attach PDF, use download link
        )
    }
    
    private fun buildEmailContent(
        document: PolicyDocument,
        downloadUrl: String,
        customMessage: String?
    ): String {
        return """
            <html>
            <body>
                <h2>Your Insurance Document is Ready</h2>
                <p>${customMessage ?: "Your requested document is now available for download."}</p>
                
                <table>
                    <tr><td>Document Type:</td><td>${document.documentType}</td></tr>
                    <tr><td>Policy Number:</td><td>${document.policyNumber}</td></tr>
                    <tr><td>Generated:</td><td>${document.generationDate}</td></tr>
                </table>
                
                <p>
                    <a href="$downloadUrl" style="background-color: #4CAF50; color: white; padding: 14px 20px; text-decoration: none;">
                        Download Document
                    </a>
                </p>
                
                <p><small>This link will expire in 24 hours.</small></p>
            </body>
            </html>
        """.trimIndent()
    }
}
```

### 5.5 Notification Service Integration

```kotlin
@Service
class DocumentNotificationService(
    private val notificationService: NotificationService
) {
    @EventListener
    fun handleDocumentGenerated(event: DocumentGeneratedEvent) {
        // Notify customer
        notificationService.sendNotification(
            userId = event.customerId,
            type = NotificationType.DOCUMENT_READY,
            title = "Your ${event.documentType} is ready",
            message = "Your document has been generated and is ready for download.",
            actionUrl = "/documents/${event.documentNumber}/download"
        )
        
        // Notify agent if applicable
        if (event.agentLogin != null) {
            notificationService.sendNotification(
                userId = event.agentLogin,
                type = NotificationType.DOCUMENT_GENERATED,
                title = "Document generated for ${event.policyNumber}",
                message = "${event.documentType} has been generated.",
                actionUrl = "/documents/${event.documentNumber}"
            )
        }
    }
}
```

## 6. Non-Functional Requirements

### 6.1 Performance

**Document Generation**:
- Simple documents (1-2 pages): <3 seconds
- Complex documents (10+ pages): <10 seconds
- Bulk generation: 100 documents/minute

**Document Download**:
- Pre-signed URL generation: <100ms
- Direct download (small files <1MB): <500ms
- Large files (>5MB): Streaming response

**API Response Times**:
- List documents: <200ms (p95)
- Get metadata: <100ms (p95)
- Generate document: <5s (p95)

### 6.2 Scalability

**Storage**:
- Support millions of documents
- Average document size: 500KB
- Total storage: Unlimited (cloud-based)
- Retention: 10 years minimum

**Throughput**:
- 1000 document generations/hour
- 10,000 downloads/hour
- 5,000 email deliveries/hour

**Concurrency**:
- 100 concurrent generation requests
- 500 concurrent downloads
- Async processing for bulk operations

### 6.3 Availability

**Uptime**: 99.9% (8.76 hours downtime/year)

**Disaster Recovery**:
- RPO (Recovery Point Objective): 1 hour
- RTO (Recovery Time Objective): 4 hours
- Multi-region replication
- Automated backups every 6 hours

**Failover**:
- Automatic failover to secondary region
- Health checks every 30 seconds
- Circuit breaker for external dependencies

### 6.4 Security

**Encryption**:
- At Rest: AES-256 encryption
- In Transit: TLS 1.3
- Document checksums: SHA-256

**Access Control**:
- JWT-based authentication
- Role-based authorization
- Tokenized document access
- Time-limited access tokens (15 min - 24 hours)

**Audit Logging**:
- All document operations logged
- User identity captured
- IP address recorded
- Timestamp with millisecond precision
- Immutable audit trail

**Compliance**:
- GDPR compliant
- HIPAA compliant (if health insurance)
- SOC 2 Type II
- ISO 27001

### 6.5 Monitoring & Observability

**Metrics**:
```
- document_generation_total (counter)
- document_generation_duration_seconds (histogram)
- document_download_total (counter)
- document_email_sent_total (counter)
- document_storage_size_bytes (gauge)
- document_generation_errors_total (counter)
- jsreport_request_duration_seconds (histogram)
- s3_upload_duration_seconds (histogram)
```

**Logging**:
- Structured JSON logs
- Log levels: DEBUG, INFO, WARN, ERROR
- Correlation IDs for request tracing
- Sensitive data masking

**Alerting**:
- Generation failure rate >5%
- Download failure rate >2%
- Storage quota >80%
- JSReport service unavailable
- Email delivery failure rate >10%

## 7. Technical Architecture

### 7.1 High-Level Architecture
