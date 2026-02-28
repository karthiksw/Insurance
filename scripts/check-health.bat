@echo off
REM Health Check Script for Spring Boot Services
REM Windows CMD/Batch version

echo ==========================================
echo Spring Boot Services - Health Check
echo ==========================================
echo.

set healthy=0
set total=10

REM Check Product Service
curl -s -o nul -w "Product Service (8080): HTTP %%{http_code}" http://localhost:8080/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Pricing Service
curl -s -o nul -w "Pricing Service (8082): HTTP %%{http_code}" http://localhost:8082/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Auth Service
curl -s -o nul -w "Auth Service (8083): HTTP %%{http_code}" http://localhost:8083/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Policy Service
curl -s -o nul -w "Policy Service (8084): HTTP %%{http_code}" http://localhost:8084/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Payment Service
curl -s -o nul -w "Payment Service (8085): HTTP %%{http_code}" http://localhost:8085/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Documents Service
curl -s -o nul -w "Documents Service (8086): HTTP %%{http_code}" http://localhost:8086/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Chat Service
curl -s -o nul -w "Chat Service (8087): HTTP %%{http_code}" http://localhost:8087/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Policy Search Service
curl -s -o nul -w "Policy Search Service (8088): HTTP %%{http_code}" http://localhost:8088/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Dashboard Service
curl -s -o nul -w "Dashboard Service (8089): HTTP %%{http_code}" http://localhost:8089/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

REM Check Agent Portal Gateway
curl -s -o nul -w "Agent Portal Gateway (8070): HTTP %%{http_code}" http://localhost:8070/actuator/health 2>nul
if %ERRORLEVEL% EQU 0 set /a healthy+=1
echo.

echo.
echo ==========================================
echo Summary: %healthy%/%total% services responded
echo ==========================================

if %healthy% EQU %total% (
    echo All services are responding!
    exit /b 0
) else (
    echo Some services are not responding. Check logs with:
    echo   podman-compose -f docker-compose-springboot.yml logs -f [service-name]
    exit /b 1
)

REM Made with Bob

@REM Made with Bob
