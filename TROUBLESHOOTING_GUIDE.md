# Policy-Service Eureka Registration - Troubleshooting Guide

## Executive Summary
The policy-service is failing to register with Eureka discovery-server due to multiple configuration and compatibility issues.

---

## Issues Identified

### 1. ❌ JSON Unmarshalling Error (CRITICAL)
**Problem:** Discovery-server logs show:
```
java.lang.IllegalArgumentException: No enum constant com.netflix.appinfo.InstanceInfo.ActionType.null
```

**Root Cause:** 
- The policy-service Spring Boot client is sending instance registration data with a `null` ActionType
- This occurs due to version mismatch between the Eureka client library in policy-service and the Eureka server
- The `springcloud/eureka:latest` image uses an older Spring Boot version (1.2.3.RELEASE) from 2015

**Impact:** Registration fails completely, causing continuous "lease doesn't exist" warnings

**Solution:**
- Upgrade to a newer Eureka server image compatible with modern Spring Cloud
- OR ensure policy-service uses compatible Eureka client version
- OR configure policy-service application.yml to explicitly set ActionType

---

### 2. ❌ Incorrect Eureka Configuration
**Problem (Line 421):**
```yaml
EUREKA_HOST=http://discovery-server:8761/eureka/
```

**Should be:**
```yaml
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://discovery-server:8761/eureka/
```

**Why:** 
- `EUREKA_HOST` is not a standard Spring Cloud Eureka property
- The correct property is `eureka.client.serviceUrl.defaultZone`
- In environment variables, this becomes `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`

---

### 3. ❌ Network Configuration Mismatch
**Problem (Line 428):**
```yaml
networks:
  - scripts_microservices-network
```

**Should be:**
```yaml
networks:
  - microservices-network
```

**Impact:** Policy-service cannot communicate with discovery-server on different network

---

### 4. ⚠️ Missing Dependency Health Checks
**Problem:** Services start simultaneously without waiting for dependencies

**Solution:** Added health check conditions:
```yaml
depends_on:
  discovery-server:
    condition: service_healthy
  mongo:
    condition: service_started
```

---

### 5. ⚠️ AWS ASG Errors (Non-Critical)
**Problem:** Eureka server tries to connect to AWS metadata service
```
com.amazonaws.AmazonClientException: Unable to load credentials from Amazon EC2 metadata service
```

**Why:** The Eureka server assumes it's running in AWS by default

**Impact:** Performance degradation (timeouts every 5 minutes), but not blocking registration

**Solution:** Configure Eureka to disable AWS integration:
```yaml
environment:
  - EUREKA_DATACENTER=default
  - AWS_ACCESS_KEY_ID=none
  - AWS_SECRET_ACCESS_KEY=none
```

---

## Log Analysis

### Discovery-Server Logs Pattern
```
11:55:59.009 WARN - DS: Registry: lease doesn't exist, registering resource: POLICY-SERVICE
11:55:59.024 WARN - Not Found (Renew): POLICY-SERVICE - policy-service:8084
[Repeats every 10 seconds]
```

**What this means:**
1. Policy-service successfully sends heartbeat (renew) requests
2. Discovery-server doesn't have the service registered
3. Heartbeat fails because initial registration never succeeded
4. Initial registration failed due to the unmarshalling error

### Policy-Service Expected Logs (Not Shown)
The policy-service logs should show:
- Eureka client initialization
- Registration attempts
- Retry logic
- Error messages about registration failures

**Action Required:** Check policy-service container logs separately

---

## Solutions Implemented in Fixed File

### ✅ Configuration Fixes
1. **Standardized Eureka configuration** across all services
2. **Fixed network** to use `microservices-network`
3. **Added health checks** with proper dependency ordering
4. **Added Eureka instance settings** for policy-service:
   ```yaml
   - EUREKA_INSTANCE_PREFER_IP_ADDRESS=false
   - EUREKA_INSTANCE_HOSTNAME=policy-service
   ```

### ✅ Discovery Server Improvements
1. Added explicit configuration
2. Added health check endpoint
3. Increased start period to 40s
4. Added hostname environment variable

### ✅ Service Dependencies
All microservices now wait for `discovery-server` to be healthy before starting

---

## Recommended Actions

### Immediate Actions (High Priority)

1. **Replace docker-compose file** with the fixed version

2. **Check policy-service application configuration**
   Ensure `application.yml` or `application-docker.yml` contains:
   ```yaml
   eureka:
     client:
       serviceUrl:
         defaultZone: ${EUREKA_CLIENT_SERVICEURL_DEFAULTZONE:http://localhost:8761/eureka/}
     instance:
       prefer-ip-address: false
       hostname: ${EUREKA_INSTANCE_HOSTNAME:policy-service}
   ```

3. **Verify Spring Boot and Spring Cloud versions** in policy-service `pom.xml`:
   ```xml
   <spring-boot.version>2.7.x or 3.x</spring-boot.version>
   <spring-cloud.version>2021.0.x or newer</spring-cloud.version>
   ```

4. **Restart services in order**:
   ```bash
   docker-compose down -v
   docker-compose up -d discovery-server
   # Wait 40 seconds for Eureka to be ready
   docker-compose up -d
   ```

### Medium Priority

5. **Upgrade Eureka Server Image**
   Consider using a modern Spring Cloud Eureka server:
   ```yaml
   discovery-server:
     image: steeltoeoss/eureka-server:latest
     # OR build custom image with latest Spring Cloud
   ```

6. **Add logging configuration** to policy-service for better diagnostics:
   ```yaml
   logging:
     level:
       com.netflix.discovery: DEBUG
       com.netflix.eureka: DEBUG
   ```

7. **Monitor registration** after restart:
   ```bash
   # Check Eureka dashboard
   http://localhost:8761
   
   # Check policy-service logs
   docker logs -f springboot-policy-service
   
   # Check discovery-server logs
   docker logs -f discovery-server
   ```

### Long-term Improvements

8. **Implement circuit breakers** for service discovery failures

9. **Add retry logic** with exponential backoff in Eureka client config

10. **Consider service mesh** (Istio/Linkerd) for more robust service discovery

---

## Verification Steps

After applying fixes, verify successful registration:

### 1. Check Eureka Dashboard
```
http://localhost:8761
```
Look for: `POLICY-SERVICE` with status `UP` and instance count `1`

### 2. Check Policy-Service Logs
```bash
docker logs springboot-policy-service | grep -i eureka
```
Expected output:
```
DiscoveryClient - Registration status: 204
DiscoveryClient - Registered with Eureka server
```

### 3. Check Discovery-Server Logs
```bash
docker logs discovery-server | grep -i policy-service
```
Expected output:
```
Registered instance POLICY-SERVICE/policy-service:8084 with status UP
```

### 4. Test Service Discovery
```bash
# From another service or gateway
curl http://discovery-server:8761/eureka/apps/POLICY-SERVICE
```

---

## Additional Diagnostics

### If issues persist, check:

1. **Network connectivity**:
   ```bash
   docker exec springboot-policy-service ping discovery-server
   ```

2. **DNS resolution**:
   ```bash
   docker exec springboot-policy-service nslookup discovery-server
   ```

3. **Eureka endpoint accessibility**:
   ```bash
   docker exec springboot-policy-service curl http://discovery-server:8761/eureka/apps
   ```

4. **Policy-service configuration**:
   ```bash
   docker exec springboot-policy-service env | grep EUREKA
   ```

---

## Common Pitfalls to Avoid

❌ Using `EUREKA_HOST` instead of `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`
❌ Mixing network names across services
❌ Starting services before Eureka is ready
❌ Using incompatible Spring Cloud/Boot versions
❌ Not checking application-specific configuration files
❌ Ignoring version compatibility between client and server

---

## Version Compatibility Matrix

| Spring Boot | Spring Cloud | Eureka Client | Compatible? |
|-------------|-------------|---------------|-------------|
| 1.5.x | Edgware | 1.4.x | ✅ Old but compatible |
| 2.3.x | Hoxton | 2.2.x | ✅ Recommended |
| 2.7.x | 2021.0.x | 3.1.x | ✅ Latest stable |
| 3.0.x | 2022.0.x | 4.0.x | ✅ Latest |

**Current Issue:** Eureka server (Spring Boot 1.2.3) vs Policy-service (likely 2.x or 3.x)

---

## Summary of Changes

| Component | Original | Fixed |
|-----------|----------|-------|
| Environment Variable | `EUREKA_HOST` | `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` |
| Network | `scripts_microservices-network` | `microservices-network` |
| Dependency Wait | `depends_on: [mongo]` | `depends_on: discovery-server: {condition: service_healthy}` |
| Health Check Start | `40s` | `60s` (with Eureka wait) |
| Discovery Server Config | Minimal | Complete with health checks |

---

## Next Steps

1. ✅ Apply fixed docker-compose file
2. ✅ Verify policy-service application.yml configuration  
3. ✅ Check Spring Boot/Cloud version compatibility
4. ✅ Restart services with proper ordering
5. ✅ Monitor logs for successful registration
6. ✅ Verify in Eureka dashboard
7. ✅ Test service-to-service communication

---

## Support Resources

- Spring Cloud Netflix Eureka Documentation: https://cloud.spring.io/spring-cloud-netflix/
- Eureka GitHub Issues: https://github.com/Netflix/eureka/issues
- Spring Cloud Version Compatibility: https://spring.io/projects/spring-cloud

---

**Generated:** 2026-02-12
**Status:** Ready for Implementation
