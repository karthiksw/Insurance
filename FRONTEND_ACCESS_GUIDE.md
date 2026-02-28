# Frontend Access Guide - Insurance Sales System

## Current Status Analysis

### ✅ Running Services
- **Frontend (Vue.js)**: `springboot-web-vue` - Port 8081 mapped
- **Gateway**: `springboot-agent-portal-gateway` - Port 8070 (unhealthy)
- **Policy Service**: Port 8084
- **Pricing Service**: Port 8080
- **Eureka Server**: Port 8761
- **Kafka**: Ports 2181, 9092
- **MongoDB**: Port 27017
- **Zipkin**: Port 9411

### ❌ Critical Issue: Auth Service Not Running

The frontend container is **failing to start** because:
```
nginx: [emerg] host not found in upstream "auth-service" in /etc/nginx/conf.d/default.conf:19
```

**Root Cause**: The `springboot-auth-service` container is **NOT running** (status: Exited 143), but the frontend's nginx configuration requires it.

## Problem Explanation

### Frontend Architecture
The Vue.js frontend uses **nginx as a reverse proxy** with these routes:
- `/api/*` → proxies to `agent-portal-gateway:8070`
- `/login` → proxies to `auth-service:8083`
- `/` → serves static Vue.js files

### Current Configuration
From [`web-vue/nginx-app.conf`](web-vue/nginx-app.conf:1):
```nginx
location /login {
    proxy_pass $AUTH_URL;  # Points to http://auth-service:8083
}
```

The entrypoint script ([`web-vue/entrypoint.sh`](web-vue/entrypoint.sh:3)) substitutes environment variables:
```bash
envsubst < /etc/nginx/conf.d/default.tmpl '${GATEWAY_URL},${AUTH_URL}' > /etc/nginx/conf.d/default.conf
```

**Environment Variables Set**:
- `GATEWAY_URL=http://agent-portal-gateway:8070` ✅
- `AUTH_URL=http://auth-service:8083` ❌ (service not running)

## Solutions

### Solution 1: Start Auth Service (Recommended)

Start the auth-service container:

```bash
podman start springboot-auth-service
```

Then restart the frontend:
```bash
podman restart springboot-web-vue
```

**Verification**:
```bash
# Check auth service is running
podman ps | grep auth-service

# Check frontend logs
podman logs springboot-web-vue --tail 20
```

### Solution 2: Temporary Workaround (Remove Auth Dependency)

If auth-service is not needed immediately, modify the nginx configuration to remove the auth dependency:

1. **Stop the frontend**:
```bash
podman stop springboot-web-vue
```

2. **Create a modified nginx config** without auth:
```bash
# Create temporary config
cat > /tmp/nginx-app-no-auth.conf << 'EOF'
server {
  listen 80;

  location /api {
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header Host $host;
    proxy_redirect off;
    proxy_connect_timeout 30;
    proxy_read_timeout 300;
    proxy_pass http://agent-portal-gateway:8070;
  }

  location / {
    root /usr/share/nginx/html;
    index index.html index.htm;
    try_files $uri $uri/ /index.html =404;
  }
}
EOF
```

3. **Rebuild frontend with modified config**:
```bash
cd web-vue
# Backup original
cp nginx-app.conf nginx-app.conf.backup
# Use modified config
cp /tmp/nginx-app-no-auth.conf nginx-app.conf
# Rebuild
podman build -t localhost/springboot-web-vue:latest .
# Restore original
mv nginx-app.conf.backup nginx-app.conf
```

4. **Restart frontend**:
```bash
podman restart springboot-web-vue
```

### Solution 3: Check Why Auth Service Failed

Investigate why auth-service exited:

```bash
# Check auth service logs
podman logs springboot-auth-service --tail 50

# Check exit code and error
podman inspect springboot-auth-service --format '{{.State.ExitCode}} - {{.State.Error}}'
```

Common issues:
- Port conflict (8083 already in use)
- Missing dependencies (MongoDB, Eureka)
- Configuration errors
- Memory/resource constraints

## Access URLs (Once Fixed)

### Primary Access Point
```
http://localhost:8081
```

This will serve the Vue.js frontend application.

### API Endpoints (via Gateway)
```
http://localhost:8081/api/*
```
Routes through nginx → agent-portal-gateway:8070 → backend services

### Direct Gateway Access
```
http://localhost:8070
```
Bypasses frontend, direct access to gateway

### Authentication
```
http://localhost:8081/login
```
Routes through nginx → auth-service:8083 (requires auth-service running)

## Verification Steps

### 1. Check All Required Services
```bash
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep -E "(auth|gateway|web-vue)"
```

**Expected Output**:
```
springboot-auth-service           Up X minutes    0.0.0.0:8083->8083/tcp
springboot-agent-portal-gateway   Up X minutes    0.0.0.0:8070->8070/tcp
springboot-web-vue                Up X minutes    0.0.0.0:8081->80/tcp
```

### 2. Test Frontend Access
```bash
# Test if nginx is responding
curl -I http://localhost:8081

# Expected: HTTP/1.1 200 OK
```

### 3. Test Gateway Connection
```bash
# Test gateway health
curl http://localhost:8070/actuator/health

# Expected: {"status":"UP"}
```

### 4. Test API Routing
```bash
# Test API routing through frontend
curl http://localhost:8081/api/products

# Should route to gateway → product-service
```

## Troubleshooting

### Issue: Frontend Container Keeps Restarting
**Symptom**: Container status shows "Restarting" or "Exited"

**Check**:
```bash
podman logs springboot-web-vue --tail 50
```

**Common Causes**:
- Auth service hostname not resolvable
- Port 8081 already in use
- Nginx configuration syntax error

### Issue: Gateway Unhealthy
**Symptom**: Gateway shows "(unhealthy)" status

**Check**:
```bash
podman logs springboot-agent-portal-gateway --tail 50
curl http://localhost:8070/actuator/health
```

**Common Causes**:
- Backend services not registered with Eureka
- Circuit breakers open
- Configuration errors

### Issue: Cannot Access Frontend
**Symptom**: Browser shows "Connection refused" at localhost:8081

**Check**:
```bash
# Verify port mapping
podman port springboot-web-vue

# Check if port is listening
netstat -an | findstr 8081  # Windows
# or
ss -tuln | grep 8081        # Linux
```

### Issue: API Calls Fail
**Symptom**: Frontend loads but API calls return errors

**Check**:
```bash
# Test gateway directly
curl http://localhost:8070/api/products

# Check gateway logs
podman logs springboot-agent-portal-gateway -f
```

## Network Architecture

```
Browser (localhost:8081)
    ↓
nginx (springboot-web-vue:80)
    ├─→ /api/* → agent-portal-gateway:8070
    ├─→ /login → auth-service:8083
    └─→ /* → static files
         ↓
agent-portal-gateway:8070
    ├─→ product-service:8080
    ├─→ pricing-service:8082
    ├─→ policy-service:8084
    └─→ other services...
```

## Quick Start Commands

### Start Everything
```bash
# 1. Start auth service
podman start springboot-auth-service

# 2. Wait for it to be healthy
sleep 10

# 3. Restart frontend
podman restart springboot-web-vue

# 4. Wait for nginx to start
sleep 5

# 5. Open browser
start http://localhost:8081  # Windows
# or
xdg-open http://localhost:8081  # Linux
```

### Check Status
```bash
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}" | grep -E "(auth|gateway|web-vue|policy|pricing)"
```

### View Logs
```bash
# Frontend logs
podman logs springboot-web-vue -f

# Gateway logs
podman logs springboot-agent-portal-gateway -f

# Auth service logs
podman logs springboot-auth-service -f
```

## Next Steps

1. **Start auth-service**: `podman start springboot-auth-service`
2. **Restart frontend**: `podman restart springboot-web-vue`
3. **Verify services**: Check all services are running and healthy
4. **Access frontend**: Open http://localhost:8081 in browser
5. **Test functionality**: Try creating an offer/policy through the UI

## Additional Notes

- The frontend is a **Vue.js SPA** (Single Page Application)
- All API calls go through the **agent-portal-gateway**
- Authentication is handled by **auth-service**
- The gateway uses **Eureka** for service discovery
- Backend services must be registered with Eureka for routing to work

---
*Generated: 2026-01-30*
*System: Podman Desktop on Windows*