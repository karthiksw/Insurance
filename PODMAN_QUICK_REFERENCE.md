# Podman Quick Reference Guide

## Common Commands

### View Logs

**Correct syntax (service name without spaces):**
```bash
# Follow logs for a specific service
podman-compose -f docker-compose-springboot.yml logs -f policy-service

# View last 100 lines
podman-compose -f docker-compose-springboot.yml logs --tail=100 policy-service

# View logs for multiple services
podman-compose -f docker-compose-springboot.yml logs -f policy-service payment-service
```

### Service Names (use these exact names)

| Display Name | Service Name (for commands) |
|--------------|----------------------------|
| Product Service | `product-service` |
| Pricing Service | `pricing-service` |
| Auth Service | `auth-service` |
| Policy Service | `policy-service` |
| Payment Service | `payment-service` |
| Documents Service | `documents-service` |
| Chat Service | `chat-service` |
| Policy Search Service | `policy-search-service` |
| Dashboard Service | `dashboard-service` |
| Agent Portal Gateway | `agent-portal-gateway` |
| Web Vue | `web-vue` |

### Container Management

```bash
# List all containers
podman ps -a

# List only running Spring Boot services
podman ps --filter "name=springboot-"

# Stop a specific service
podman-compose -f docker-compose-springboot.yml stop policy-service

# Start a specific service
podman-compose -f docker-compose-springboot.yml start policy-service

# Restart a specific service
podman-compose -f docker-compose-springboot.yml restart policy-service

# Remove a specific container
podman-compose -f docker-compose-springboot.yml rm -f policy-service
```

### Health Checks

```bash
# Check all services (Git Bash)
./scripts/check-health.sh

# Check all services (Windows CMD)
scripts\check-health.bat

# Manual health check for specific service
curl http://localhost:8084/actuator/health

# Check with verbose output
curl -v http://localhost:8084/actuator/health
```

### Build and Deploy

```bash
# Full rebuild (Git Bash)
./scripts/podman-springboot-rebuild.sh

# Full rebuild (Windows CMD)
scripts\podman-springboot-rebuild.bat

# Rebuild specific service only
cd policy-service
mvn clean package -DskipTests
cd ..
podman-compose -f docker-compose-springboot.yml build policy-service
podman-compose -f docker-compose-springboot.yml up -d policy-service
```

### Infrastructure Services

```bash
# Start infrastructure
./scripts/podman-springboot-infra-up.sh

# Check infrastructure status
podman ps --filter "name=mongo"
podman ps --filter "name=kafka"
podman ps --filter "name=elasticsearch"
podman ps --filter "name=zipkin"
```

### Troubleshooting

```bash
# Check container status
podman ps -a | grep springboot

# Inspect container
podman inspect springboot-policy-service

# Execute command in container
podman exec -it springboot-policy-service /bin/sh

# View container resource usage
podman stats springboot-policy-service

# Check container logs (last 50 lines)
podman logs --tail=50 springboot-policy-service

# Follow container logs in real-time
podman logs -f springboot-policy-service
```

### Network and Ports

```bash
# List networks
podman network ls

# Inspect network
podman network inspect microservices-network

# Check port mappings
podman port springboot-policy-service

# Test connectivity between containers
podman exec springboot-policy-service curl http://product-service:8080/actuator/health
```

### Volume Management

```bash
# List volumes
podman volume ls

# Inspect volume
podman volume inspect mongo-data

# Remove volumes (WARNING: deletes data!)
podman volume rm mongo-data elasticsearch-data
```

### Complete Cleanup

```bash
# Stop all services
podman-compose -f docker-compose-springboot.yml down

# Stop and remove volumes
podman-compose -f docker-compose-springboot.yml down -v

# Remove all Spring Boot images
podman rmi $(podman images | grep springboot | awk '{print $3}')

# Prune unused resources
podman system prune -a
```

### Service URLs

| Service | URL | Health Check |
|---------|-----|--------------|
| Product Service | http://localhost:8080 | http://localhost:8080/actuator/health |
| Pricing Service | http://localhost:8082 | http://localhost:8082/actuator/health |
| Auth Service | http://localhost:8083 | http://localhost:8083/actuator/health |
| Policy Service | http://localhost:8084 | http://localhost:8084/actuator/health |
| Payment Service | http://localhost:8085 | http://localhost:8085/actuator/health |
| Documents Service | http://localhost:8086 | http://localhost:8086/actuator/health |
| Chat Service | http://localhost:8087 | http://localhost:8087/actuator/health |
| Policy Search Service | http://localhost:8088 | http://localhost:8088/actuator/health |
| Dashboard Service | http://localhost:8089 | http://localhost:8089/actuator/health |
| Agent Portal Gateway | http://localhost:8070 | http://localhost:8070/actuator/health |
| Web UI | http://localhost:8081 | N/A |

### Infrastructure URLs

| Service | URL |
|---------|-----|
| MongoDB | mongodb://localhost:27017 |
| Kafka | localhost:9092 |
| Kafka Manager | http://localhost:9000 |
| Elasticsearch | http://localhost:9200 |
| Zipkin | http://localhost:9411 |
| JSReport | http://localhost:5488 |

### PowerShell Specific

```powershell
# In PowerShell, use quotes for service names with hyphens
podman-compose -f docker-compose-springboot.yml logs -f "policy-service"

# Or use backtick for line continuation
podman-compose -f docker-compose-springboot.yml `
    logs -f policy-service
```

### Git Bash Specific

```bash
# In Git Bash, paths use forward slashes
./scripts/check-health.sh

# Or use Windows-style paths
scripts/check-health.sh
```

## Common Issues

### Issue: "missing services [Service,Policy]"
**Cause:** Service name has spaces  
**Solution:** Use `policy-service` instead of `Policy Service`

### Issue: "curl: command not found"
**Cause:** curl not in PATH  
**Solution:** Install curl or use full path: `C:\Windows\System32\curl.exe`

### Issue: "podman-compose: command not found"
**Cause:** podman-compose not installed  
**Solution:** `pip install podman-compose`

### Issue: Service won't start
**Cause:** Port already in use  
**Solution:** Check with `netstat -ano | findstr :8084` and kill process

### Issue: Out of memory
**Cause:** Too many services running  
**Solution:** Increase Podman memory in Podman Desktop settings

---

**Made with Bob**