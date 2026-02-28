# Product Service - Spring Boot Migration Testing Guide

## Overview
This guide provides comprehensive testing procedures for the migrated product-service from Micronaut to Spring Boot.

**Platform:** Windows with Podman Desktop

---

## Prerequisites

### Required Infrastructure
1. **MongoDB** - Running on localhost:27017
2. **Eureka Server** - Running on localhost:8761
3. **Zipkin** - Running on localhost:9411 (optional for tracing)

### Setup Commands (Podman on Windows)

```powershell
# Start MongoDB
podman run -d -p 27017:27017 --name mongodb docker.io/library/mongo:4.4

# Start Eureka Server
podman run -d -p 8761:8761 --name eureka-server docker.io/springcloud/eureka

# Start Zipkin (Optional for tracing)
podman run -d -p 9411:9411 --name zipkin docker.io/openzipkin/zipkin
```

### Verify Containers are Running

```powershell
# List running containers
podman ps

# Expected output:
# CONTAINER ID  IMAGE                              COMMAND     CREATED        STATUS        PORTS                     NAMES
# xxxxxxxxxxxx  docker.io/library/mongo:4.4        mongod      X minutes ago  Up X minutes  0.0.0.0:27017->27017/tcp  mongodb
# xxxxxxxxxxxx  docker.io/springcloud/eureka       ...         X minutes ago  Up X minutes  0.0.0.0:8761->8761/tcp    eureka-server
# xxxxxxxxxxxx  docker.io/openzipkin/zipkin        ...         X minutes ago  Up X minutes  0.0.0.0:9411->9411/tcp    zipkin
```

### Container Management Commands

```powershell
# Stop containers
podman stop mongodb eureka-server zipkin

# Start containers
podman start mongodb eureka-server zipkin

# Remove containers (if needed to recreate)
podman rm -f mongodb eureka-server zipkin

# View container logs
podman logs mongodb
podman logs eureka-server
podman logs zipkin

# Execute commands inside container
podman exec -it mongodb mongosh
```

---

## Build and Run

### 1. Build the Service

```powershell
# Navigate to product-service directory
cd product-service

# Clean and build
mvn clean package

# Expected output:
# - JAR file: target\product-service-1.0.jar
# - Build time: ~30-60 seconds (first build)
```

### 2. Run the Service

```powershell
# Run Spring Boot application
java -jar target\product-service-1.0.jar

# Or using Maven
mvn spring-boot:run
```

### 3. Verify Startup

**Expected Console Output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.7.18)

[INFO] Starting ProductApplication...
[INFO] Tomcat started on port(s): 8080 (http)
[INFO] Started ProductApplication in X.XXX seconds
```

**Startup Time Comparison:**
- Micronaut: ~1-2 seconds
- Spring Boot: ~8-15 seconds (expected 10-15x slower)

---

## Testing Checklist

### Phase 1: Infrastructure Validation

#### ✅ MongoDB Connection
```powershell
# Check if MongoDB is accessible
podman exec -it mongodb mongosh --eval "db.adminCommand('ping')"

# Expected output: { ok: 1 }
```

#### ✅ Eureka Registration
```powershell
# Check Eureka dashboard (open in browser)
start http://localhost:8761/

# Or use curl/Invoke-WebRequest
Invoke-WebRequest -Uri http://localhost:8761/ -UseBasicParsing

# Verify product-service is registered
# Look for "PRODUCT-SERVICE" in the instances list
```

#### ✅ Health Endpoint
```powershell
# Check health endpoint
Invoke-RestMethod -Uri http://localhost:8080/actuator/health

# Expected response:
# status     : UP
# components : @{mongo=; diskSpace=}
```

### Phase 2: API Endpoint Testing

#### Test 1: Get All Products
```powershell
# Request
Invoke-RestMethod -Uri http://localhost:8080/products

# Expected Response: Array of 4 products (CAR, FAI, HSI, TRI)
```

#### Test 2: Get Single Product
```powershell
# Request
Invoke-RestMethod -Uri http://localhost:8080/products/CAR

# Expected Response: Product object with code "CAR"
```

#### Test 3: Product Not Found
```powershell
# Request (should return empty or 404)
Invoke-RestMethod -Uri http://localhost:8080/products/INVALID -ErrorAction SilentlyContinue
```

### Phase 3: Data Validation

#### Verify Data Loader
```powershell
# Check MongoDB directly
podman exec -it mongodb mongosh

# In MongoDB shell:
use products-demo
db.product.find().pretty()

# Expected: 4 products (CAR, FAI, HSI, TRI)
# Type 'exit' to leave MongoDB shell
```

#### Verify Reactive Operations
```powershell
# All endpoints should return immediately (reactive)
# Measure response time
Measure-Command { Invoke-RestMethod -Uri http://localhost:8080/products }

# Expected: TotalMilliseconds < 100ms for cached data
```

### Phase 4: Performance Testing

#### Startup Time Benchmark
```powershell
# Measure startup time
Measure-Command { java -jar target\product-service-1.0.jar }

# Record:
# - Micronaut baseline: ~1-2 seconds
# - Spring Boot actual: ~8-15 seconds
# - Ratio: 8-15x slower (expected)
```

#### Memory Usage Benchmark
```powershell
# Check Java processes
Get-Process -Name java | Select-Object ProcessName, WorkingSet64

# WorkingSet64 is memory in bytes
# Convert to MB: WorkingSet64 / 1MB

# Record:
# - Micronaut baseline: ~50-100 MB
# - Spring Boot actual: ~150-300 MB
# - Ratio: 2-3x more memory (expected)
```

#### Response Time Benchmark (Using Apache Bench)
```powershell
# Install Apache Bench via Chocolatey (if not installed)
# choco install apache-httpd

# Or download from: https://www.apachelounge.com/download/

# Run load test
ab.exe -n 1000 -c 10 http://localhost:8080/products

# Record:
# - Mean response time
# - 95th percentile
# - 99th percentile
# - Requests per second
```

### Phase 5: Distributed Tracing

#### Verify Zipkin Integration
```powershell
# Make some requests
Invoke-RestMethod -Uri http://localhost:8080/products
Invoke-RestMethod -Uri http://localhost:8080/products/CAR

# Open Zipkin UI in browser
start http://localhost:9411

# Verify:
# - Traces appear for product-service
# - Span details show MongoDB calls
# - Timing information is accurate
```

### Phase 6: Actuator Endpoints

#### Test Management Endpoints
```powershell
# Health
Invoke-RestMethod -Uri http://localhost:8080/actuator/health

# Info
Invoke-RestMethod -Uri http://localhost:8080/actuator/info

# Metrics
Invoke-RestMethod -Uri http://localhost:8080/actuator/metrics

# Specific metric (JVM memory)
Invoke-RestMethod -Uri http://localhost:8080/actuator/metrics/jvm.memory.used
```

---

## Test Results Template

### Test Execution Summary

**Date:** _____________  
**Tester:** _____________  
**Environment:** Windows with Podman Desktop

| Test Category | Status | Notes |
|---------------|--------|-------|
| MongoDB Connection | ⬜ Pass / ⬜ Fail | |
| Eureka Registration | ⬜ Pass / ⬜ Fail | |
| Health Endpoint | ⬜ Pass / ⬜ Fail | |
| Get All Products | ⬜ Pass / ⬜ Fail | |
| Get Single Product | ⬜ Pass / ⬜ Fail | |
| Product Not Found | ⬜ Pass / ⬜ Fail | |
| Data Loader | ⬜ Pass / ⬜ Fail | |
| Reactive Operations | ⬜ Pass / ⬜ Fail | |
| Zipkin Tracing | ⬜ Pass / ⬜ Fail | |
| Actuator Endpoints | ⬜ Pass / ⬜ Fail | |

### Performance Metrics

| Metric | Micronaut | Spring Boot | Ratio | Acceptable? |
|--------|-----------|-------------|-------|-------------|
| Startup Time | ___s | ___s | ___x | ⬜ Yes / ⬜ No |
| Memory Usage | ___MB | ___MB | ___x | ⬜ Yes / ⬜ No |
| Response Time (mean) | ___ms | ___ms | ___x | ⬜ Yes / ⬜ No |
| Response Time (p95) | ___ms | ___ms | ___x | ⬜ Yes / ⬜ No |
| Response Time (p99) | ___ms | ___ms | ___x | ⬜ Yes / ⬜ No |
| Requests/sec | ___ | ___ | ___x | ⬜ Yes / ⬜ No |

### Issues Found

| # | Severity | Description | Status |
|---|----------|-------------|--------|
| 1 | | | |
| 2 | | | |
| 3 | | | |

### Overall Assessment

**Migration Status:** ⬜ Success / ⬜ Partial / ⬜ Failed

**Recommendation:** ⬜ Proceed to pricing-service / ⬜ Fix issues first / ⬜ Rollback

**Notes:**
_____________________________________________
_____________________________________________
_____________________________________________

---

## Troubleshooting

### Issue: Service Won't Start

**Symptoms:**
- Application fails to start
- Port already in use error

**Solutions:**
```powershell
# Check if port 8080 is in use
netstat -ano | findstr :8080

# Kill process using port (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or use different port
java -jar target\product-service-1.0.jar --server.port=8081
```

### Issue: MongoDB Connection Failed

**Symptoms:**
- "Failed to connect to MongoDB" error
- Health check shows MongoDB DOWN

**Solutions:**
```powershell
# Verify MongoDB is running
podman ps | Select-String mongodb

# Check MongoDB logs
podman logs mongodb

# Restart MongoDB
podman restart mongodb

# Test MongoDB connection
podman exec -it mongodb mongosh --eval "db.adminCommand('ping')"

# Verify connection string in application.yml
```

### Issue: Eureka Registration Failed

**Symptoms:**
- Service not visible in Eureka dashboard
- "Connection refused" to Eureka server

**Solutions:**
```powershell
# Verify Eureka is running
podman ps | Select-String eureka

# Check Eureka logs
podman logs eureka-server

# Test Eureka endpoint
Invoke-WebRequest -Uri http://localhost:8761/ -UseBasicParsing

# Disable Eureka temporarily for testing
# In application.yml:
# eureka:
#   client:
#     enabled: false
```

### Issue: Podman Networking on Windows

**Symptoms:**
- Cannot connect to containers from host
- Containers can't reach each other

**Solutions:**
```powershell
# Check Podman machine status
podman machine list

# Restart Podman machine
podman machine stop
podman machine start

# Verify port forwarding
podman port mongodb
podman port eureka-server

# If using WSL2, ensure WSL is running
wsl --list --running
```

### Issue: Slow Startup

**Symptoms:**
- Startup takes > 30 seconds
- Application hangs during startup

**Solutions:**
```powershell
# Enable debug logging
java -jar target\product-service-1.0.jar --logging.level.root=DEBUG

# Check for network timeouts
# Disable Eureka/Zipkin temporarily

# Increase JVM memory
java -Xmx512m -jar target\product-service-1.0.jar
```

### Issue: API Returns 404

**Symptoms:**
- All API calls return 404
- Controller not mapped

**Solutions:**
```powershell
# Check application logs for controller mapping
# Look for "Mapped" entries

# Verify @RestController and @RequestMapping annotations

# Test with actuator endpoint first
Invoke-RestMethod -Uri http://localhost:8080/actuator/health
```

---

## Automated Testing Script (PowerShell)

```powershell
# test-product-service.ps1

Write-Host "=== Product Service Migration Test Suite ===" -ForegroundColor Cyan
Write-Host ""

# Configuration
$ServiceUrl = "http://localhost:8080"
$EurekaUrl = "http://localhost:8761"

# Test counter
$Passed = 0
$Failed = 0

# Function to test endpoint
function Test-Endpoint {
    param(
        [string]$Name,
        [string]$Url,
        [int]$ExpectedCode
    )
    
    Write-Host "Testing $Name... " -NoNewline
    
    try {
        $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -ErrorAction Stop
        $actualCode = $response.StatusCode
        
        if ($actualCode -eq $ExpectedCode) {
            Write-Host "PASS" -ForegroundColor Green -NoNewline
            Write-Host " (HTTP $actualCode)"
            $script:Passed++
        } else {
            Write-Host "FAIL" -ForegroundColor Red -NoNewline
            Write-Host " (Expected $ExpectedCode, got $actualCode)"
            $script:Failed++
        }
    } catch {
        Write-Host "FAIL" -ForegroundColor Red -NoNewline
        Write-Host " (Error: $($_.Exception.Message))"
        $script:Failed++
    }
}

# Wait for service to be ready
Write-Host "Waiting for service to be ready..."
$maxAttempts = 30
$attempt = 0

while ($attempt -lt $maxAttempts) {
    try {
        $null = Invoke-WebRequest -Uri "$ServiceUrl/actuator/health" -UseBasicParsing -ErrorAction Stop
        Write-Host "Service is ready!" -ForegroundColor Green
        break
    } catch {
        Write-Host "." -NoNewline
        Start-Sleep -Seconds 2
        $attempt++
    }
}

if ($attempt -eq $maxAttempts) {
    Write-Host ""
    Write-Host "Service failed to start within timeout!" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Run tests
Write-Host "Running API tests..." -ForegroundColor Cyan
Write-Host ""

Test-Endpoint "Health Check" "$ServiceUrl/actuator/health" 200
Test-Endpoint "Get All Products" "$ServiceUrl/products" 200
Test-Endpoint "Get CAR Product" "$ServiceUrl/products/CAR" 200
Test-Endpoint "Get FAI Product" "$ServiceUrl/products/FAI" 200
Test-Endpoint "Get HSI Product" "$ServiceUrl/products/HSI" 200
Test-Endpoint "Get TRI Product" "$ServiceUrl/products/TRI" 200
Test-Endpoint "Actuator Info" "$ServiceUrl/actuator/info" 200
Test-Endpoint "Actuator Metrics" "$ServiceUrl/actuator/metrics" 200

Write-Host ""
Write-Host "=== Test Summary ===" -ForegroundColor Cyan
Write-Host "Passed: " -NoNewline
Write-Host "$Passed" -ForegroundColor Green
Write-Host "Failed: " -NoNewline
Write-Host "$Failed" -ForegroundColor Red
Write-Host ""

if ($Failed -eq 0) {
    Write-Host "All tests passed!" -ForegroundColor Green
    exit 0
} else {
    Write-Host "Some tests failed!" -ForegroundColor Red
    exit 1
}
```

**Usage:**
```powershell
# Run the test script
.\test-product-service.ps1

# Or with execution policy bypass
PowerShell -ExecutionPolicy Bypass -File .\test-product-service.ps1
```

---

## Quick Start Guide

### Complete Setup and Test (Copy-Paste)

```powershell
# 1. Start infrastructure containers
podman run -d -p 27017:27017 --name mongodb docker.io/library/mongo:4.4
podman run -d -p 8761:8761 --name eureka-server docker.io/springcloud/eureka
podman run -d -p 9411:9411 --name zipkin docker.io/openzipkin/zipkin

# 2. Wait for containers to be ready (30 seconds)
Start-Sleep -Seconds 30

# 3. Verify containers are running
podman ps

# 4. Build the service
cd product-service
mvn clean package

# 5. Run the service
Start-Process java -ArgumentList "-jar","target\product-service-1.0.jar"

# 6. Wait for service to start (15 seconds)
Start-Sleep -Seconds 15

# 7. Test the service
Invoke-RestMethod -Uri http://localhost:8080/actuator/health
Invoke-RestMethod -Uri http://localhost:8080/products

# 8. Open dashboards in browser
start http://localhost:8761  # Eureka
start http://localhost:9411  # Zipkin
```

---

## Next Steps After Testing

1. **If All Tests Pass:**
   - Document performance metrics in MIGRATION_PROGRESS.md
   - Proceed to pricing-service migration
   - Create migration templates based on learnings

2. **If Tests Fail:**
   - Document issues in MIGRATION_PROGRESS.md
   - Fix critical issues
   - Re-run tests
   - Adjust migration strategy if needed

3. **Performance Concerns:**
   - If startup time > 20 seconds: Investigate lazy initialization
   - If memory > 400 MB: Check for memory leaks
   - If response time > 200ms: Profile and optimize

---

**Document Version:** 1.1  
**Last Updated:** January 24, 2026  
**Platform:** Windows with Podman Desktop  
**Status:** Ready for Testing