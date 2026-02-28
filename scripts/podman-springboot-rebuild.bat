@echo off
REM Rebuild and Redeploy Spring Boot Microservices with Podman on Windows
REM This script rebuilds images and redeploys services

echo ==========================================
echo Spring Boot Services - Rebuild ^& Redeploy
echo ==========================================

REM Check if podman-compose is available
where podman-compose >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: podman-compose is not installed
    echo Install it with: pip install podman-compose
    exit /b 1
)

REM Navigate to project root
cd /d "%~dp0\.."

echo.
echo Step 1: Stopping existing Spring Boot services...
podman-compose -f docker-compose-springboot.yml stop product-service pricing-service auth-service policy-service payment-service documents-service chat-service policy-search-service dashboard-service agent-portal-gateway web-vue

echo.
echo Step 2: Removing existing containers...
podman-compose -f docker-compose-springboot.yml rm -f product-service pricing-service auth-service policy-service payment-service documents-service chat-service policy-search-service dashboard-service agent-portal-gateway web-vue

echo.
echo Step 3: Building Maven projects (this may take several minutes)...
call mvn clean package -DskipTests -T 4

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven build failed!
    exit /b 1
)

echo.
echo Step 4: Rebuilding Docker images...
podman-compose -f docker-compose-springboot.yml build --no-cache product-service pricing-service auth-service policy-service payment-service documents-service chat-service policy-search-service dashboard-service agent-portal-gateway web-vue

if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Image build failed!
    exit /b 1
)

echo.
echo Step 5: Starting services...
podman-compose -f docker-compose-springboot.yml up -d product-service pricing-service auth-service policy-service payment-service documents-service chat-service policy-search-service dashboard-service agent-portal-gateway web-vue

echo.
echo Step 6: Waiting for services to start (60 seconds)...
timeout /t 60 /nobreak >nul

REM Check service status
echo.
echo ==========================================
echo Service Status:
echo ==========================================
podman ps --filter "name=springboot-" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo.
echo ==========================================
echo Health Check Results:
echo ==========================================

REM Function to check health using curl
curl -s -o nul -w "Product Service (8080): HTTP %%{http_code}\n" http://localhost:8080/actuator/health
curl -s -o nul -w "Pricing Service (8082): HTTP %%{http_code}\n" http://localhost:8082/actuator/health
curl -s -o nul -w "Auth Service (8083): HTTP %%{http_code}\n" http://localhost:8083/actuator/health
curl -s -o nul -w "Policy Service (8084): HTTP %%{http_code}\n" http://localhost:8084/actuator/health
curl -s -o nul -w "Payment Service (8085): HTTP %%{http_code}\n" http://localhost:8085/actuator/health
curl -s -o nul -w "Documents Service (8086): HTTP %%{http_code}\n" http://localhost:8086/actuator/health
curl -s -o nul -w "Chat Service (8087): HTTP %%{http_code}\n" http://localhost:8087/actuator/health
curl -s -o nul -w "Policy Search Service (8088): HTTP %%{http_code}\n" http://localhost:8088/actuator/health
curl -s -o nul -w "Dashboard Service (8089): HTTP %%{http_code}\n" http://localhost:8089/actuator/health
curl -s -o nul -w "Agent Portal Gateway (8070): HTTP %%{http_code}\n" http://localhost:8070/actuator/health

echo.
echo ==========================================
echo Rebuild ^& Redeploy Complete!
echo ==========================================
echo.
echo Service URLs:
echo   Product Service:        http://localhost:8080
echo   Pricing Service:        http://localhost:8082
echo   Auth Service:           http://localhost:8083
echo   Policy Service:         http://localhost:8084
echo   Payment Service:        http://localhost:8085
echo   Documents Service:      http://localhost:8086
echo   Chat Service:           http://localhost:8087
echo   Policy Search Service:  http://localhost:8088
echo   Dashboard Service:      http://localhost:8089
echo   Agent Portal Gateway:   http://localhost:8070
echo   Web UI (Vue):           http://localhost:8081
echo.
echo Useful Commands:
echo   View logs:     podman-compose -f docker-compose-springboot.yml logs -f [service-name]
echo   Restart:       podman-compose -f docker-compose-springboot.yml restart [service-name]
echo   Stop all:      podman-compose -f docker-compose-springboot.yml down
echo.

REM Made with Bob

@REM Made with Bob
