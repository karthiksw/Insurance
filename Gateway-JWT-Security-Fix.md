# Gateway 502 Error - JWT Security Configuration Fix

## Problem Summary

The agent-portal-gateway was returning **502 Bad Gateway** errors when accessed from the Vue.js frontend, even though direct API calls with JWT tokens were working correctly.

## Root Cause

The gateway had Spring Security enabled with `@PreAuthorize("isAuthenticated()")` annotations on controllers, but **no JWT authentication filter was configured**. This caused:

1. Frontend requests with JWT tokens in Authorization headers were being rejected
2. Spring Security was using default authentication mechanisms instead of JWT
3. The gateway couldn't validate JWT tokens from the auth-service

## Solution Implemented

### 1. Created JWT Token Utility
**File:** [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/JwtTokenUtil.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/JwtTokenUtil.java)

- Handles JWT token parsing and validation
- Extracts username and claims from tokens
- Uses the same secret key as auth-service for consistency

### 2. Created JWT Authentication Filter
**File:** [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/JwtAuthenticationFilter.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/JwtAuthenticationFilter.java)

- Intercepts all HTTP requests
- Extracts JWT token from Authorization header
- Validates token and sets Spring Security authentication context
- Allows authenticated requests to proceed

### 3. Created Security Configuration
**File:** [`agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/SecurityConfig.java`](agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/SecurityConfig.java)

Key configurations:
- Disabled CSRF (not needed for stateless JWT authentication)
- Enabled CORS for frontend access
- Set session management to STATELESS
- Added JWT filter before UsernamePasswordAuthenticationFilter
- Configured to allow actuator endpoints without authentication

### 4. Updated Dependencies
**File:** [`agent-portal-gateway/pom.xml`](agent-portal-gateway/pom.xml:48)

Added JWT library:
```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt</artifactId>
    <version>0.9.1</version>
</dependency>
```

### 5. Updated Configuration
**File:** [`agent-portal-gateway/src/main/resources/application.yml`](agent-portal-gateway/src/main/resources/application.yml:6)

Added JWT configuration:
```yaml
jwt:
  secret: "mySecretKey12345mySecretKey12345mySecretKey12345"
  expiration: 3600000
```

## Authentication Flow

```
┌─────────────┐         ┌──────────────────┐         ┌─────────────────┐
│   Vue.js    │         │  Agent Portal    │         │  Auth Service   │
│  Frontend   │         │     Gateway      │         │                 │
└──────┬──────┘         └────────┬─────────┘         └────────┬────────┘
       │                         │                            │
       │  1. Login Request       │                            │
       ├────────────────────────>│  2. Forward to Auth       │
       │                         ├───────────────────────────>│
       │                         │                            │
       │                         │  3. JWT Token              │
       │  4. Return JWT Token    │<───────────────────────────┤
       │<────────────────────────┤                            │
       │                         │                            │
       │  5. API Request         │                            │
       │  (Authorization: Bearer │                            │
       │   <JWT Token>)          │                            │
       ├────────────────────────>│                            │
       │                         │                            │
       │                         │  6. JwtAuthenticationFilter│
       │                         │     validates token        │
       │                         │                            │
       │                         │  7. Forward to backend     │
       │                         │     services               │
       │                         │                            │
       │  8. Response            │                            │
       │<────────────────────────┤                            │
       │                         │                            │
```

## Testing Results

### Backend API Test (PowerShell Script)
✅ **PASSED** - All operations successful:
- Authentication and token generation
- Offer creation
- Policy creation
- Kafka event processing
- Elasticsearch policy search

### Expected Frontend Behavior
With JWT security properly configured:
1. User logs in through Vue.js UI
2. JWT token is stored in browser
3. All subsequent API calls include token in Authorization header
4. Gateway validates token and forwards requests to backend services
5. No more 502 errors

## Files Modified

1. **New Files Created:**
   - `agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/JwtTokenUtil.java`
   - `agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/JwtAuthenticationFilter.java`
   - `agent-portal-gateway/src/main/java/pl/altkom/asc/lab/micronaut/poc/gateway/infrastructure/config/SecurityConfig.java`

2. **Modified Files:**
   - `agent-portal-gateway/pom.xml` - Added JWT dependency
   - `agent-portal-gateway/src/main/resources/application.yml` - Added JWT configuration

## Deployment

The gateway has been rebuilt and redeployed:
```bash
cd agent-portal-gateway
mvn clean package -DskipTests
cd ../scripts
podman-compose -f springboot-app.yml up -d agent-portal-gateway
```

## Security Considerations

1. **JWT Secret:** Currently using a hardcoded secret. In production, this should be:
   - Stored in environment variables or secrets management system
   - Rotated regularly
   - Different per environment

2. **Token Expiration:** Set to 1 hour (3600000 ms)
   - Adjust based on security requirements
   - Consider implementing refresh tokens for longer sessions

3. **CORS Configuration:** Currently allows all origins (`*`)
   - In production, restrict to specific frontend domains
   - Example: `http://localhost:8888`, `https://yourdomain.com`

## Next Steps

1. Test the Vue.js frontend to confirm 502 errors are resolved
2. Verify all gateway endpoints work with JWT authentication
3. Consider implementing refresh token mechanism
4. Add comprehensive logging for authentication failures
5. Implement rate limiting to prevent brute force attacks

## Related Documentation

- [JWT Authentication Guide](https://jwt.io/introduction)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Policy Service Security Config](policy-service/src/main/java/pl/altkom/asc/lab/micronaut/poc/policy/infrastructure/config/SecurityConfig.java)