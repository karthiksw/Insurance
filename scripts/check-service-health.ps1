# Check Health of All Spring Boot Services
# This script checks if services are ready and displays their status

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Checking Spring Boot Service Health..." -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

$services = @(
    @{Name="Product Service"; Port=8080; Container="springboot-product-service"},
    @{Name="Pricing Service"; Port=8082; Container="springboot-pricing-service"},
    @{Name="Auth Service"; Port=8083; Container="springboot-auth-service"},
    @{Name="Policy Service"; Port=8084; Container="springboot-policy-service"},
    @{Name="Payment Service"; Port=8085; Container="springboot-payment-service"},
    @{Name="Documents Service"; Port=8086; Container="springboot-documents-service"},
    @{Name="Chat Service"; Port=8087; Container="springboot-chat-service"},
    @{Name="Policy Search"; Port=8088; Container="springboot-policy-search-service"},
    @{Name="Dashboard Service"; Port=8089; Container="springboot-dashboard-service"},
    @{Name="Gateway"; Port=8070; Container="springboot-agent-portal-gateway"}
)

Write-Host "`nChecking container status..." -ForegroundColor Yellow
podman ps --filter "name=springboot-" --format "table {{.Names}}`t{{.Status}}`t{{.Ports}}"

Write-Host "`n==========================================" -ForegroundColor Cyan
Write-Host "Health Check Results:" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

$healthyCount = 0
$unhealthyCount = 0
$startingCount = 0

foreach ($service in $services) {
    Write-Host "`nChecking $($service.Name) (port $($service.Port))..." -ForegroundColor White
    
    # Check if container is running
    $containerStatus = podman ps --filter "name=$($service.Container)" --format "{{.Status}}"
    
    if ($containerStatus -match "starting") {
        Write-Host "  Status: STARTING (waiting for service to be ready...)" -ForegroundColor Yellow
        $startingCount++
        continue
    }
    
    if (-not $containerStatus) {
        Write-Host "  Status: NOT RUNNING" -ForegroundColor Red
        $unhealthyCount++
        continue
    }
    
    # Try health endpoint
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:$($service.Port)/actuator/health" -TimeoutSec 2 -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            $content = $response.Content | ConvertFrom-Json
            if ($content.status -eq "UP") {
                Write-Host "  Status: HEALTHY" -ForegroundColor Green
                Write-Host "  URL: http://localhost:$($service.Port)" -ForegroundColor Gray
                $healthyCount++
            } else {
                Write-Host "  Status: UNHEALTHY (status: $($content.status))" -ForegroundColor Red
                $unhealthyCount++
            }
        }
    } catch {
        Write-Host "  Status: NOT READY (connection failed)" -ForegroundColor Yellow
        Write-Host "  Error: $($_.Exception.Message)" -ForegroundColor Gray
        
        # Check logs for errors
        Write-Host "  Checking logs for errors..." -ForegroundColor Gray
        $logs = podman logs --tail 5 $service.Container 2>&1
        if ($logs -match "error|exception|failed") {
            Write-Host "  Recent errors found in logs:" -ForegroundColor Red
            $logs | Select-String -Pattern "error|exception|failed" -CaseSensitive:$false | Select-Object -First 3 | ForEach-Object {
                Write-Host "    $_" -ForegroundColor Gray
            }
        }
        $unhealthyCount++
    }
}

Write-Host "`n==========================================" -ForegroundColor Cyan
Write-Host "Summary:" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "  Healthy:   $healthyCount / 10" -ForegroundColor Green
Write-Host "  Starting:  $startingCount / 10" -ForegroundColor Yellow
Write-Host "  Unhealthy: $unhealthyCount / 10" -ForegroundColor Red

if ($startingCount -gt 0) {
    Write-Host "`nSome services are still starting. Wait 30-60 seconds and run this script again." -ForegroundColor Yellow
    Write-Host "Spring Boot services typically take 30-60 seconds to fully start." -ForegroundColor Gray
}

if ($unhealthyCount -gt 0) {
    Write-Host "`nSome services are unhealthy. Check logs with:" -ForegroundColor Red
    Write-Host "  podman logs [container-name]" -ForegroundColor Gray
}

if ($healthyCount -eq 10) {
    Write-Host "`nAll services are healthy and ready!" -ForegroundColor Green
    Write-Host "`nYou can now:" -ForegroundColor White
    Write-Host "  - Access Web UI: http://localhost:8081" -ForegroundColor Gray
    Write-Host "  - Test Gateway: http://localhost:8070" -ForegroundColor Gray
    Write-Host "  - View Zipkin: http://localhost:9411" -ForegroundColor Gray
}

Write-Host ""

# Made with Bob
