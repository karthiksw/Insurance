# Spring Boot Microservices - Podman Deployment Guide

## Overview

This guide explains how to deploy the migrated Spring Boot microservices using Podman Desktop on Windows. The deployment is split into two parts:
1. **Infrastructure Services** (MongoDB, Kafka, Elasticsearch, etc.)
2. **Spring Boot Microservices** (10 business services)

## Prerequisites

### Required Software
- ✅ **Podman Desktop** (installed on Windows)
- ✅ **podman-compose** (Python package)
- ✅ **Java 17+** (for building services)
- ✅ **Maven 3.8+** (for building services)

### Install podman-compose
```powershell
# Install Python if not already installed
# Then install podman-compose
pip install podman-compose
```

### Verify Installation
```powershell
podman --version
podman-compose --version
```

## Architecture

### Infrastructure Services (Port Mapping)
| Service | Container Name | Port | Purpose |
|---------|---------------|------|---------|
| MongoDB | mongo | 27017 | Database |
| Kafka | kafka | 9092, 2181 | Message Broker |
| Kafka Manager | kafkamanager | 9000 | Kafka UI |
| Elasticsearch | elasticsearch | 9200 | Search Engine |
| Zipkin | zipkin | 9411 | Distributed Tracing |
| JSReport | jsreport | 5488 | PDF Generation |

### Spring Boot Microservices (Port Mapping)
| Service | Container Name | Port | Status |
|---------|---------------|------|--------|
| Product Service | springboot-product-service | 8080 | ✅ Migrated |
| Pricing Service | springboot-pricing-service | 8082 | ✅ Migrated |
| Auth Service | springboot-auth-service | 8083 | ✅ Migrated |
| Policy Service | springboot-policy-service | 8084 | ✅ Migrated |
| Payment Service | springboot-payment-service | 8085 | ✅ Migrated |
| Documents Service | springboot-documents-service | 8086 | ✅ Migrated |
| Chat Service | springboot-chat-service | 8087 | ✅ Migrated |
| Policy Search Service | springboot-policy-search-service | 8088 | ✅ Migrated |
| Dashboard Service | springboot-dashboard-service | 8089 | ✅ Migrated |
| Agent Portal Gateway | springboot-agent-portal-gateway | 8070 | ✅ Migrated |
| Web UI (Vue) | springboot-web-vue | 8081 | Frontend |

## Deployment Options

### Option 1: Quick Start (All-in-One)
Deploy everything with a single command:

```powershell
# From project root
podman-compose -f docker-compose-springboot.yml up -d --build
```

### Option 2: Separate Infrastructure and Services (Recommended)
Deploy infrastructure first, then services:

#### Step 1: Start Infrastructure
```powershell
# Navigate to scripts directory
cd scripts

# Windows PowerShell
.\podman-springboot-infra-up.ps1

# Or using podman-compose directly
podman-compose -f springboot-infra.yml up -d
```

**Wait 30-60 seconds** for infrastructure to be ready.

#### Step 2: Build Spring Boot Services
```powershell
# From project root
mvn clean package -DskipTests

# This creates JAR files in each service's target/ directory
```

#### Step 3: Start Spring Boot Services
```powershell
# Navigate to scripts directory
cd scripts

# Windows PowerShell
.\podman-springboot-app-up.ps1

# Or using podman-compose directly
podman-compose -f springboot-app.yml up -d --build
```

**Wait 1-2 minutes** for all services to start.

## Verification

### Check Infrastructure Status
```powershell
podman ps --filter "name=mongo" --filter "name=kafka" --filter "name=elasticsearch"
```

### Check Microservices Status
```powershell
podman ps --filter "name=springboot-"
```

### Health Checks
Each Spring Boot service exposes health endpoints:

```powershell
# Product Service
curl http://localhost:8080/actuator/health

# Pricing Service
curl http://localhost:8082/actuator/health

# Auth Service
curl http://localhost:8083/actuator/health

# Policy Service
curl http://localhost:8084/actuator/health

# Payment Service
curl http://localhost:8085/actuator/health

# Documents Service
curl http://localhost:8086/actuator/health

# Chat Service
curl http://localhost:8087/actuator/health

# Policy Search Service
curl http://localhost:8088/actuator/health

# Dashboard Service
curl http://localhost:8089/actuator/health

# Agent Portal Gateway
curl http://localhost:8070/actuator/health
```

### Access Web UI
```
http://localhost:8081
```

### Access Monitoring Tools
- **Zipkin (Tracing)**: http://localhost:9411
- **Kafka Manager**: http://localhost:9000
- **Elasticsearch**: http://localhost:9200

## Service Management

### View Logs

#### All Services
```powershell
# Infrastructure logs
podman-compose -f scripts/springboot-infra.yml logs -f

# Microservices logs
podman-compose -f scripts/springboot-app.yml logs -f
```

#### Specific Service
```powershell
# Example: Product Service logs
podman-compose -f scripts/springboot-app.yml logs -f product-service

# Example: MongoDB logs
podman-compose -f scripts/springboot-infra.yml logs -f mongo
```

### Restart Services

#### Restart All Microservices
```powershell
podman-compose -f scripts/springboot-app.yml restart
```

#### Restart Specific Service
```powershell
podman-compose -f scripts/springboot-app.yml restart product-service
```

### Stop Services

#### Stop All Services
```powershell
# Windows PowerShell
cd scripts
.\podman-springboot-down.ps1

# Or manually
podman-compose -f scripts/springboot-app.yml down
podman-compose -f scripts/springboot-infra.yml down
```

#### Stop Only Microservices (Keep Infrastructure Running)
```powershell
podman-compose -f scripts/springboot-app.yml down
```

### Scale Services
```powershell
# Scale product-service to 3 instances
podman-compose -f scripts/springboot-app.yml up -d --scale product-service=3
```

## Troubleshooting

### Issue 1: Services Not Starting
**Symptom**: Containers exit immediately after starting

**Solution**:
```powershell
# Check logs for errors
podman logs springboot-product-service

# Common causes:
# 1. Infrastructure not ready (wait 30-60 seconds)
# 2. Port already in use
# 3. JAR file not built (run mvn clean package)
```

### Issue 2: Cannot Connect to MongoDB
**Symptom**: Services fail with MongoDB connection errors

**Solution**:
```powershell
# Verify MongoDB is running
podman ps | findstr mongo

# Check MongoDB logs
podman logs mongo

# Restart MongoDB
podman restart mongo
```

### Issue 3: Kafka Connection Issues
**Symptom**: Services fail with Kafka connection errors

**Solution**:
```powershell
# Verify Kafka is running
podman ps | findstr kafka

# Check Kafka logs
podman logs kafka

# Restart Kafka
podman restart kafka
```

### Issue 4: Port Already in Use
**Symptom**: Error binding to port

**Solution**:
```powershell
# Find process using the port (example: 8080)
netstat -ano | findstr :8080

# Kill the process
taskkill /PID <process_id> /F

# Or change the port in docker-compose file
```

### Issue 5: Out of Memory
**Symptom**: Services crash with OOM errors

**Solution**:
```powershell
# Increase Podman VM memory in Podman Desktop settings
# Or reduce Java heap size in docker-compose environment:
# JAVA_OPTS: "-Xmx512m -Xms256m"
```

### Issue 6: Network Issues
**Symptom**: Services cannot communicate with each other

**Solution**:
```powershell
# Verify network exists
podman network ls

# Recreate network
podman network rm microservices-network
podman network create microservices-network

# Restart services
podman-compose -f scripts/springboot-app.yml down
podman-compose -f scripts/springboot-app.yml up -d
```

## Data Persistence

### Volumes
The deployment uses named volumes for data persistence:
- `mongo-data`: MongoDB data
- `elasticsearch-data`: Elasticsearch indices

### Backup Data
```powershell
# Backup MongoDB
podman exec mongo mongodump --out /backup
podman cp mongo:/backup ./mongodb-backup

# Backup Elasticsearch
curl -X PUT "localhost:9200/_snapshot/my_backup" -H 'Content-Type: application/json' -d'
{
  "type": "fs",
  "settings": {
    "location": "/backup"
  }
}'
```

### Remove All Data (Clean Start)
```powershell
# WARNING: This deletes all data!
podman-compose -f scripts/springboot-app.yml down
podman-compose -f scripts/springboot-infra.yml down
podman volume rm mongo-data elasticsearch-data
```

## Performance Tuning

### Java Heap Size
Adjust in [`docker-compose-springboot.yml`](docker-compose-springboot.yml) or [`scripts/springboot-app.yml`](scripts/springboot-app.yml):

```yaml
environment:
  - JAVA_OPTS=-Xmx1g -Xms512m
```

### Container Resources
```yaml
deploy:
  resources:
    limits:
      cpus: '2'
      memory: 2G
    reservations:
      cpus: '1'
      memory: 1G
```

## Migration from Micronaut

### Key Differences

| Aspect | Micronaut | Spring Boot |
|--------|-----------|-------------|
| Container Prefix | `mn-` | `springboot-` |
| Network Mode | `host` | `bridge` with port mapping |
| JAR Type | Thin JAR | Fat JAR |
| Startup Time | ~2-3 seconds | ~10-15 seconds |
| Memory Usage | ~50-100 MB | ~200-300 MB |

### Coexistence
You can run both Micronaut and Spring Boot services simultaneously by:
1. Using different container names
2. Using different ports
3. Using different networks

## Quick Reference

### Start Everything
```powershell
cd scripts
.\podman-springboot-infra-up.ps1
# Wait 30 seconds
.\podman-springboot-app-up.ps1
```

### Stop Everything
```powershell
cd scripts
.\podman-springboot-down.ps1
```

### View All Containers
```powershell
podman ps -a
```

### View All Networks
```powershell
podman network ls
```

### View All Volumes
```powershell
podman volume ls
```

### Clean Everything (Nuclear Option)
```powershell
# WARNING: Removes all containers, networks, and volumes!
podman system prune -a --volumes
```

## Next Steps

1. ✅ **Deploy Infrastructure** - Start MongoDB, Kafka, etc.
2. ✅ **Build Services** - Run `mvn clean package`
3. ✅ **Deploy Services** - Start all 10 microservices
4. ✅ **Verify Health** - Check `/actuator/health` endpoints
5. ✅ **Access UI** - Open http://localhost:8081
6. ✅ **Monitor** - Use Zipkin (http://localhost:9411)

## Support

For issues or questions:
1. Check logs: `podman logs <container-name>`
2. Check health: `curl http://localhost:<port>/actuator/health`
3. Review troubleshooting section above
4. Check Spring Boot documentation

## Files Reference

- [`docker-compose-springboot.yml`](docker-compose-springboot.yml) - All-in-one deployment
- [`scripts/springboot-infra.yml`](scripts/springboot-infra.yml) - Infrastructure only
- [`scripts/springboot-app.yml`](scripts/springboot-app.yml) - Microservices only
- [`scripts/podman-springboot-infra-up.ps1`](scripts/podman-springboot-infra-up.ps1) - Start infrastructure (Windows)
- [`scripts/podman-springboot-app-up.ps1`](scripts/podman-springboot-app-up.ps1) - Start services (Windows)
- [`scripts/podman-springboot-down.ps1`](scripts/podman-springboot-down.ps1) - Stop all (Windows)
- [`scripts/podman-springboot-infra-up.sh`](scripts/podman-springboot-infra-up.sh) - Start infrastructure (Linux/Mac)
- [`scripts/podman-springboot-app-up.sh`](scripts/podman-springboot-app-up.sh) - Start services (Linux/Mac)
- [`scripts/podman-springboot-down.sh`](scripts/podman-springboot-down.sh) - Stop all (Linux/Mac)