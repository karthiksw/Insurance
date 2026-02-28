# Agent Portal Gateway 502 Bad Gateway Fix

## Problem Description

When testing the UI at http://localhost:8081, policy search requests were failing with **502 Bad Gateway** error:

```
GET http://localhost:8081/api/policies?q=John Doe AND 487e9bde-14cc-45e7-9751-cb8568ac574b
Status: 502 Bad Gateway
```

## Root Cause Analysis

The agent-portal-gateway was using Spring Cloud LoadBalancer with `@LoadBalanced` RestTemplate, which relies on Eureka service discovery to resolve service names like:
- `http://policy-service`
- `http://policy-search-service`
- `http://product-service`

Since we disabled Eureka in the Docker profile (to avoid dependency on Eureka server), the load balancer could not resolve these service hostnames, resulting in connection failures and 502 errors.

## Solution Implemented

### 1. Removed @LoadBalanced Annotation
Removed the `@LoadBalanced` annotation from RestTemplate bean configuration in [`ProductGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/ProductGatewayClient.java:32).

**Before:**
```java
@Bean
@LoadBalanced
public RestTemplate restTemplate(RestTemplateBuilder builder) {
    return builder.build();
}
```

**After:**
```java
@Bean
public RestTemplate restTemplate(RestTemplateBuilder builder) {
    return builder.build();
}
```

### 2. Updated Gateway Clients to Use Environment Variables

Modified all gateway client classes to use direct URLs from environment variables instead of service discovery:

#### ProductGatewayClient
**File:** [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/ProductGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/ProductGatewayClient.java)

```java
@Component
public class ProductGatewayClient {
    private final RestTemplate restTemplate;
    private final String productServiceUrl;

    public ProductGatewayClient(RestTemplate restTemplate, 
                               @Value("${PRODUCT_SERVICE_URL:http://localhost:8080}") String productServiceUrl) {
        this.restTemplate = restTemplate;
        this.productServiceUrl = productServiceUrl;
    }

    public ProductDto get(String productCode) {
        return restTemplate.getForObject(productServiceUrl + "/products/" + productCode, ProductDto.class);
    }
}
```

#### PolicyGatewayClient
**File:** [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicyGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicyGatewayClient.java)

```java
@Component
public class PolicyGatewayClient implements PolicyOperations {
    private final RestTemplate restTemplate;
    private final String policyServiceUrl;

    public PolicyGatewayClient(RestTemplate restTemplate,
                              @Value("${POLICY_SERVICE_URL:http://localhost:8084}") String policyServiceUrl) {
        this.restTemplate = restTemplate;
        this.policyServiceUrl = policyServiceUrl;
    }

    public CreateOfferResult createOffer(CreateOfferCommand cmd) {
        return restTemplate.postForObject(policyServiceUrl + "/offers", cmd, CreateOfferResult.class);
    }
    
    // ... other methods using policyServiceUrl
}
```

#### PolicySearchGatewayClient
**File:** [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicySearchGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicySearchGatewayClient.java)

```java
@Component
public class PolicySearchGatewayClient {
    private final RestTemplate restTemplate;
    private final String policySearchServiceUrl;

    public PolicySearchGatewayClient(RestTemplate restTemplate,
                                    @Value("${POLICY_SEARCH_SERVICE_URL:http://localhost:8088}") String policySearchServiceUrl) {
        this.restTemplate = restTemplate;
        this.policySearchServiceUrl = policySearchServiceUrl;
    }

    public Object policies(String query) {
        return restTemplate.getForObject(policySearchServiceUrl + "/policies?q=" + query, Object.class);
    }
}
```

### 3. Environment Variables Configuration

The environment variables are already configured in [`scripts/springboot-app.yml`](scripts/springboot-app.yml:218-228):

```yaml
agent-portal-gateway:
  environment:
    - PRODUCT_SERVICE_URL=http://product-service:8080
    - PRICING_SERVICE_URL=http://pricing-service:8080
    - AUTH_SERVICE_URL=http://auth-service:8083
    - POLICY_SERVICE_URL=http://policy-service:8084
    - PAYMENT_SERVICE_URL=http://payment-service:8085
    - DOCUMENTS_SERVICE_URL=http://documents-service:8086
    - CHAT_SERVICE_URL=http://chat-service:8087
    - POLICY_SEARCH_SERVICE_URL=http://policy-search-service:8088
    - DASHBOARD_SERVICE_URL=http://dashboard-service:8089
```

These URLs use Docker container hostnames which are resolved via the `microservices-network` bridge network.

## Deployment Steps

1. **Rebuild the gateway:**
   ```bash
   cd agent-portal-gateway
   mvn clean package -DskipTests
   podman build -t springboot-agent-portal-gateway . --no-cache
   ```

2. **Redeploy the container:**
   ```bash
   podman rm -f springboot-agent-portal-gateway
   cd scripts
   podman-compose -f springboot-app.yml up -d agent-portal-gateway
   ```

3. **Verify startup:**
   ```bash
   podman logs springboot-agent-portal-gateway --tail 20
   ```

## Verification

### Check Gateway Status
```bash
podman ps --filter name=gateway
```

Expected output:
```
NAMES                            STATUS
springboot-agent-portal-gateway  Up X minutes
```

### Test Policy Search via UI

1. Open browser: http://localhost:8081
2. Login with: `jimmy.solid` / `jimmy`
3. Navigate to Policies section
4. Search for policy: `487e9bde-14cc-45e7-9751-cb8568ac574b`
5. Expected: Policy details displayed (no 502 error)

### Test via API (Alternative)

```bash
# Get JWT token
$token = (Invoke-RestMethod -Uri "http://localhost:8083/auth/login" -Method POST -Body (@{login="jimmy.solid";password="jimmy"} | ConvertTo-Json) -ContentType "application/json").token

# Search policies
Invoke-RestMethod -Uri "http://localhost:8070/api/policies?q=487e9bde-14cc-45e7-9751-cb8568ac574b" -Method GET -Headers @{Authorization="Bearer $token"}
```

## Benefits of This Approach

1. **No Eureka Dependency**: Gateway works without Eureka service discovery
2. **Direct Communication**: Services communicate directly via Docker network DNS
3. **Environment-Based Configuration**: Easy to configure different URLs per environment
4. **Fallback Values**: Default localhost URLs for local development
5. **Simplified Architecture**: Removes complexity of service discovery for containerized deployments

## Network Architecture

```
Browser (localhost:8081)
    ↓
web-vue container
    ↓ (calls gateway)
agent-portal-gateway:8070
    ↓ (uses env vars)
    ├─→ product-service:8080
    ├─→ policy-service:8084
    ├─→ policy-search-service:8088
    └─→ other services...
```

All services communicate via `microservices-network` bridge network using container hostnames.

## Related Files Modified

1. [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/ProductGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/ProductGatewayClient.java)
2. [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicyGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicyGatewayClient.java)
3. [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicySearchGatewayClient.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/client/v1/PolicySearchGatewayClient.java)

## Status

✅ **RESOLVED** - Gateway successfully communicates with backend services using direct URLs from environment variables.

The UI at http://localhost:8081 should now work correctly for all operations including policy search.