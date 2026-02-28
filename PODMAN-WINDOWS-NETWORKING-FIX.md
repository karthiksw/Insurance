# Podman Windows Networking Issue - SOLUTION

## Your Situation
✅ Gateway container is **RUNNING**
✅ Logs show: `Server Running: http://localhost:8081`
❌ But `curl http://localhost:8081/health` fails with "Connection was aborted"

## Root Cause
The issue is **Podman networking on Windows**. The container is running inside a Podman VM/WSL2, and `localhost` inside the container is NOT the same as `localhost` on your Windows host.

The docker-compose.yml uses `network_mode: host` which doesn't work properly on Windows.

## SOLUTION 1: Find the Container's IP Address (Quick Fix)

### Step 1: Get the Gateway Container IP
```bash
podman inspect mn-agent-portal-gateway | findstr IPAddress
```

Or more specifically:
```bash
podman inspect -f "{{.NetworkSettings.IPAddress}}" mn-agent-portal-gateway
```

### Step 2: Use the Container IP
```bash
# Replace <CONTAINER_IP> with the IP from step 1
curl http://<CONTAINER_IP>:8081/health
```

Example:
```bash
# If IP is 10.88.0.5
curl http://10.88.0.5:8081/health
```

## SOLUTION 2: Fix Port Mapping (Recommended)

The docker-compose.yml uses `network_mode: host` which doesn't work on Windows. You need to use proper port mapping.

### Step 1: Stop All Services
```bash
podman-compose down
```

### Step 2: Modify docker-compose.yml

Create a new file `docker-compose-windows.yml`:

```yaml
version: '2'

services:
  jsreport:
    image: jsreport/jsreport
    container_name: jsreport
    hostname: jsreport
    ports:
      - 5488:5488
  
  consul:
    image: consul
    container_name: consul
    ports:
      - 8500:8500
    command: agent -server -ui -bootstrap-expect=1 -client=0.0.0.0
  
  zipkin:
    image: openzipkin/zipkin
    container_name: zipkin
    ports:
      - 9411:9411
  
  mongo:
    image: mongo
    container_name: mongo
    ports:
      - 27017:27017
  
  kafkaserver:
    image: "spotify/kafka:latest"
    container_name: kafka
    hostname: kafka
    ports:
      - 2181:2181
      - 9092:9092
    environment:
      ADVERTISED_HOST: kafka
      ADVERTISED_PORT: 9092
  
  kafka_manager:
    image: "mzagar/kafka-manager-docker:1.3.3.4"
    container_name: kafkamanager
    ports:
      - 9000:9000
    environment:
      ZK_HOSTS: "kafka:2181"
    depends_on:
      - kafkaserver
  
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:6.4.2
    container_name: elasticsearch
    environment:
      - cluster.name=docker-cluster
      - bootstrap.memory_lock=true
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
      - discovery.type=single-node
    ulimits:
      memlock:
        soft: -1
        hard: -1
    ports:
      - 9200:9200
  
  mn-documents-service:
    build: ./documents-service
    image: mn-documents-service
    container_name: mn-documents-service
    environment:
      - SERVICE_PORT=8085
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
      - mongo
      - jsreport
  
  mn-policy-service:
    build: ./policy-service
    image: mn-policy-service
    container_name: mn-policy-service
    environment:
      - SERVICE_PORT=8082
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
  
  mn-policy-search-service:
    build: ./policy-search-service
    image: mn-policy-search-service
    container_name: mn-policy-search-service
    environment:
      - SERVICE_PORT=8086
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
      - elasticsearch
  
  mn-pricing-service:
    build: ./pricing-service
    image: mn-pricing-service
    container_name: mn-pricing-service
    environment:
      - SERVICE_PORT=8088
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
  
  mn-payment-service:
    build: ./payment-service
    image: mn-payment-service
    container_name: mn-payment-service
    environment:
      - SERVICE_PORT=8083
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
  
  mn-product-service:
    build: ./product-service
    image: mn-product-service
    container_name: mn-product-service
    environment:
      - SERVICE_PORT=8087
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
  
  mn-auth-service:
    build: ./auth-service
    image: mn-auth-service
    container_name: mn-auth-service
    environment:
      - SERVICE_PORT=8089
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - zipkin
  
  mn-chat-service:
    build: ./chat-service
    image: mn-chat-service
    container_name: mn-chat-service
    environment:
      - SERVICE_PORT=8090
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
      - mongo
  
  mn-dashboard-service:
    build: ./dashboard-service
    image: mn-dashboard-service
    container_name: mn-dashboard-service
    environment:
      - SERVICE_PORT=8084
      - CONSUL_HOST=consul
      - CONSUL_PORT=8500
      - KAFKA_HOST=kafka
      - KAFKA_PORT=9092
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - kafka
      - zipkin
      - elasticsearch
  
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
      - ZIPKIN_HOST=zipkin
      - ZIPKIN_PORT=9411
    depends_on:
      - consul
      - zipkin
      - mn-auth-service
      - mn-policy-service
      - mn-product-service
      - mn-pricing-service
      - mn-payment-service
      - mn-dashboard-service
      - mn-documents-service
      - mn-policy-search-service
      - mn-chat-service
  
  mn-web-vue:
    build: ./web-vue
    image: mn-web-vue
    container_name: mn-web-vue
    ports:
      - "8080:8080"
    depends_on:
      - mn-agent-portal-gateway
```

### Step 3: Start with New Configuration
```bash
podman-compose -f docker-compose-windows.yml up -d
```

### Step 4: Wait for Services to Start
```bash
# Wait 60 seconds for all services to start and register
timeout /t 60

# Check services
podman ps
```

### Step 5: Test
```bash
curl http://localhost:8081/health
```

## SOLUTION 3: Use Podman Machine IP (Alternative)

### Step 1: Get Podman Machine IP
```bash
podman machine inspect | findstr IPAddress
```

### Step 2: Test with Machine IP
```bash
# Replace <MACHINE_IP> with the IP from step 1
curl http://<MACHINE_IP>:8081/health
```

## SOLUTION 4: Port Forwarding (Quick Workaround)

If you don't want to recreate everything:

### Step 1: Find Container IP
```bash
podman inspect -f "{{.NetworkSettings.IPAddress}}" mn-agent-portal-gateway
```

### Step 2: Create Port Forward
```bash
# In PowerShell as Administrator
netsh interface portproxy add v4tov4 listenport=8081 listenaddress=0.0.0.0 connectport=8081 connectaddress=<CONTAINER_IP>
```

### Step 3: Test
```bash
curl http://localhost:8081/health
```

### Step 4: Remove Port Forward (when done)
```bash
netsh interface portproxy delete v4tov4 listenport=8081 listenaddress=0.0.0.0
```

## SOLUTION 5: Use Podman Desktop Port Mapping

1. Open **Podman Desktop**
2. Go to **Containers**
3. Find **mn-agent-portal-gateway**
4. Click on it
5. Go to **Inspect** tab
6. Look for **NetworkSettings** → **Ports**
7. If port 8081 is not mapped, you need to recreate the container with port mapping

## Testing After Fix

Once you've applied one of the solutions:

```bash
# Test health endpoint
curl http://localhost:8081/health

# Test Consul
curl http://localhost:8500/v1/catalog/services

# Login to get token
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin\"}"

# Test with token
TOKEN="<your-token-here>"
curl -X GET http://localhost:8081/products \
  -H "Authorization: Bearer $TOKEN"
```

## Recommended Approach

**For Windows with Podman Desktop:**

1. Use **SOLUTION 2** (docker-compose-windows.yml) - This is the cleanest approach
2. Or use **SOLUTION 1** (Container IP) - Quick test without changes

**Why network_mode: host doesn't work on Windows:**
- `network_mode: host` is a Linux-only feature
- On Windows, Podman runs in WSL2/VM, so "host" network is the VM's network, not Windows
- You need explicit port mapping with `-p` or `ports:` in docker-compose

## Verification

After applying the fix, verify everything works:

```bash
# 1. Gateway health
curl http://localhost:8081/health

# 2. Consul UI (in browser)
http://localhost:8500/ui

# 3. Check registered services
curl http://localhost:8500/v1/catalog/services

# 4. Zipkin UI (in browser)
http://localhost:9411

# 5. Web Vue frontend (in browser)
http://localhost:8080
```

## Summary

Your gateway IS running correctly inside the container. The issue is **networking between Windows host and Podman containers**. Use one of the solutions above to fix the port mapping, and you'll be able to access the services from Windows.