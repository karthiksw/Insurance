# Podman Deployment Guide for Spring Boot Services

## Overview

This guide provides instructions for rebuilding and redeploying Spring Boot microservices using Podman Desktop on Windows with Git Bash.

## Prerequisites

- **Podman Desktop** installed on Windows
- **Git Bash (MINGW64)** for running shell scripts
- **Maven** installed and in PATH
- **curl** available in Git Bash (usually pre-installed)
- **podman-compose** installed: `pip install podman-compose`

## Infrastructure Services

The following infrastructure services should be running:
- MongoDB (port 27017)
- Kafka (port 9092)
- Elasticsearch (port 9200)
- Zipkin (port 9411)
- JSReport (port 5488)

Start infrastructure with:
```bash
./scripts/podman-springboot-infra-up.sh
```

## Spring Boot Microservices

The system includes 10 microservices:

| Service | Port | Description |
|---------|------|-------------|
| product-service | 8080 | Product catalog management |
| pricing-service | 8082 | Price calculation engine |
| auth-service | 8083 | Authentication & JWT |
| policy-service | 8084 | Core policy management |
| payment-service | 8085 | Payment processing |
| documents-service | 8086 | Document generation |
| chat-service | 8087 | Chat functionality |
| policy-search-service | 8088 | Policy search with Elasticsearch |
| dashboard-service | 8089 | Analytics & reporting |
| agent-portal-gateway | 8070 | API Gateway |
| web-vue | 8081 | Vue.js frontend |

## Deployment Scripts

### 1. Full Rebuild and Redeploy

**Script:** `scripts/podman-springboot-rebuild.sh`

This script performs a complete rebuild and redeployment:

```bash
cd /c/Lab/AgenticAI/InsuranceSalesSystem
./scripts/podman-springboot-rebuild.sh
```

**Steps performed:**
1. Stops all running Spring Boot services
2. Removes existing containers
3. Builds all Maven projects (`mvn clean package -DskipTests -T 4`)
4. Rebuilds Docker images with `--no-cache`
5. Starts all services
6. Waits 60 seconds for startup
7. Performs health checks on all services

**Estimated time:** 10-15 minutes (depending on system performance)

### 2. Health Check Only

**Script:** `scripts/check-health.sh`

Quick health check of all services:

```bash
./scripts/check-health.sh
```

This will check all 10 services and report their health status.

### 3. Manual Health Check

For individual service health check in Git Bash:

```bash
# Correct syntax for Git Bash (single %)
curl -s -o /dev/null -w "Policy Service (8084): HTTP %{http_code}\n" http://localhost:8084/actuator/health

# Expected output for healthy service:
# Policy Service (8084): HTTP 200
```

**Common HTTP codes:**
- `200` - Service is healthy
- `503` - Service unavailable (starting up or unhealthy)
- `000` - Service not responding (not running)

### 4. Stop All Services

```bash
podman-compose -f docker-compose-springboot.yml down
```

Or use the provided script:
```bash
./scripts/podman-springboot-down.sh
```

## Troubleshooting

### Service Not Starting

1. **Check logs:**
   ```bash
   podman-compose -f docker-compose-springboot.yml logs -f policy-service
   ```

2. **Check container status:**
   ```bash
   podman ps -a | grep springboot
   ```

3. **Restart specific service:**
   ```bash
   podman-compose -f docker-compose-springboot.yml restart policy-service
   ```

### Build Failures

1. **Clean Maven cache:**
   ```bash
   mvn clean
   rm -rf ~/.m2/repository
   ```

2. **Rebuild specific service:**
   ```bash
   cd policy-service
   mvn clean package -DskipTests
   cd ..
   podman-compose -f docker-compose-springboot.yml build policy-service
   podman-compose -f docker-compose-springboot.yml up -d policy-service
   ```

### Port Conflicts

If ports are already in use:

1. **Check what's using the port:**
   ```bash
   netstat -ano | findstr :8084
   ```

2. **Stop conflicting process or change port in docker-compose-springboot.yml**

### Memory Issues

If services crash due to memory:

1. **Increase Podman memory limit in Podman Desktop settings**
2. **Reduce parallel Maven builds:** Change `-T 4` to `-T 2` in rebuild script
3. **Start services in batches instead of all at once**

## Service Dependencies

Services have the following startup dependencies:

```
Infrastructure (Mongo, Kafka, Elasticsearch, Zipkin, JSReport)
    ↓
Core Services (product, pricing, auth, policy, payment, documents, chat, policy-search, dashboard)
    ↓
Gateway (agent-portal-gateway)
    ↓
Frontend (web-vue)
```

## Verification Steps

After deployment, verify each service:

1. **Health endpoints:**
   ```bash
   curl http://localhost:8080/actuator/health  # Product Service
   curl http://localhost:8084/actuator/health  # Policy Service
   # ... etc for all services
   ```

2. **Service endpoints:**
   ```bash
   curl http://localhost:8080/api/products     # Product Service
   curl http://localhost:8084/api/policies     # Policy Service
   ```

3. **Gateway:**
   ```bash
   curl http://localhost:8070/actuator/health  # Gateway
   ```

4. **Frontend:**
   Open browser: http://localhost:8081

## Quick Reference Commands

```bash
# Start infrastructure
./scripts/podman-springboot-infra-up.sh

# Full rebuild and redeploy
./scripts/podman-springboot-rebuild.sh

# Health check
./scripts/check-health.sh

# View all containers
podman ps -a

# View logs (follow mode)
podman-compose -f docker-compose-springboot.yml logs -f [service-name]

# Restart service
podman-compose -f docker-compose-springboot.yml restart [service-name]

# Stop all
podman-compose -f docker-compose-springboot.yml down

# Remove volumes (WARNING: deletes data)
podman volume rm mongo-data elasticsearch-data
```

## Git Bash vs CMD/PowerShell

**Important:** The curl syntax differs between shells:

**Git Bash (MINGW64):**
```bash
curl -s -o /dev/null -w "HTTP %{http_code}\n" http://localhost:8084/actuator/health
```

**Windows CMD:**
```cmd
curl -s -o nul -w "HTTP %%{http_code}\n" http://localhost:8084/actuator/health
```

**PowerShell:**
```powershell
Invoke-WebRequest -Uri http://localhost:8084/actuator/health -UseBasicParsing
```

## Performance Tips

1. **Use parallel Maven builds:** `-T 4` uses 4 threads
2. **Skip tests during rebuild:** `-DskipTests`
3. **Use Docker layer caching:** Remove `--no-cache` for faster rebuilds (but may cause issues)
4. **Increase Podman resources:** Configure in Podman Desktop settings
5. **Use SSD for better I/O performance**

## Monitoring

- **Zipkin UI:** http://localhost:9411 (distributed tracing)
- **Kafka Manager:** http://localhost:9000 (Kafka monitoring)
- **Elasticsearch:** http://localhost:9200 (search engine)
- **Actuator endpoints:** http://localhost:[port]/actuator

## Support

For issues or questions:
1. Check service logs: `podman-compose logs -f [service-name]`
2. Verify infrastructure is running
3. Check port availability
4. Review this guide's troubleshooting section

---

**Made with Bob**