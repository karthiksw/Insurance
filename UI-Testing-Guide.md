# Insurance Sales System - UI End-to-End Testing Guide

## Overview
This guide provides step-by-step instructions for performing complete end-to-end policy flow testing through the web-vue frontend UI.

## Prerequisites

### Running Services
Ensure all required services are running in Podman Desktop:

**Frontend & Gateway:**
- ✅ web-vue (port 8081) - Vue.js frontend application
- ✅ agent-portal-gateway (port 8070) - API gateway routing to backend services

**Backend Services:**
- ✅ auth-service (port 8083) - Authentication & JWT token generation
- ✅ product-service (port 8080) - Product catalog management
- ✅ pricing-service (port 8082) - Insurance pricing calculations
- ✅ policy-service (port 8084) - Policy management & creation
- ✅ policy-search-service (port 8088) - Policy search via Elasticsearch

**Infrastructure:**
- ✅ Kafka (port 9092) - Event streaming
- ✅ Elasticsearch (port 9200) - Search indexing
- ✅ MongoDB (port 27017) - Data persistence

### Access Points
- **Frontend UI:** http://localhost:8081
- **API Gateway:** http://localhost:8070
- **Auth Service:** http://localhost:8083

## Test Credentials

### Available Test Users
Based on the in-memory user database:

| Username | Password | Role | Agent Code |
|----------|----------|------|------------|
| jimmy.solid | jimmy | AGENT | jimmy.solid |
| danny.solid | danny | AGENT | danny.solid |
| admin | admin | ADMIN | admin |

**Recommended Test User:** `jimmy.solid` / `jimmy`

## Complete End-to-End Testing Flow

### Step 1: Access the Application
1. Open your web browser (Chrome, Firefox, or Edge)
2. Navigate to: **http://localhost:8081**
3. You should see the Insurance Sales System login page

### Step 2: Login
1. Enter credentials:
   - **Username:** `jimmy.solid`
   - **Password:** `jimmy`
2. Click **Login** button
3. **Expected Result:** 
   - Successful authentication
   - JWT token stored in browser
   - Redirect to dashboard/home page

**Backend Flow:**
```
Browser → Gateway (8070) → Auth Service (8083)
Auth Service generates JWT token with:
- Subject: jimmy.solid
- Role: AGENT
- Expiration: 24 hours
```

### Step 3: Browse Products
1. Navigate to **Products** or **Product Catalog** section
2. **Expected Result:**
   - List of available insurance products displayed
   - Products loaded from product-service via gateway

**Backend Flow:**
```
Browser → Gateway (8070) → Product Service (8080) → MongoDB
```

**Available Products:**
- Travel Insurance (TRI)
- House Insurance (HSI)
- Farm Insurance (FAI)
- Car Insurance (CAR)

### Step 4: Create an Offer
1. Select a product (e.g., "Travel Insurance")
2. Fill in the offer details:
   - **Product Code:** TRI
   - **Policy From:** Select start date
   - **Policy To:** Select end date
   - **Policy Holder:** Enter customer details
     - First Name: John
     - Last Name: Doe
     - Tax ID: 123456789
   - **Coverage Options:** Select desired coverage
3. Click **Calculate Price** or **Create Offer**
4. **Expected Result:**
   - Offer created successfully
   - Price calculated and displayed (e.g., $130)
   - Offer ID generated

**Backend Flow:**
```
Browser → Gateway (8070) → Policy Service (8084) → Pricing Service (8082)
Pricing Service calculates premium based on:
- Product type
- Coverage period
- Selected options
- Risk factors
```

### Step 5: Convert Offer to Policy
1. Review the offer details and calculated price
2. Click **Buy Policy** or **Create Policy** button
3. **Expected Result:**
   - Policy created successfully
   - Policy number generated (UUID format)
   - Policy status: ACTIVE
   - Confirmation message displayed

**Backend Flow:**
```
Browser → Gateway (8070) → Policy Service (8084)
Policy Service:
1. Creates policy from offer
2. Stores in MongoDB
3. Publishes PolicyRegisteredEvent to Kafka
```

### Step 6: Verify Kafka Event Processing
**Note:** This step requires checking container logs (not visible in UI)

1. Open terminal/PowerShell
2. Check policy-service logs:
   ```powershell
   podman logs springboot-policy-service --tail 20
   ```
3. **Expected Log Entry:**
   ```
   Publishing PolicyRegisteredEvent for policy: {policy-number}
   PolicyRegisteredEvent published successfully
   ```

4. Check policy-search-service logs:
   ```powershell
   podman logs springboot-policy-search-service --tail 20
   ```
5. **Expected Log Entry:**
   ```
   Received PolicyRegisteredEvent for policy: {policy-number}
   Policy saved to Elasticsearch: {policy-number}
   ```

**Backend Flow:**
```
Policy Service → Kafka (topic: policy-registered) → Policy Search Service → Elasticsearch
```

### Step 7: Search for Created Policy
1. Navigate to **Policy Search** or **My Policies** section
2. Enter search criteria:
   - **Policy Number:** Enter the policy number from Step 5
   - OR **Policy Holder Name:** John Doe
   - OR leave empty to see all policies
3. Click **Search** button
4. **Expected Result:**
   - Policy appears in search results
   - Policy details displayed:
     - Policy Number
     - Policy Holder: John Doe
     - Product: Travel Insurance
     - Status: ACTIVE
     - Premium: $130
     - Coverage Period

**Backend Flow:**
```
Browser → Gateway (8070) → Policy Search Service (8088) → Elasticsearch
```

### Step 8: View Policy Details
1. Click on the policy from search results
2. **Expected Result:**
   - Detailed policy view displayed
   - All policy information visible:
     - Policy holder details
     - Coverage information
     - Premium breakdown
     - Policy documents (if available)
     - Policy history

**Backend Flow:**
```
Browser → Gateway (8070) → Policy Service (8084) → MongoDB
```

## Verification Checkpoints

### ✅ Authentication Verification
- [ ] Login successful with valid credentials
- [ ] JWT token stored in browser (check browser DevTools → Application → Local Storage)
- [ ] Unauthorized access blocked for protected routes

### ✅ Product Catalog Verification
- [ ] Products loaded and displayed
- [ ] Product details accessible
- [ ] Product images/icons displayed (if applicable)

### ✅ Offer Creation Verification
- [ ] Offer form validation works
- [ ] Price calculation successful
- [ ] Offer ID generated
- [ ] Offer details saved

### ✅ Policy Creation Verification
- [ ] Policy created from offer
- [ ] Policy number generated (UUID format)
- [ ] Policy status set to ACTIVE
- [ ] Confirmation message displayed

### ✅ Event Processing Verification
- [ ] PolicyRegisteredEvent published to Kafka
- [ ] Event consumed by policy-search-service
- [ ] Policy indexed in Elasticsearch

### ✅ Search Functionality Verification
- [ ] Policy searchable by policy number
- [ ] Policy searchable by policy holder name
- [ ] Search results display correctly
- [ ] Policy details accessible from search results

## Troubleshooting

### Issue: Cannot Access UI (http://localhost:8081)
**Solution:**
```powershell
# Check if web-vue container is running
podman ps --filter name=web-vue

# If not running, start it
cd scripts
podman-compose -f springboot-app.yml up -d web-vue
```

### Issue: Login Fails
**Possible Causes:**
1. Auth service not running
2. Incorrect credentials
3. Gateway not routing correctly

**Solution:**
```powershell
# Check auth service
podman logs springboot-auth-service --tail 20

# Check gateway
podman logs springboot-agent-portal-gateway --tail 20

# Verify credentials in auth service
# Default users: jimmy.solid/jimmy, danny.solid/danny, admin/admin
```

### Issue: Products Not Loading
**Solution:**
```powershell
# Check product service
podman logs springboot-product-service --tail 20

# Check MongoDB connection
podman ps --filter name=mongo
```

### Issue: Price Calculation Fails
**Solution:**
```powershell
# Check pricing service
podman logs springboot-pricing-service --tail 20

# Verify pricing service is accessible from policy service
```

### Issue: Policy Not Searchable
**Possible Causes:**
1. Kafka event not published
2. Policy-search-service not consuming events
3. Elasticsearch not indexing

**Solution:**
```powershell
# Check Kafka
podman logs kafka --tail 30

# Check policy-search-service
podman logs springboot-policy-search-service --tail 30

# Check Elasticsearch
curl http://localhost:9200/_cat/indices
```

## API Testing (Alternative to UI)

If UI testing encounters issues, you can verify the backend flow using the PowerShell test script:

```powershell
# Run the automated test script
.\test-policy-flow.ps1
```

This script performs the same flow programmatically:
1. Authenticates and obtains JWT token
2. Creates an offer
3. Creates a policy from the offer
4. Waits for Kafka event processing
5. Searches for the policy in Elasticsearch

## Network Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Docker Bridge Network                    │
│                   (microservices-network)                    │
│                                                               │
│  ┌──────────┐    ┌─────────────────┐    ┌──────────────┐   │
│  │ web-vue  │───▶│ agent-portal-   │───▶│ auth-service │   │
│  │  :8081   │    │   gateway       │    │    :8083     │   │
│  └──────────┘    │     :8070       │    └──────────────┘   │
│                  └─────────────────┘                         │
│                          │                                   │
│         ┌────────────────┼────────────────┐                 │
│         │                │                │                 │
│         ▼                ▼                ▼                 │
│  ┌──────────┐    ┌──────────┐    ┌──────────────┐         │
│  │ product- │    │ pricing- │    │   policy-    │         │
│  │ service  │    │ service  │    │   service    │         │
│  │  :8080   │    │  :8082   │    │    :8084     │         │
│  └──────────┘    └──────────┘    └──────────────┘         │
│                                           │                 │
│                                           │ publishes       │
│                                           ▼                 │
│                                    ┌──────────┐            │
│                                    │  Kafka   │            │
│                                    │  :9092   │            │
│                                    └──────────┘            │
│                                           │                 │
│                                           │ consumes        │
│                                           ▼                 │
│                                  ┌─────────────────┐       │
│                                  │ policy-search-  │       │
│                                  │    service      │       │
│                                  │     :8088       │       │
│                                  └─────────────────┘       │
│                                           │                 │
│                                           ▼                 │
│                                  ┌─────────────────┐       │
│                                  │ Elasticsearch   │       │
│                                  │     :9200       │       │
│                                  └─────────────────┘       │
│                                                             │
│  ┌──────────┐                                              │
│  │ MongoDB  │◀─────────────────────────────────────────────┤
│  │  :27017  │  (used by product, policy services)          │
│  └──────────┘                                              │
└─────────────────────────────────────────────────────────────┘
```

## Success Criteria

A successful end-to-end test should demonstrate:

1. ✅ **Authentication:** User can log in and receive JWT token
2. ✅ **Product Browsing:** Products load from product-service
3. ✅ **Offer Creation:** Pricing service calculates premium correctly
4. ✅ **Policy Creation:** Policy service creates policy and stores in MongoDB
5. ✅ **Event Publishing:** Kafka receives PolicyRegisteredEvent
6. ✅ **Event Consumption:** Policy-search-service processes the event
7. ✅ **Indexing:** Elasticsearch indexes the policy
8. ✅ **Search:** Policy is searchable via UI

## Additional Notes

### JWT Token Structure
The JWT token contains:
- **Subject (sub):** Agent username (e.g., jimmy.solid)
- **Authorities:** User roles (e.g., ROLE_AGENT)
- **Expiration (exp):** 24 hours from issue time
- **Issuer (iss):** auth-service

### Event-Driven Architecture
The system uses Kafka for asynchronous event processing:
- **Topic:** policy-registered
- **Event:** PolicyRegisteredEvent
- **Consumer Group:** policy-registered-listener

### Search Capabilities
Elasticsearch provides full-text search on:
- Policy number
- Policy holder name
- Product type
- Policy status

## Conclusion

This UI testing guide provides a comprehensive approach to validating the entire insurance sales system through the web interface. By following these steps, you can verify that all microservices are properly integrated and the event-driven architecture is functioning correctly.

For automated testing, refer to the `test-policy-flow.ps1` script which performs the same operations programmatically.