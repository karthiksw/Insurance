# Policy-Service Fix Deployment Guide

## Overview
This guide provides step-by-step instructions to deploy the RestTemplate configuration fix for the policy-service startup failure.

---

## What Was Fixed

### Problem
The policy-service was failing to start with the error:
```
NoSuchBeanDefinitionException: No qualifying bean of type 'org.springframework.web.client.RestTemplate' available
```

### Solution
Created [`RestTemplateConfig.java`](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/config/RestTemplateConfig.java) to provide the missing RestTemplate bean.

### Build Status
✅ **Maven build completed successfully** - JAR file created with the fix

---

## Deployment Steps

### Prerequisites
1. Ensure Podman Desktop is running
2. Verify Podman machine is started:
   ```bash
   podman machine list
   ```
   If not running, start it:
   ```bash
   podman machine start
   ```

### Step 1: Rebuild Docker Image
```bash
podman-compose -f docker-compose-springboot.yml build policy-service --no-cache
```

**Expected Output**: Image build completes successfully

### Step 2: Stop Current Policy-Service Container
```bash
podman-compose -f docker-compose-springboot.yml stop policy-service
```

### Step 3: Remove Old Container (Optional but Recommended)
```bash
podman-compose -f docker-compose-springboot.yml rm -f policy-service
```

### Step 4: Start Policy-Service with New Image
```bash
podman-compose -f docker-compose-springboot.yml up -d policy-service
```

### Step 5: Monitor Startup Logs
```bash
podman-compose -f docker-compose-springboot.yml logs -f policy-service
```

**What to Look For**:
- ✅ Spring Boot banner appears
- ✅ "Started PolicyApplication" message
- ✅ No RestTemplate bean errors
- ✅ Tomcat started on port 8084
- ❌ No restart loops

**Press Ctrl+C to exit log monitoring**

### Step 6: Verify Service Health
```bash
curl http://localhost:8084/actuator/health
```

**Expected Response**:
```json
{
  "status": "UP"
}
```

---

## Alternative: Using Podman Desktop GUI

### Option 1: Rebuild via GUI
1. Open Podman Desktop
2. Go to **Images** tab
3. Find `policy-service` image
4. Click **Delete** (if exists)
5. Go to **Compose** tab
6. Find `docker-compose-springboot.yml`
7. Click **Build** for policy-service

### Option 2: Restart via GUI
1. Open Podman Desktop
2. Go to **Containers** tab
3. Find `policy-service` container
4. Click **Stop** (if running)
5. Click **Delete**
6. Go to **Compose** tab
7. Click **Start** for policy-service

---

## Verification Checklist

- [ ] Podman machine is running
- [ ] Maven build completed successfully
- [ ] Docker image rebuilt without errors
- [ ] Old container stopped and removed
- [ ] New container started successfully
- [ ] Service logs show successful startup
- [ ] No restart loops observed
- [ ] Health endpoint returns "UP" status
- [ ] Service accessible on port 8084

---

## Troubleshooting

### Issue: Podman Machine Not Running
**Error**: `Cannot connect to Podman socket`

**Solution**:
```bash
podman machine start
```

Wait 30-60 seconds for machine to fully start, then retry deployment steps.

### Issue: Port Already in Use
**Error**: `bind: address already in use`

**Solution**:
```bash
# Find process using port 8084
netstat -ano | findstr :8084

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F

# Or stop all policy-service containers
podman stop $(podman ps -a -q --filter "name=policy-service")
```

### Issue: Image Build Fails
**Error**: Various build errors

**Solution**:
```bash
# Clean Maven build
cd policy-service
mvn clean install -DskipTests

# Verify JAR exists
dir target\policy-service-1.0.jar

# Retry image build
cd ..
podman-compose -f docker-compose-springboot.yml build policy-service --no-cache
```

### Issue: Service Still Failing After Fix
**Check**:
1. Verify RestTemplateConfig.java exists in the image:
   ```bash
   podman run --rm policy-service:latest ls -la /app/BOOT-INF/classes/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/config/
   ```

2. Check application logs for other errors:
   ```bash
   podman-compose -f docker-compose-springboot.yml logs policy-service | grep -i error
   ```

3. Verify pricing-service URL configuration:
   ```bash
   podman-compose -f docker-compose-springboot.yml exec policy-service env | grep pricing
   ```

---

## Success Indicators

### Healthy Startup Log Pattern
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::               (v2.7.18)

[INFO] Starting PolicyApplication v1.0
[INFO] The following 1 profile is active: "docker"
[INFO] Tomcat initialized with port(s): 8084 (http)
[INFO] Started PolicyApplication in X.XXX seconds
```

### No More Errors
- ❌ No "NoSuchBeanDefinitionException" for RestTemplate
- ❌ No "UnsatisfiedDependencyException" for PricingClient
- ❌ No restart loops every 15-20 seconds

---

## Next Steps After Successful Deployment

1. **Test Policy Service APIs**:
   ```bash
   # Test offer creation endpoint
   curl -X POST http://localhost:8084/api/offers \
     -H "Content-Type: application/json" \
     -d '{"productCode":"TRI","policyFrom":"2024-01-01","policyTo":"2024-12-31"}'
   ```

2. **Verify Integration with Pricing Service**:
   - Check that policy-service can communicate with pricing-service
   - Monitor logs for successful pricing calculations

3. **Check Other Services**:
   - Review payment-service for similar RestTemplate issues
   - Review documents-service for HTTP client configurations
   - Review dashboard-service for REST client setups

4. **Update Documentation**:
   - Document the RestTemplate configuration pattern
   - Add to migration checklist
   - Update deployment procedures

---

## Files Modified

### Created
- `policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/config/RestTemplateConfig.java`

### Documentation
- `SPRING_AOP_ANALYSIS_AND_FIX.md` - Analysis and fix details
- `POLICY_SERVICE_FIX_DEPLOYMENT_GUIDE.md` - This deployment guide

---

## Support

If issues persist after following this guide:
1. Check Podman Desktop logs
2. Review full container logs
3. Verify network connectivity between services
4. Check environment variable configurations
5. Ensure all dependent services are running (MongoDB, Kafka, etc.)

---

## Summary

✅ **Code Fix**: RestTemplate configuration created  
✅ **Build**: Maven build successful  
⏳ **Deployment**: Awaiting Podman machine start and image rebuild  
⏳ **Verification**: Pending service health check  

**Estimated Time**: 5-10 minutes for complete deployment and verification
