# Start Spring Boot Infrastructure Services with Podman (Windows)
# This script starts MongoDB, Kafka, Elasticsearch, etc.

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Starting Spring Boot Infrastructure..." -ForegroundColor Cyan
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

# Start infrastructure services
Write-Host "`nStarting infrastructure services (MongoDB, Kafka, Elasticsearch, etc.)..." -ForegroundColor Green
podman-compose -f springboot-infra.yml up -d

# Wait for services to be healthy
Write-Host "`nWaiting for services to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Check service status
Write-Host "`n==========================================" -ForegroundColor Cyan
Write-Host "Infrastructure Service Status:" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
podman ps --filter "name=mongo" --filter "name=kafka" --filter "name=elasticsearch" --filter "name=zipkin" --filter "name=jsreport" --filter "name=kafkamanager" --format "table {{.Names}}`t{{.Status}}`t{{.Ports}}"

Write-Host "`n==========================================" -ForegroundColor Green
Write-Host "Infrastructure Services Started!" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green
Write-Host "`nService URLs:" -ForegroundColor White
Write-Host "  MongoDB:         mongodb://localhost:27017" -ForegroundColor Gray
Write-Host "  Kafka:           localhost:9092" -ForegroundColor Gray
Write-Host "  Kafka Manager:   http://localhost:9000" -ForegroundColor Gray
Write-Host "  Elasticsearch:   http://localhost:9200" -ForegroundColor Gray
Write-Host "  Zipkin:          http://localhost:9411" -ForegroundColor Gray
Write-Host "  JSReport:        http://localhost:5488" -ForegroundColor Gray
Write-Host "`nTo view logs: podman-compose -f springboot-infra.yml logs -f" -ForegroundColor Yellow
Write-Host "To stop:      podman-compose -f springboot-infra.yml down" -ForegroundColor Yellow
Write-Host ""

# Made with Bob
