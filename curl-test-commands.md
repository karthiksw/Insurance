# Backend Service Testing - Curl Commands Reference

## Basic HTTP Methods

### GET Request
```bash
# Simple GET request
curl -X GET http://localhost:8080/api/endpoint

# GET with headers
curl -X GET http://localhost:8080/api/endpoint \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN"

# GET with query parameters
curl -X GET "http://localhost:8080/api/endpoint?param1=value1&param2=value2"
```

### POST Request
```bash
# POST with JSON body
curl -X POST http://localhost:8080/api/endpoint \
  -H "Content-Type: application/json" \
  -d '{"key1":"value1","key2":"value2"}'

# POST with form data
curl -X POST http://localhost:8080/api/endpoint \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "key1=value1&key2=value2"

# POST with file upload
curl -X POST http://localhost:8080/api/upload \
  -F "file=@/path/to/file.txt" \
  -F "description=Test file"
```

### PUT Request
```bash
# PUT with JSON body
curl -X PUT http://localhost:8080/api/endpoint/123 \
  -H "Content-Type: application/json" \
  -d '{"key1":"updated_value"}'
```

### PATCH Request
```bash
# PATCH with JSON body
curl -X PATCH http://localhost:8080/api/endpoint/123 \
  -H "Content-Type: application/json" \
  -d '{"key1":"partial_update"}'
```

### DELETE Request
```bash
# Simple DELETE
curl -X DELETE http://localhost:8080/api/endpoint/123

# DELETE with authorization
curl -X DELETE http://localhost:8080/api/endpoint/123 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Advanced Options

### Verbose Output (see request/response details)
```bash
curl -v -X GET http://localhost:8080/api/endpoint
```

### Include Response Headers
```bash
curl -i -X GET http://localhost:8080/api/endpoint
```

### Follow Redirects
```bash
curl -L -X GET http://localhost:8080/api/endpoint
```

### Save Response to File
```bash
curl -X GET http://localhost:8080/api/endpoint -o response.json
```

### Show Only Response Time
```bash
curl -w "\nTime: %{time_total}s\n" -X GET http://localhost:8080/api/endpoint
```

### Timeout Settings
```bash
# Connection timeout (10 seconds)
curl --connect-timeout 10 -X GET http://localhost:8080/api/endpoint

# Max time for entire operation (30 seconds)
curl --max-time 30 -X GET http://localhost:8080/api/endpoint
```

## Authentication Examples

### Basic Auth
```bash
curl -X GET http://localhost:8080/api/endpoint \
  -u username:password
```

### Bearer Token
```bash
curl -X GET http://localhost:8080/api/endpoint \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### API Key
```bash
curl -X GET http://localhost:8080/api/endpoint \
  -H "X-API-Key: your-api-key-here"
```

## Testing Specific Services (Based on Your Project)

### Auth Service
```bash
# Login
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}'

# Verify token
curl -X GET http://localhost:8080/auth/verify \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Policy Service
```bash
# Get policies
curl -X GET http://localhost:8080/api/policies

# Create policy
curl -X POST http://localhost:8080/api/policies \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "policyNumber": "POL-001",
    "productCode": "PROD-001",
    "coverFrom": "2024-01-01",
    "coverTo": "2024-12-31"
  }'

# Get specific policy
curl -X GET http://localhost:8080/api/policies/POL-001 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Dashboard Service
```bash
# Get total sales
curl -X GET http://localhost:8080/api/dashboard/sales/total \
  -H "Authorization: Bearer YOUR_TOKEN"

# Get agents sales
curl -X GET http://localhost:8080/api/dashboard/sales/agents \
  -H "Authorization: Bearer YOUR_TOKEN"

# Get sales trends
curl -X GET "http://localhost:8080/api/dashboard/sales/trends?period=monthly" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Payment Service
```bash
# Process payment
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "policyNumber": "POL-001",
    "amount": 1000.00,
    "currency": "USD"
  }'
```

### Documents Service
```bash
# Find documents
curl -X GET "http://localhost:8080/api/documents?policyNumber=POL-001" \
  -H "Authorization: Bearer YOUR_TOKEN"

# Generate document
curl -X POST http://localhost:8080/api/documents/generate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "templateId": "policy-certificate",
    "policyNumber": "POL-001"
  }'
```

### Chat Service
```bash
# Send message
curl -X POST http://localhost:8080/api/chat/messages \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "message": "Hello, I need help",
    "userId": "user123"
  }'
```

## Health Check Endpoints

### Standard Health Check
```bash
curl -X GET http://localhost:8080/health
```

### Readiness Check
```bash
curl -X GET http://localhost:8080/health/readiness
```

### Liveness Check
```bash
curl -X GET http://localhost:8080/health/liveness
```

## Testing Tips

### 1. Pretty Print JSON Response (with jq)
```bash
curl -X GET http://localhost:8080/api/endpoint | jq '.'
```

### 2. Test Multiple Endpoints in Sequence
```bash
# Login and save token
TOKEN=$(curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}' \
  | jq -r '.token')

# Use token in subsequent requests
curl -X GET http://localhost:8080/api/protected \
  -H "Authorization: Bearer $TOKEN"
```

### 3. Load Testing (simple)
```bash
# Send 100 requests
for i in {1..100}; do
  curl -X GET http://localhost:8080/api/endpoint &
done
wait
```

### 4. Check Response Status Code Only
```bash
curl -o /dev/null -s -w "%{http_code}\n" http://localhost:8080/api/endpoint
```

### 5. Test with Different Content Types
```bash
# JSON
curl -X POST http://localhost:8080/api/endpoint \
  -H "Content-Type: application/json" \
  -d '{"key":"value"}'

# XML
curl -X POST http://localhost:8080/api/endpoint \
  -H "Content-Type: application/xml" \
  -d '<root><key>value</key></root>'
```

## Common Port Numbers (Micronaut Services)
- Gateway: 8080
- Auth Service: 8081
- Policy Service: 8082
- Payment Service: 8083
- Dashboard Service: 8084
- Documents Service: 8085
- Chat Service: 8086
- Product Service: 8087
- Pricing Service: 8088

## Troubleshooting

### Connection Refused
```bash
# Check if service is running
curl -v http://localhost:8080/health
```

### SSL/TLS Issues
```bash
# Skip SSL verification (development only!)
curl -k https://localhost:8443/api/endpoint
```

### Proxy Settings
```bash
# Use proxy
curl -x http://proxy:8080 http://localhost:8080/api/endpoint

# Bypass proxy for localhost
curl --noproxy localhost http://localhost:8080/api/endpoint