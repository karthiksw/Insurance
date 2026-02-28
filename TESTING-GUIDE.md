# Testing Guide for Micronaut Microservices POC

## Issue Diagnosis

You're getting a 404 error because:
1. **Wrong Port**: The gateway runs on port **8081** (not 8080)
2. **Wrong Path**: The endpoint is `/policies/{policyNumber}` (not `/api/policies`)
3. **Service Discovery**: Services use Consul for discovery and need to be registered

## Architecture Overview

```
Port 8080 - Web Vue Frontend
Port 8081 - Agent Portal Gateway (API Gateway)
Port 8500 - Consul (Service Discovery)
Port 9411 - Zipkin (Tracing)
Port 9092 - Kafka
Port 9200 - Elasticsearch
```

Individual services register with Consul and get dynamic ports.

## Correct API Endpoints

### 1. Check Gateway Health
```bash
curl -X GET http://localhost:8081/health
```

### 2. Check Consul Services
```bash
# List all registered services
curl -X GET http://localhost:8500/v1/catalog/services

# Check policy-service registration
curl -X GET http://localhost:8500/v1/catalog/service/policy-service
```

### 3. Policy Service Endpoints (via Gateway)

#### Get Policy Details
```bash
# Get specific policy by policy number
curl -X GET http://localhost:8081/policies/POL-001 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Create Policy
```bash
curl -X POST http://localhost:8081/policies \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "productCode": "TRI",
    "policyHolderFirstName": "John",
    "policyHolderLastName": "Doe",
    "policyHolderTaxId": "123456789",
    "coverFrom": "2024-01-01",
    "coverTo": "2024-12-31",
    "selectedCovers": ["C1", "C2"],
    "answers": []
  }'
```

#### Terminate Policy
```bash
curl -X POST http://localhost:8081/policies/terminate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "policyNumber": "POL-001",
    "terminationDate": "2024-06-30"
  }'
```

### 4. Create Offer (before creating policy)
```bash
curl -X POST http://localhost:8081/offers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "productCode": "TRI",
    "policyFrom": "2024-01-01",
    "policyTo": "2024-12-31",
    "selectedCovers": ["C1", "C2"],
    "answers": []
  }'
```

## Authentication

### 1. Login to Get JWT Token
```bash
# Login with auth service
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin"
  }'
```

Response will contain a JWT token:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### 2. Use Token in Subsequent Requests
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X GET http://localhost:8081/policies/POL-001 \
  -H "Authorization: Bearer $TOKEN"
```

## Other Service Endpoints

### Product Service
```bash
# Get all products
curl -X GET http://localhost:8081/products \
  -H "Authorization: Bearer $TOKEN"

# Get specific product
curl -X GET http://localhost:8081/products/TRI \
  -H "Authorization: Bearer $TOKEN"
```

### Dashboard Service
```bash
# Get total sales
curl -X GET http://localhost:8081/dashboard/sales/total \
  -H "Authorization: Bearer $TOKEN"

# Get agents sales
curl -X GET http://localhost:8081/dashboard/sales/agents \
  -H "Authorization: Bearer $TOKEN"

# Get sales trends
curl -X GET http://localhost:8081/dashboard/sales/trends \
  -H "Authorization: Bearer $TOKEN"
```

### Payment Service
```bash
# Get account balance
curl -X GET http://localhost:8081/payments/accounts/POL-001 \
  -H "Authorization: Bearer $TOKEN"
```

### Documents Service
```bash
# Find documents
curl -X GET http://localhost:8081/documents?policyNumber=POL-001 \
  -H "Authorization: Bearer $TOKEN"
```

### Policy Search Service
```bash
# Search policies
curl -X GET "http://localhost:8081/policies/search?query=John" \
  -H "Authorization: Bearer $TOKEN"
```

## Troubleshooting Steps

### 1. Verify All Services Are Running
```bash
# Check Podman containers
podman ps

# Should see these containers running:
# - consul
# - zipkin
# - kafka
# - elasticsearch
# - mongo
# - jsreport
# - mn-agent-portal-gateway
# - mn-policy-service
# - mn-auth-service
# - mn-product-service
# - mn-pricing-service
# - mn-payment-service
# - mn-dashboard-service
# - mn-documents-service
# - mn-policy-search-service
# - mn-chat-service
# - mn-web-vue
```

### 2. Check Consul Service Registration
```bash
# View Consul UI
# Open browser: http://localhost:8500/ui

# Or use API
curl http://localhost:8500/v1/catalog/services | jq
```

### 3. Check Gateway Logs
```bash
podman logs mn-agent-portal-gateway
```

### 4. Check Policy Service Logs
```bash
podman logs mn-policy-service
```

### 5. Test Without Authentication (if security is disabled)
```bash
# Some endpoints might work without auth in development
curl -v -X GET http://localhost:8081/health
```

## Common Issues and Solutions

### Issue 1: 404 Not Found
**Problem**: Using wrong port or path
**Solution**: 
- Use port 8081 (not 8080)
- Use correct path: `/policies/{policyNumber}` not `/api/policies`

### Issue 2: 401 Unauthorized
**Problem**: Missing or invalid JWT token
**Solution**: 
1. Login first to get token
2. Include token in Authorization header

### Issue 3: Service Not Found
**Problem**: Service not registered with Consul
**Solution**:
1. Check if Consul is running: `curl http://localhost:8500/v1/status/leader`
2. Restart the service
3. Check service logs for registration errors

### Issue 4: Connection Refused
**Problem**: Service not running or wrong port
**Solution**:
1. Verify service is running: `podman ps`
2. Check service logs: `podman logs <container-name>`
3. Restart service if needed

## Testing Workflow

### Complete Test Flow:
```bash
# 1. Check gateway health
curl http://localhost:8081/health

# 2. Login to get token
TOKEN=$(curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin"}' \
  | jq -r '.token')

echo "Token: $TOKEN"

# 3. Get products
curl -X GET http://localhost:8081/products \
  -H "Authorization: Bearer $TOKEN" | jq

# 4. Create an offer
OFFER=$(curl -X POST http://localhost:8081/offers \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "productCode": "TRI",
    "policyFrom": "2024-01-01",
    "policyTo": "2024-12-31",
    "selectedCovers": ["C1"],
    "answers": []
  }' | jq)

echo "Offer: $OFFER"

# 5. Create policy from offer
POLICY=$(curl -X POST http://localhost:8081/policies \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "offerNumber": "'"$(echo $OFFER | jq -r '.offerNumber')"'",
    "policyHolderFirstName": "John",
    "policyHolderLastName": "Doe",
    "policyHolderTaxId": "123456789"
  }' | jq)

echo "Policy: $POLICY"

# 6. Get policy details
POLICY_NUMBER=$(echo $POLICY | jq -r '.policyNumber')
curl -X GET http://localhost:8081/policies/$POLICY_NUMBER \
  -H "Authorization: Bearer $TOKEN" | jq
```

## Quick Reference

| Service | Default Port | Health Check |
|---------|-------------|--------------|
| Gateway | 8081 | http://localhost:8081/health |
| Consul | 8500 | http://localhost:8500/v1/status/leader |
| Zipkin | 9411 | http://localhost:9411/health |
| Kafka | 9092 | - |
| Elasticsearch | 9200 | http://localhost:9200/_cluster/health |
| Web Vue | 8080 | http://localhost:8080 |

## Notes

- All services use **Consul** for service discovery
- Gateway routes requests to services via service names (not direct ports)
- Services get **dynamic ports** assigned by Consul
- **JWT authentication** is required for most endpoints
- Use **network_mode: host** in docker-compose (services share host network)