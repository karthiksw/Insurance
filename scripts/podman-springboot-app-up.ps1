# Start Spring Boot Microservices with Podman (Windows)
# This script starts all 10 Spring Boot microservices

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Starting Spring Boot Microservices..." -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# Check if podman-compose is available
$podmanCompose = Get-Command podman-compose -ErrorAction SilentlyContinue
if (-not $podmanCompose) {
    Write-Host "ERROR: podman-compose is not installed" -ForegroundColor Red
    Write-Host "Install it with: pip install podman-compose" -ForegroundColor Yellow
    exit 1
}

# Navigate to scripts directory
Set-Location $PSScriptRoot

# Check if infrastructure is running
Write-Host "Checking infrastructure services..." -ForegroundColor Yellow
$mongoRunning = podman ps | Select-String "mongo"
if (-not $mongoRunning) {
    Write-Host "WARNING: MongoDB is not running!" -ForegroundColor Red
    Write-Host "Start infrastructure first: .\podman-springboot-infra-up.ps1" -ForegroundColor Yellow
    $response = Read-Host "Continue anyway? (y/n)"
    if ($response -ne "y") {
        exit 1
    }
}

# Build and start microservices
Write-Host "`nBuilding and starting Spring Boot microservices..." -ForegroundColor Green
podman-compose -f springboot-app.yml up -d --build

# Wait for services to start
Write-Host "`nWaiting for services to start (this may take 1-2 minutes)..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

# Check service status
Write-Host "`n==========================================" -ForegroundColor Cyan
Write-Host "Microservice Status:" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
podman ps --filter "name=springboot-" --format "table {{.Names}}`t{{.Status}}`t{{.Ports}}"

Write-Host "`n==========================================" -ForegroundColor Green
Write-Host "Spring Boot Microservices Started!" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green
Write-Host "`nService URLs:" -ForegroundColor White
Write-Host "  Product Service:        http://localhost:8080" -ForegroundColor Gray
Write-Host "  Pricing Service:        http://localhost:8082" -ForegroundColor Gray
Write-Host "  Auth Service:           http://localhost:8083" -ForegroundColor Gray
Write-Host "  Policy Service:         http://localhost:8084" -ForegroundColor Gray
Write-Host "  Payment Service:        http://localhost:8085" -ForegroundColor Gray
Write-Host "  Documents Service:      http://localhost:8086" -ForegroundColor Gray
Write-Host "  Chat Service:           http://localhost:8087" -ForegroundColor Gray
Write-Host "  Policy Search Service:  http://localhost:8088" -ForegroundColor Gray
Write-Host "  Dashboard Service:      http://localhost:8089" -ForegroundColor Gray
Write-Host "  Agent Portal Gateway:   http://localhost:8070" -ForegroundColor Gray
Write-Host "  Web UI (Vue):           http://localhost:8081" -ForegroundColor Gray
Write-Host "`nHealth Check URLs (add /actuator/health to any service):" -ForegroundColor White
Write-Host "  Example: http://localhost:8080/actuator/health" -ForegroundColor Gray
Write-Host "`nTo view logs:     podman-compose -f springboot-app.yml logs -f [service-name]" -ForegroundColor Yellow
Write-Host "To stop:          podman-compose -f springboot-app.yml down" -ForegroundColor Yellow
Write-Host "To restart:       podman-compose -f springboot-app.yml restart [service-name]" -ForegroundColor Yellow
Write-Host ""

# Made with Bob
