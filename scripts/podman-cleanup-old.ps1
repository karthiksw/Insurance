# Cleanup Old Micronaut Containers and Networks
# Run this before deploying Spring Boot services

Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "Cleaning Up Old Containers and Networks..." -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan

# Stop and remove old Micronaut containers
Write-Host "`nStopping old Micronaut containers..." -ForegroundColor Yellow
$oldContainers = @(
    "mn-documents-service",
    "mn-policy-service",
    "mn-policy-search-service",
    "mn-pricing-service",
    "mn-payment-service",
    "mn-product-service",
    "mn-auth-service",
    "mn-chat-service",
    "mn-dashboard-service",
    "mn-agent-portal-gateway",
    "mn-web-vue"
)

foreach ($container in $oldContainers) {
    $exists = podman ps -a --filter "name=$container" --format "{{.Names}}"
    if ($exists) {
        Write-Host "  Removing $container..." -ForegroundColor Gray
        podman rm -f $container 2>$null
    }
}

# Stop and remove any Spring Boot containers that might be stuck
Write-Host "`nStopping any existing Spring Boot containers..." -ForegroundColor Yellow
$springbootContainers = @(
    "springboot-documents-service",
    "springboot-policy-service",
    "springboot-policy-search-service",
    "springboot-pricing-service",
    "springboot-payment-service",
    "springboot-product-service",
    "springboot-auth-service",
    "springboot-chat-service",
    "springboot-dashboard-service",
    "springboot-agent-portal-gateway",
    "springboot-web-vue"
)

foreach ($container in $springbootContainers) {
    $exists = podman ps -a --filter "name=$container" --format "{{.Names}}"
    if ($exists) {
        Write-Host "  Removing $container..." -ForegroundColor Gray
        podman rm -f $container 2>$null
    }
}

# Remove old pods
Write-Host "`nRemoving old pods..." -ForegroundColor Yellow
$pods = podman pod ls --filter "name=scripts" --format "{{.Name}}"
if ($pods) {
    foreach ($pod in $pods) {
        Write-Host "  Removing pod $pod..." -ForegroundColor Gray
        podman pod rm -f $pod 2>$null
    }
}

# Remove old networks (except infrastructure network)
Write-Host "`nCleaning up networks..." -ForegroundColor Yellow
$networks = podman network ls --filter "name=scripts" --format "{{.Name}}"
if ($networks) {
    foreach ($network in $networks) {
        Write-Host "  Removing network $network..." -ForegroundColor Gray
        podman network rm -f $network 2>$null
    }
}

Write-Host "`n==========================================" -ForegroundColor Green
Write-Host "Cleanup Complete!" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green
Write-Host "`nYou can now deploy Spring Boot services:" -ForegroundColor White
Write-Host "  .\podman-springboot-infra-up.ps1" -ForegroundColor Gray
Write-Host "  .\podman-springboot-app-up.ps1" -ForegroundColor Gray
Write-Host ""

# Made with Bob
