# Troubleshooting: Connection Aborted Error

## Issue
```
curl: (56) Recv failure: Connection was aborted
```

This means the gateway service is either:
1. Not running
2. Crashed/restarting
3. Network configuration issue
4. Port conflict

## Step-by-Step Diagnosis

### Step 1: Check if Containers are Running
```bash
# List all running containers
podman ps

# List all containers (including stopped)
podman ps -a
```

**Expected Output**: You should see containers like:
- mn-agent-portal-gateway
- mn-policy-service
- mn-auth-service
- consul
- kafka
- etc.

### Step 2: Check Gateway Container Status
```bash
# Check if gateway container exists and its status
podman ps -a | grep gateway

# Check gateway container details
podman inspect mn-agent-portal-gateway
```

### Step 3: Check Gateway Logs
```bash
# View gateway logs
podman logs mn-agent-portal-gateway

# Follow logs in real-time
podman logs -f mn-agent-portal-gateway

# Last 50 lines
podman logs --tail 50 mn-agent-portal-gateway
```

**Look for**:
- Startup errors
- Port binding issues
- Connection to Consul failures
- Java exceptions
- "Application started" message

### Step 4: Check if Port 8081 is in Use
```bash
# Windows - Check what's using port 8081
netstat -ano | findstr :8081

# If something else is using it, you'll see the PID
# You can kill it or change the gateway port
```

### Step 5: Check Consul Status
```bash
# Check if Consul is running
podman ps | grep consul

# Check Consul health
curl http://localhost:8500/v1/status/leader

# View Consul UI
# Open browser: http://localhost:8500/ui
```

### Step 6: Restart Gateway Service
```bash
# Stop the gateway
podman stop mn-agent-portal-gateway

# Start it again
podman start mn-agent-portal-gateway

# Or restart
podman restart mn-agent-portal-gateway

# Watch logs during startup
podman logs -f mn-agent-portal-gateway
```

### Step 7: Check All Infrastructure Services
```bash
# Check Consul
curl http://localhost:8500/v1/status/leader

# Check Kafka (should return broker info)
echo "dump" | nc localhost 2181

# Check Zipkin
curl http://localhost:9411/health

# Check Elasticsearch
curl http://localhost:9200/_cluster/health
```

## Common Issues and Solutions

### Issue 1: Gateway Container Not Running
```bash
# Check why it stopped
podman logs mn-agent-portal-gateway

# Common causes:
# - Java application crash
# - Port already in use
# - Cannot connect to Consul
# - Out of memory
```

**Solution**:
```bash
# Restart the container
podman restart mn-agent-portal-gateway

# If it keeps crashing, check logs for specific error
podman logs --tail 100 mn-agent-portal-gateway
```

### Issue 2: Port 8081 Already in Use
```bash
# Find what's using the port
netstat -ano | findstr :8081

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or change gateway port in docker-compose.yml
# Add environment variable:
# environment:
#   SERVICE_PORT: 8082
```

### Issue 3: Consul Not Running
```bash
# Start Consul
podman start consul

# Wait a few seconds, then restart gateway
podman restart mn-agent-portal-gateway
```

### Issue 4: Network Mode Issues
The docker-compose uses `network_mode: host` which might have issues on Windows.

**Solution**: Modify docker-compose.yml to use bridge network:
```yaml
# Instead of network_mode: host, use:
services:
  consul:
    image: consul
    container_name: consul
    ports:
      - "8500:8500"
  
  mn-agent-portal-gateway:
    build: ./agent-portal-gateway
    image: mn-agent-portal-gateway
    container_name: mn-agent-portal-gateway
    ports:
      - "8081:8081"
    environment:
      - SERVICE_PORT=8081
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
```

### Issue 5: Services Not Registered with Consul
```bash
# Check registered services
curl http://localhost:8500/v1/catalog/services

# If empty or missing services, restart them
podman restart mn-policy-service
podman restart mn-auth-service
# etc.
```

## Complete Restart Procedure

If nothing works, try a complete restart:

```bash
# 1. Stop all containers
podman stop $(podman ps -aq)

# 2. Remove all containers (optional - will lose data)
podman rm $(podman ps -aq)

# 3. Start infrastructure services first
cd /path/to/micronaut-microservices-poc

# Start Consul first
podman-compose up -d consul

# Wait 10 seconds
timeout /t 10

# Start other infrastructure
podman-compose up -d zipkin kafka elasticsearch mongo jsreport

# Wait 20 seconds for infrastructure to be ready
timeout /t 20

# Start microservices
podman-compose up -d mn-auth-service
podman-compose up -d mn-product-service
podman-compose up -d mn-pricing-service
podman-compose up -d mn-policy-service
podman-compose up -d mn-payment-service
podman-compose up -d mn-dashboard-service
podman-compose up -d mn-documents-service
podman-compose up -d mn-policy-search-service
podman-compose up -d mn-chat-service

# Wait 30 seconds for services to register
timeout /t 30

# Finally start gateway
podman-compose up -d mn-agent-portal-gateway

# Wait 10 seconds
timeout /t 10

# Test
curl http://localhost:8081/health
```

## Verification Commands

After restart, verify everything:

```bash
# 1. Check all containers are running
podman ps

# 2. Check Consul
curl http://localhost:8500/v1/status/leader

# 3. Check registered services
curl http://localhost:8500/v1/catalog/services

# 4. Check gateway health
curl http://localhost:8081/health

# 5. Check gateway logs
podman logs --tail 20 mn-agent-portal-gateway
```

## Alternative: Use Docker Compose Logs

```bash
# View all logs
podman-compose logs

# View specific service logs
podman-compose logs mn-agent-portal-gateway

# Follow logs
podman-compose logs -f mn-agent-portal-gateway
```

## Check Application Properties

The gateway might be configured differently. Check the actual configuration:

```bash
# Enter the container
podman exec -it mn-agent-portal-gateway sh

# Check if application.yml exists
cat /app/resources/application.yml

# Check environment variables
env | grep SERVICE_PORT
env | grep CONSUL

# Exit container
exit
```

## Windows-Specific Issues

### Issue: Podman Desktop on Windows
Podman on Windows uses WSL2 or a VM. Network connectivity can be tricky.

**Solutions**:
1. **Use localhost instead of 127.0.0.1**
2. **Check Podman machine status**:
   ```bash
   podman machine list
   podman machine inspect
   ```

3. **Restart Podman machine**:
   ```bash
   podman machine stop
   podman machine start
   ```

4. **Check port forwarding**:
   ```bash
   # In Podman Desktop, check Settings > Resources > Port Forwarding
   ```

## Quick Diagnostic Script

Create a file `diagnose.bat`:
```batch
@echo off
echo === Checking Podman Containers ===
podman ps
echo.

echo === Checking Gateway Container ===
podman ps -a | findstr gateway
echo.

echo === Checking Port 8081 ===
netstat -ano | findstr :8081
echo.

echo === Checking Consul ===
curl -s http://localhost:8500/v1/status/leader
echo.

echo === Checking Gateway Logs (last 20 lines) ===
podman logs --tail 20 mn-agent-portal-gateway
echo.

echo === Testing Gateway Health ===
curl -v http://localhost:8081/health
```

Run it:
```bash
diagnose.bat
```

## Next Steps

1. Run the diagnostic commands above
2. Share the output of:
   - `podman ps`
   - `podman logs --tail 50 mn-agent-portal-gateway`
   - `curl -v http://localhost:8500/v1/status/leader`

This will help identify the exact issue.