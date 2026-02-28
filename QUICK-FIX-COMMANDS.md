# Quick Fix Commands for Podman Windows

## Issue: Container IP Not Showing

If `podman inspect -f "{{.NetworkSettings.IPAddress}}"` returns empty, it means the container is using `network_mode: host`, which doesn't provide a separate IP on Windows.

## Solution: Try These Commands in Order

### Option 1: Full Inspect (Find Network Info)
```bash
podman inspect mn-agent-portal-gateway
```

Look for the `NetworkSettings` section in the output. Copy the entire output if needed.

### Option 2: Check Network Mode
```bash
podman inspect mn-agent-portal-gateway | findstr -i "network"
```

### Option 3: List Container Networks
```bash
podman network ls
```

### Option 4: Check if Port is Actually Exposed
```bash
podman port mn-agent-portal-gateway
```

This should show if any ports are mapped. If it returns nothing, the port is NOT mapped to Windows host.

### Option 5: Try Accessing via Podman Machine
```bash
# Get into the Podman machine
podman machine ssh

# Inside the machine, try:
curl http://localhost:8081/health

# Exit the machine
exit
```

If this works, it confirms the service is running but not accessible from Windows.

## The Real Fix: Recreate with Port Mapping

Since `network_mode: host` doesn't work on Windows, you need to recreate the container with proper port mapping.

### Step 1: Stop and Remove Current Gateway
```bash
podman stop mn-agent-portal-gateway
podman rm mn-agent-portal-gateway
```

### Step 2: Recreate with Port Mapping

**Option A: Using docker-compose (if you have the file)**
```bash
# Edit docker-compose.yml and change the gateway section from:
# network_mode: host
# to:
# ports:
#   - "8081:8081"

# Then recreate
podman-compose up -d mn-agent-portal-gateway
```

**Option B: Manual Container Creation**
```bash
# Build the image if needed
cd agent-portal-gateway
podman build -t mn-agent-portal-gateway .
cd ..

# Run with port mapping
podman run -d \
  --name mn-agent-portal-gateway \
  -p 8081:8081 \
  -e SERVICE_PORT=8081 \
  -e CONSUL_HOST=consul \
  -e CONSUL_PORT=8500 \
  -e ZIPKIN_HOST=zipkin \
  -e ZIPKIN_PORT=9411 \
  mn-agent-portal-gateway
```

**Note**: The above manual command won't work if Consul is also using `network_mode: host`. You need to create a proper network.

### Step 3: Better Approach - Create a Network

```bash
# Create a network
podman network create microservices-net

# Stop all services
podman stop $(podman ps -q)

# Remove all containers (CAUTION: This will remove all containers)
podman rm $(podman ps -aq)

# Start Consul with network
podman run -d \
  --name consul \
  --network microservices-net \
  -p 8500:8500 \
  consul agent -server -ui -bootstrap-expect=1 -client=0.0.0.0

# Wait for Consul to start
timeout /t 10

# Start other infrastructure services
podman run -d --name zipkin --network microservices-net -p 9411:9411 openzipkin/zipkin
podman run -d --name mongo --network microservices-net -p 27017:27017 mongo
podman run -d --name elasticsearch --network microservices-net -p 9200:9200 -e "discovery.type=single-node" docker.elastic.co/elasticsearch/elasticsearch:6.4.2
podman run -d --name jsreport --network microservices-net -p 5488:5488 jsreport/jsreport

# Start Kafka
podman run -d \
  --name kafka \
  --network microservices-net \
  -p 2181:2181 \
  -p 9092:9092 \
  -e ADVERTISED_HOST=kafka \
  -e ADVERTISED_PORT=9092 \
  spotify/kafka:latest

# Wait for infrastructure
timeout /t 30

# Start Gateway with proper network
podman run -d \
  --name mn-agent-portal-gateway \
  --network microservices-net \
  -p 8081:8081 \
  -e SERVICE_PORT=8081 \
  -e CONSUL_HOST=consul \
  -e CONSUL_PORT=8500 \
  -e ZIPKIN_HOST=zipkin \
  -e ZIPKIN_PORT=9411 \
  mn-agent-portal-gateway

# Wait and test
timeout /t 15
curl http://localhost:8081/health
```

## Simplest Solution: Use Podman Desktop UI

1. Open **Podman Desktop**
2. Go to **Containers** tab
3. Find **mn-agent-portal-gateway**
4. Click the **⋮** (three dots) menu
5. Select **Stop**
6. Select **Delete**
7. Go to **Images** tab
8. Find **mn-agent-portal-gateway** image
9. Click **▶ Run** button
10. In the run dialog:
    - Add port mapping: `8081:8081`
    - Add environment variables:
      - `SERVICE_PORT=8081`
      - `CONSUL_HOST=consul`
      - `CONSUL_PORT=8500`
    - Click **Start Container**

## Test After Recreation

```bash
# Test health
curl http://localhost:8081/health

# If it works, test other endpoints
curl http://localhost:8500/v1/catalog/services
```

## Alternative: Access via Podman Machine SSH

If you just want to test quickly without recreating:

```bash
# SSH into Podman machine
podman machine ssh

# Inside the machine, test the service
curl http://localhost:8081/health

# If you need to test from Windows, you can use port forwarding
# Exit first
exit

# Then create SSH tunnel (in a separate terminal)
podman machine ssh -L 8081:localhost:8081

# Now in another terminal, test
curl http://localhost:8081/health
```

## Check Current Container Configuration

```bash
# See full container configuration
podman inspect mn-agent-portal-gateway > gateway-inspect.json

# Open gateway-inspect.json and look for:
# - HostConfig.NetworkMode (should NOT be "host" on Windows)
# - HostConfig.PortBindings (should have 8081/tcp mapping)
# - NetworkSettings.Ports (should show port mappings)
```

## Summary

The issue is that `network_mode: host` doesn't work on Windows. You need to:

1. **Recreate the container** with `-p 8081:8081` port mapping
2. **Or use Podman Desktop UI** to recreate with port mapping
3. **Or access via SSH tunnel** for quick testing

The easiest approach is using **Podman Desktop UI** to recreate the container with proper port mapping.