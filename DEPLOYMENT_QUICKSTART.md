# Spring Boot Deployment - Quick Start Guide

## 🚀 Quick Start (4 Steps)

### Step 0: Clean Up Old Containers (First Time Only)
```powershell
cd scripts
.\podman-cleanup-old.ps1
```

This removes any old Micronaut containers or previous deployment attempts.

### Step 1: Build Services
```powershell
# From project root
mvn clean package -DskipTests
```

### Step 2: Start Infrastructure
```powershell
cd scripts
.\podman-springboot-infra-up.ps1
```
**Wait 30 seconds** for MongoDB, Kafka, and Elasticsearch to be ready.

### Step 3: Start Microservices
```powershell
.\podman-springboot-app-up.ps1
```
**Wait 1-2 minutes** for all services to start.

## ✅ Verify Deployment

### Check All Services
```powershell
podman ps
```

### Test Health Endpoints
```powershell
# Product Service
curl http://localhost:8080/actuator/health

# Gateway
curl http://localhost:8070/actuator/health
```

### Access Web UI
```
http://localhost:8081
```

## 📊 Service URLs

| Service | URL | Health Check |
|---------|-----|--------------|
| Product Service | http://localhost:8080 | http://localhost:8080/actuator/health |
| Pricing Service | http://localhost:8082 | http://localhost:8082/actuator/health |
| Auth Service | http://localhost:8083 | http://localhost:8083/actuator/health |
| Policy Service | http://localhost:8084 | http://localhost:8084/actuator/health |
| Payment Service | http://localhost:8085 | http://localhost:8085/actuator/health |
| Documents Service | http://localhost:8086 | http://localhost:8086/actuator/health |
| Chat Service | http://localhost:8087 | http://localhost:8087/actuator/health |
| Policy Search | http://localhost:8088 | http://localhost:8088/actuator/health |
| Dashboard Service | http://localhost:8089 | http://localhost:8089/actuator/health |
| **Gateway** | **http://localhost:8070** | http://localhost:8070/actuator/health |
| **Web UI** | **http://localhost:8081** | - |

## 🛠️ Management

### View Logs
```powershell
# All services
podman-compose -f scripts/springboot-app.yml logs -f

# Specific service
podman-compose -f scripts/springboot-app.yml logs -f product-service
```

### Restart Service
```powershell
podman-compose -f scripts/springboot-app.yml restart product-service
```

### Stop Everything
```powershell
cd scripts
.\podman-springboot-down.ps1
```

## 🔍 Monitoring

- **Zipkin (Tracing)**: http://localhost:9411
- **Kafka Manager**: http://localhost:9000
- **Elasticsearch**: http://localhost:9200

## 📚 Full Documentation

For detailed information, see:
- [`SPRINGBOOT_PODMAN_DEPLOYMENT_GUIDE.md`](SPRINGBOOT_PODMAN_DEPLOYMENT_GUIDE.md) - Complete deployment guide
- [`docker-compose-springboot.yml`](docker-compose-springboot.yml) - All-in-one configuration
- [`scripts/springboot-infra.yml`](scripts/springboot-infra.yml) - Infrastructure configuration
- [`scripts/springboot-app.yml`](scripts/springboot-app.yml) - Microservices configuration

## ⚠️ Troubleshooting

### Services Not Starting?
```powershell
# Check logs
podman logs springboot-product-service

# Verify infrastructure is running
podman ps | findstr mongo
```

### Port Already in Use?
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process
taskkill /PID <process_id> /F
```

### Need Clean Start?
```powershell
# Stop everything
cd scripts
.\podman-springboot-down.ps1

# Remove volumes (deletes all data!)
podman volume rm mongo-data elasticsearch-data

# Start fresh
.\podman-springboot-infra-up.ps1
# Wait 30 seconds
.\podman-springboot-app-up.ps1
```

## 🎯 Next Steps

1. ✅ Deploy services (you're here!)
2. 🧪 Test endpoints with Postman/curl
3. 📊 Monitor with Zipkin
4. 🔧 Configure for production
5. 📈 Scale services as needed

## 💡 Tips

- **First time?** Infrastructure takes 30-60 seconds to be ready
- **Services slow?** They're Spring Boot - expect 10-15 second startup
- **Need help?** Check logs with `podman logs <container-name>`
- **Production?** Review security settings in compose files

---

**Migration Status**: ✅ All 10 services migrated from Micronaut to Spring Boot

For migration details, see [`COMPLETE_MIGRATION_STATUS.md`](COMPLETE_MIGRATION_STATUS.md)