# Quick Start Guide - Product Service Testing

## Step-by-Step Instructions for Windows with Podman

### Prerequisites Check

1. **Verify Podman Desktop is installed and running**
   - Open Podman Desktop application
   - Ensure it shows "Running" status

2. **Verify Java is installed**
   ```powershell
   java -version
   # Should show Java 1.8 or higher
   ```

3. **Verify Maven is installed**
   ```powershell
   mvn -version
   # Should show Maven 3.x
   ```

---

## Step 1: Start Infrastructure Containers

### Option A: Using the Automated Script (Recommended)

```powershell
# Navigate to project root
cd c:\Lab\AgenticAI\InsuranceSalesSystem

# Run the infrastructure startup script
PowerShell -ExecutionPolicy Bypass -File .\start-infrastructure.ps1
```

**Expected Output:**
```
=== Starting Infrastructure Containers ===

Checking Podman installation... Found: podman version X.X.X

Starting MongoDB... Done!
Starting Eureka Server... Done!
Starting Zipkin... Done!

=== All containers started successfully! ===

Waiting for services to be ready (30 seconds)... Done!

=== Container Status ===
NAMES           STATUS              PORTS
mongodb         Up X minutes        0.0.0.0:27017->27017/tcp
eureka-server   Up X minutes        0.0.0.0:8761->8761/tcp
zipkin          Up X minutes        0.0.0.0:9411->9411/tcp

=== Service URLs ===
MongoDB:      mongodb://localhost:27017
Eureka:       http://localhost:8761
Zipkin:       http://localhost:9411

Infrastructure is ready!
```

### Option B: Manual Commands

If the script doesn't work, run these commands manually:

```powershell
# Start MongoDB
podman run -d -p 27017:27017 --name mongodb docker.io/library/mongo:4.4

# Start Eureka Server
podman run -d -p 8761:8761 --name eureka-server docker.io/springcloud/eureka

# Start Zipkin (Optional)
podman run -d -p 9411:9411 --name zipkin docker.io/openzipkin/zipkin

# Verify containers are running
podman ps

# Wait 30 seconds for services to initialize
Start-Sleep -Seconds 30
```

---

## Step 2: Build the Product Service

```powershell
# Navigate to product-service directory
cd product-service

# Clean and build
mvn clean package

# This will take 30-60 seconds on first build
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
[INFO] Total time: XX.XXX s
[INFO] Finished at: YYYY-MM-DDTHH:MM:SS
```

**Verify JAR was created:**
```powershell
dir target\product-service-1.0.jar
```

---

## Step 3: Run the Product Service

```powershell
# Run the Spring Boot application
java -jar target\product-service-1.0.jar
```

**Expected Output:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.7.18)

2026-01-24 XX:XX:XX.XXX  INFO --- [main] p.a.a.l.m.p.p.s.ProductApplication : Starting ProductApplication...
2026-01-24 XX:XX:XX.XXX  INFO --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer : Tomcat started on port(s): 8080 (http)
2026-01-24 XX:XX:XX.XXX  INFO --- [main] p.a.a.l.m.p.p.s.ProductApplication : Started ProductApplication in X.XXX seconds
```

**Note:** Startup will take 8-15 seconds (this is expected with Spring Boot)

---

## Step 4: Test the Service

### Open a NEW PowerShell window (keep the service running in the first window)

### Test 1: Health Check
```powershell
Invoke-RestMethod -Uri http://localhost:8080/actuator/health
```

**Expected Output:**
```
status     : UP
components : @{mongo=; diskSpace=}
```

### Test 2: Get All Products
```powershell
Invoke-RestMethod -Uri http://localhost:8080/products
```

**Expected Output:** Array of 4 products (CAR, FAI, HSI, TRI)

### Test 3: Get Single Product
```powershell
Invoke-RestMethod -Uri http://localhost:8080/products/CAR
```

**Expected Output:** Product details for CAR insurance

### Test 4: Check Eureka Registration
```powershell
# Open Eureka dashboard in browser
start http://localhost:8761
```

**Expected:** You should see "PRODUCT-SERVICE" listed under "Instances currently registered with Eureka"

### Test 5: Check Zipkin Tracing
```powershell
# Make a few requests
Invoke-RestMethod -Uri http://localhost:8080/products
Invoke-RestMethod -Uri http://localhost:8080/products/CAR

# Open Zipkin dashboard
start http://localhost:9411
```

**Expected:** You should see traces for product-service requests

---

## Step 5: Run Automated Tests

### In a NEW PowerShell window:

```powershell
# Navigate to product-service directory
cd c:\Lab\AgenticAI\InsuranceSalesSystem\product-service

# Run the automated test script
PowerShell -ExecutionPolicy Bypass -File ..\test-product-service.ps1
```

**Expected Output:**
```
=== Product Service Migration Test Suite ===

Waiting for service to be ready...
Service is ready!

Running API tests...

Testing Health Check... PASS (HTTP 200)
Testing Get All Products... PASS (HTTP 200)
Testing Get CAR Product... PASS (HTTP 200)
Testing Get FAI Product... PASS (HTTP 200)
Testing Get HSI Product... PASS (HTTP 200)
Testing Get TRI Product... PASS (HTTP 200)
Testing Actuator Info... PASS (HTTP 200)
Testing Actuator Metrics... PASS (HTTP 200)

=== Test Summary ===
Passed: 8
Failed: 0

All tests passed!
```

---

## Step 6: Performance Benchmarking

### Measure Startup Time
```powershell
# Stop the service (Ctrl+C in the service window)

# Measure startup time
Measure-Command { 
    $process = Start-Process java -ArgumentList "-jar","target\product-service-1.0.jar" -PassThru -NoNewWindow
    Start-Sleep -Seconds 15
    Stop-Process -Id $process.Id -Force
}
```

**Record the TotalSeconds value**

### Measure Memory Usage
```powershell
# While service is running, check memory
Get-Process -Name java | Select-Object ProcessName, @{Name="MemoryMB";Expression={[math]::Round($_.WorkingSet64/1MB,2)}}
```

**Record the MemoryMB value**

---

## Step 7: Stop Everything

### Stop the Product Service
```powershell
# In the service window, press Ctrl+C
```

### Stop Infrastructure Containers
```powershell
# Stop all containers
podman stop mongodb eureka-server zipkin

# Or remove them completely
podman rm -f mongodb eureka-server zipkin
```

---

## Troubleshooting

### Problem: "podman: command not found"
**Solution:** 
- Ensure Podman Desktop is installed and running
- Restart PowerShell after installation
- Check PATH environment variable includes Podman

### Problem: "Port already in use"
**Solution:**
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual number)
taskkill /PID <PID> /F
```

### Problem: "Cannot connect to MongoDB"
**Solution:**
```powershell
# Check if MongoDB container is running
podman ps | Select-String mongodb

# Check MongoDB logs
podman logs mongodb

# Restart MongoDB
podman restart mongodb
```

### Problem: Service starts but tests fail
**Solution:**
```powershell
# Check service logs for errors
# Look for exceptions or connection errors

# Verify all containers are running
podman ps

# Test MongoDB connection
podman exec -it mongodb mongosh --eval "db.adminCommand('ping')"
```

---

## Success Criteria

✅ All infrastructure containers running  
✅ Product service starts successfully (8-15 seconds)  
✅ Health endpoint returns UP status  
✅ All 4 products are returned by API  
✅ Service registered with Eureka  
✅ Traces visible in Zipkin  
✅ All automated tests pass  

---

## Next Steps After Successful Testing

1. **Document Results**
   - Record startup time, memory usage, response times
   - Update MIGRATION_PROGRESS.md with test results

2. **Proceed to Pricing Service**
   - Apply lessons learned from product-service
   - Follow similar migration pattern

3. **Create Migration Templates**
   - Document reusable patterns
   - Create automation scripts

---

## Quick Reference Commands

```powershell
# Start infrastructure
.\start-infrastructure.ps1

# Build service
cd product-service
mvn clean package

# Run service
java -jar target\product-service-1.0.jar

# Test service (in new window)
Invoke-RestMethod -Uri http://localhost:8080/products

# Run automated tests
.\test-product-service.ps1

# Stop containers
podman stop mongodb eureka-server zipkin
```

---

**Document Version:** 1.0  
**Last Updated:** January 24, 2026  
**Platform:** Windows with Podman Desktop