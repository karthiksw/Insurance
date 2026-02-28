# Policy Service - Test Guide

## Overview
The policy-service follows an insurance workflow:
1. **Create Offer** - Generate a quote with pricing
2. **Create Policy** - Convert approved offer to policy
3. **Get Policy** - Retrieve policy details

## Prerequisites
- policy-service running on http://localhost:8084
- pricing-service running (for offer pricing)
- product-service running (for product definitions)

## Test Commands

### 1. Simple Direct Policy Creation (Simplified)

If you just want to test the endpoint without the full workflow, you can try creating a policy directly:

```bash
curl -X POST http://localhost:8084/policies \
  -H "Content-Type: application/json" \
  -d '{
    "offerNumber": "test-offer-123",
    "policyHolder": {
      "firstName": "John",
      "lastName": "Doe",
      "taxId": "123456789"
    },
    "agentLogin": "test-agent"
  }'
```

**Note**: This will likely fail because the offer doesn't exist. The proper workflow requires creating an offer first.

### 2. Complete Workflow (Recommended)

#### Step 1: Create an Offer

First, check if the offers endpoint exists:

```bash
curl -X POST http://localhost:8084/offers \
  -H "Content-Type: application/json" \
  -d '{
    "productCode": "TRI",
    "policyFrom": "2026-02-01",
    "policyTo": "2027-02-01",
    "selectedCovers": ["C1"],
    "answers": []
  }'
```

#### Step 2: Create Policy from Offer

Use the offer number from Step 1:

```bash
curl -X POST http://localhost:8084/policies \
  -H "Content-Type: application/json" \
  -d '{
    "offerNumber": "OFFER_NUMBER_FROM_STEP_1",
    "policyHolder": {
      "firstName": "John",
      "lastName": "Doe",
      "taxId": "123456789"
    },
    "agentLogin": "test-agent"
  }'
```

#### Step 3: Get Policy Details

Use the policy number from Step 2:

```bash
curl http://localhost:8084/policies/POLICY_NUMBER_FROM_STEP_2
```

### 3. PowerShell Version (Windows)

```powershell
# Create Policy
$body = @{
    offerNumber = "test-offer-123"
    policyHolder = @{
        firstName = "John"
        lastName = "Doe"
        taxId = "123456789"
    }
    agentLogin = "test-agent"
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8084/policies" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body
```

## Available Endpoints

### Policy Endpoints
- `GET /policies/{policyNumber}` - Get policy details
- `POST /policies` - Create new policy from offer
- `POST /policies/terminate` - Terminate existing policy

### Health Check
```bash
curl http://localhost:8084/actuator/health
```

## Expected Responses

### Successful Policy Creation
```json
{
  "policyNumber": "POL-2026-001",
  "status": "ACTIVE"
}
```

### Policy Not Found (404)
```json
{
  "timestamp": "2026-01-30T06:28:48.564+00:00",
  "status": 404,
  "error": "Not Found",
  "path": "/policies/non-existent-policy"
}
```

### Internal Error (500)
```json
{
  "timestamp": "2026-01-30T06:28:48.564+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "path": "/policies/test-policy-123"
}
```

## Troubleshooting

### Error: 404 Not Found
- Endpoint doesn't exist or service not running
- Check: `curl http://localhost:8084/actuator/health`

### Error: 405 Method Not Allowed
- Wrong HTTP method (GET vs POST)
- `/policies` without path variable requires POST
- `/policies/{number}` requires GET

### Error: 500 Internal Server Error
- Policy/Offer doesn't exist in database
- Missing required services (pricing-service, product-service)
- Check logs: `podman logs springboot-policy-service`

### Error: Connection Refused
- Service not running
- Check: `podman ps | grep policy-service`
- Start: `podman start springboot-policy-service`

## Database Query Verification

When you query a policy, you should see in the logs:
```
binding parameter [1] as [VARCHAR] - [your-policy-number]
```

This confirms the endpoint is working and querying the database.