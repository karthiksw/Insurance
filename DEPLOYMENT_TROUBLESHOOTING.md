# Spring Boot Deployment - Troubleshooting Guide

## Common Issues and Solutions

### Issue 1: Network Error - "External network [microservices-network] does not exists"

**Error Message:**
```
RuntimeError: External network [microservices-network] does not exists
```

**Root Cause:**
The `springboot-app.yml` was configured to use an external network, but the network wasn't created by the infrastructure deployment.

**Solution:**
✅ **FIXED** - Updated [`scripts/springboot-app.yml`](scripts/springboot-app.yml:259-261) to create the network instead of expecting it as external.

### Issue 2: Old Containers Blocking Deployment

**Error Messages:**
```
Error: no container with name or ID "springboot-*" found: no such container
Error: not all containers could be removed from pod
Error: "scripts_microservices-network" has associated containers with it
```

**Root Cause:**
Old Micronaut containers or previous Spring Boot deployment attempts are still running and blocking new deployment.

**Solution:**

#### Option A: Use Cleanup Script (Recommended)
```powershell
cd scripts
.\podman-cleanup-old.ps1
```

This script will:
- Remove all old Micronaut containers (`mn-*`)
- Remove any stuck Spring Boot containers (`springboot-*`)
- Clean up old pods and networks
- Prepare for fresh deployment

#### Option B: Manual Cleanup
```powershell
# Stop all containers
podman stop -a

# Remove all containers
podman rm -a -f

# Remove all pods
podman pod rm -a -f

# Remove networks (except default)
podman network prune -f

# Remove unused volumes (optional - WARNING: deletes data!)
podman volume prune -f
```

### Issue 3: Port Already in Use

**Error Message:**
```
Error: cannot listen on the TCP port: listen tcp :8080: bind: address already in use
```

**Solution:**

#### Find and Kill Process
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process (replace <PID> with actual process ID)
taskkill /PID <PID> /F
```

#### Or Stop Old Containers
```powershell
# List all running containers
podman ps

# Stop specific container
podman stop <container-name>

# Or stop all
podman stop -a
```

### Issue 4: Services Build But Don't Start

**Symptoms:**
- Images build successfully
- Containers are created but immediately exit
- No containers shown in `podman ps`

**Solution:**

#### Check Logs
```powershell
# View logs of exited container
podman logs springboot-product-service

# Common issues in logs:
# - JAR file not found
# - MongoDB connection failed
# - Kafka connection failed
```

#### Verify Infrastructure
```powershell
# Check if infrastructure is running
podman ps | findstr "mongo kafka elasticsearch"

# If not running, start infrastructure first
cd scripts
.\podman-springboot-infra-up.ps1

# Wait 30-60 seconds, then start services
.\podman-springboot-app-up.ps1
```

#### Rebuild Services
```powershell
# From project root
mvn clean package -DskipTests

# Then redeploy
cd scripts
.\podman-springboot-app-up.ps1
```

### Issue 5: Cannot Connect to MongoDB/Kafka

**Error in Logs:**
```
MongoSocketOpenException: Exception opening socket
KafkaException: Failed to construct kafka consumer
```

**Solution:**

#### Verify Infrastructure Services
```powershell
# Check if services are running
podman ps | findstr "mongo kafka"

# Check MongoDB logs
podman logs mongo

# Check Kafka logs
podman logs kafka

# Restart if needed
podman restart mongo
podman restart kafka
```

#### Check Network Connectivity
```powershell
# Verify network exists
podman network ls | findstr microservices

# Inspect network
podman network inspect microservices-network

# Verify containers are on the network
podman inspect springboot-product-service | findstr -i network
```

## Complete Cleanup and Fresh Start

If you're experiencing persistent issues, perform a complete cleanup:

### Step 1: Stop Everything
```powershell
cd scripts

# Stop Spring Boot services
podman-compose -f springboot-app.yml down 2>$null

# Stop infrastructure
podman-compose -f springboot-infra.yml down 2>$null

# Or use cleanup script
.\podman-cleanup-old.ps1
```

### Step 2: Nuclear Option (if needed)
```powershell
# WARNING: This removes EVERYTHING including data!

# Stop all containers
podman stop -a

# Remove all containers
podman rm -a -f

# Remove all pods
podman pod rm -a -f

# Remove all networks
podman network prune -f

# Remove all volumes (DELETES ALL DATA!)
podman volume prune -f

# Remove all images (optional)
podman image prune -a -f
```

### Step 3: Fresh Deployment
```powershell
# 1. Build services
cd C:\Lab\AgenticAI\InsuranceSalesSystem
mvn clean package -DskipTests

# 2. Start infrastructure
cd scripts
.\podman-springboot-infra-up.ps1

# 3. Wait 30-60 seconds

# 4. Start services
.\podman-springboot-app-up.ps1
```

## Verification Steps

### 1. Check Infrastructure
```powershell
podman ps --filter "name=mongo" --filter "name=kafka" --filter "name=elasticsearch"
```

Expected output: 6 containers running (mongo, kafka, kafkamanager, elasticsearch, zipkin, jsreport)

### 2. Check Microservices
```powershell
podman ps --filter "name=springboot-"
```

Expected output: 11 containers running (10 services + web-vue)

### 3. Test Health Endpoints
```powershell
# Test each service
curl http://localhost:8080/actuator/health  # Product
curl http://localhost:8082/actuator/health  # Pricing
curl http://localhost:8083/actuator/health  # Auth
curl http://localhost:8084/actuator/health  # Policy
curl http://localhost:8085/actuator/health  # Payment
curl http://localhost:8086/actuator/health  # Documents
curl http://localhost:8087/actuator/health  # Chat
curl http://localhost:8088/actuator/health  # Policy Search
curl http://localhost:8089/actuator/health  # Dashboard
curl http://localhost:8070/actuator/health  # Gateway
```

Expected response: `{"status":"UP"}`

### 4. Access Web UI
```
http://localhost:8081
```

## Deployment Best Practices

### 1. Always Clean Up First
```powershell
cd scripts
.\podman-cleanup-old.ps1
```

### 2. Deploy in Order
```powershell
# Step 1: Infrastructure (wait 30-60 seconds)
.\podman-springboot-infra-up.ps1

# Step 2: Services (wait 1-2 minutes)
.\podman-springboot-app-up.ps1
```

### 3. Monitor Logs
```powershell
# Watch all service logs
podman-compose -f springboot-app.yml logs -f

# Watch specific service
podman-compose -f springboot-app.yml logs -f product-service
```

### 4. Verify Before Testing
```powershell
# Check all containers are running
podman ps

# Check health endpoints
curl http://localhost:8080/actuator/health
```

## Quick Reference Commands

### View Status
```powershell
# All containers
podman ps -a

# Only running
podman ps

# Filter by name
podman ps --filter "name=springboot-"
```

### View Logs
```powershell
# Specific container
podman logs springboot-product-service

# Follow logs
podman logs -f springboot-product-service

# Last 100 lines
podman logs --tail 100 springboot-product-service
```

### Restart Services
```powershell
# Restart specific service
podman restart springboot-product-service

# Restart all Spring Boot services
podman-compose -f scripts/springboot-app.yml restart
```

### Stop Services
```powershell
# Stop specific service
podman stop springboot-product-service

# Stop all Spring Boot services
podman-compose -f scripts/springboot-app.yml down

# Stop infrastructure
podman-compose -f scripts/springboot-infra.yml down
```

## Getting Help

### Check Logs First
```powershell
podman logs <container-name>
```

### Check Container Status
```powershell
podman inspect <container-name>
```

### Check Network
```powershell
podman network inspect microservices-network
```

### Check Resources
```powershell
# Podman system info
podman system info

# Disk usage
podman system df
```

## Related Documentation

- [`DEPLOYMENT_QUICKSTART.md`](DEPLOYMENT_QUICKSTART.md) - Quick start guide
- [`SPRINGBOOT_PODMAN_DEPLOYMENT_GUIDE.md`](SPRINGBOOT_PODMAN_DEPLOYMENT_GUIDE.md) - Complete deployment guide
- [`scripts/podman-cleanup-old.ps1`](scripts/podman-cleanup-old.ps1) - Cleanup script
- [`scripts/springboot-infra.yml`](scripts/springboot-infra.yml) - Infrastructure configuration
- [`scripts/springboot-app.yml`](scripts/springboot-app.yml) - Services configuration