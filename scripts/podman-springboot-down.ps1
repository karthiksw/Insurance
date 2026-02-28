# Stop all Spring Boot services and infrastructure (Windows)

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Stopping Spring Boot Services..." -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# Navigate to scripts directory
Set-Location $PSScriptRoot

# Stop microservices
Write-Host "Stopping microservices..." -ForegroundColor Yellow
podman-compose -f springboot-app.yml down

# Stop infrastructure
Write-Host "Stopping infrastructure..." -ForegroundColor Yellow
podman-compose -f springboot-infra.yml down

Write-Host "`n==========================================" -ForegroundColor Green
Write-Host "All Services Stopped!" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green
Write-Host "`nTo remove volumes (WARNING: This will delete all data!):" -ForegroundColor Red
Write-Host "  podman volume rm mongo-data elasticsearch-data" -ForegroundColor Yellow
Write-Host ""

# Made with Bob
