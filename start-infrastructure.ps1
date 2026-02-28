# Start Infrastructure for Product Service Testing
# This script starts MongoDB, Eureka Server, and Zipkin using Podman on Windows

Write-Host "=== Starting Infrastructure Containers ===" -ForegroundColor Cyan
Write-Host ""

# Function to check if container exists
function Test-ContainerExists {
    param([string]$ContainerName)
    $result = podman ps -a --filter "name=$ContainerName" --format "{{.Names}}"
    return $result -eq $ContainerName
}

# Function to check if container is running
function Test-ContainerRunning {
    param([string]$ContainerName)
    $result = podman ps --filter "name=$ContainerName" --format "{{.Names}}"
    return $result -eq $ContainerName
}

# Function to start or create container
function Start-Container {
    param(
        [string]$Name,
        [string]$Image,
        [string]$Port,
        [string]$Description
    )
    
    Write-Host "Starting $Description..." -NoNewline
    
    if (Test-ContainerRunning $Name) {
        Write-Host " Already running!" -ForegroundColor Green
        return $true
    }
    
    if (Test-ContainerExists $Name) {
        Write-Host " Starting existing container..." -NoNewline
        try {
            podman start $Name | Out-Null
            Write-Host " Done!" -ForegroundColor Green
            return $true
        } catch {
            Write-Host " Failed!" -ForegroundColor Red
            Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
            return $false
        }
    } else {
        Write-Host " Creating new container..." -NoNewline
        try {
            podman run -d -p $Port --name $Name $Image | Out-Null
            Write-Host " Done!" -ForegroundColor Green
            return $true
        } catch {
            Write-Host " Failed!" -ForegroundColor Red
            Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
            return $false
        }
    }
}

# Check if Podman is installed
Write-Host "Checking Podman installation..." -NoNewline
try {
    $podmanVersion = podman --version
    Write-Host " Found: $podmanVersion" -ForegroundColor Green
} catch {
    Write-Host " Not found!" -ForegroundColor Red
    Write-Host "Please install Podman Desktop from: https://podman-desktop.io/" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# Start containers
$success = $true

$success = $success -and (Start-Container `
    -Name "mongodb" `
    -Image "docker.io/library/mongo:4.4" `
    -Port "27017:27017" `
    -Description "MongoDB")

$success = $success -and (Start-Container `
    -Name "eureka-server" `
    -Image "docker.io/springcloud/eureka" `
    -Port "8761:8761" `
    -Description "Eureka Server")

$success = $success -and (Start-Container `
    -Name "zipkin" `
    -Image "docker.io/openzipkin/zipkin" `
    -Port "9411:9411" `
    -Description "Zipkin")

Write-Host ""

if ($success) {
    Write-Host "=== All containers started successfully! ===" -ForegroundColor Green
    Write-Host ""
    
    # Wait for services to be ready
    Write-Host "Waiting for services to be ready (30 seconds)..." -NoNewline
    Start-Sleep -Seconds 30
    Write-Host " Done!" -ForegroundColor Green
    Write-Host ""
    
    # Display container status
    Write-Host "=== Container Status ===" -ForegroundColor Cyan
    podman ps --filter "name=mongodb" --filter "name=eureka-server" --filter "name=zipkin" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
    Write-Host ""
    
    # Display access URLs
    Write-Host "=== Service URLs ===" -ForegroundColor Cyan
    Write-Host "MongoDB:      " -NoNewline
    Write-Host "mongodb://localhost:27017" -ForegroundColor Yellow
    Write-Host "Eureka:       " -NoNewline
    Write-Host "http://localhost:8761" -ForegroundColor Yellow
    Write-Host "Zipkin:       " -NoNewline
    Write-Host "http://localhost:9411" -ForegroundColor Yellow
    Write-Host ""
    
    # Test connectivity
    Write-Host "=== Testing Connectivity ===" -ForegroundColor Cyan
    
    Write-Host "Testing Eureka... " -NoNewline
    try {
        $null = Invoke-WebRequest -Uri "http://localhost:8761" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        Write-Host "OK" -ForegroundColor Green
    } catch {
        Write-Host "Failed (may need more time to start)" -ForegroundColor Yellow
    }
    
    Write-Host "Testing Zipkin... " -NoNewline
    try {
        $null = Invoke-WebRequest -Uri "http://localhost:9411" -UseBasicParsing -TimeoutSec 5 -ErrorAction Stop
        Write-Host "OK" -ForegroundColor Green
    } catch {
        Write-Host "Failed (may need more time to start)" -ForegroundColor Yellow
    }
    
    Write-Host ""
    Write-Host "Infrastructure is ready! You can now build and run the product-service." -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Cyan
    Write-Host "1. cd product-service" -ForegroundColor White
    Write-Host "2. mvn clean package" -ForegroundColor White
    Write-Host "3. java -jar target\product-service-1.0.jar" -ForegroundColor White
    Write-Host ""
    
} else {
    Write-Host "=== Some containers failed to start ===" -ForegroundColor Red
    Write-Host "Please check the errors above and try again." -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Troubleshooting tips:" -ForegroundColor Cyan
    Write-Host "1. Ensure Podman Desktop is running" -ForegroundColor White
    Write-Host "2. Check if ports are already in use: netstat -ano | findstr :27017" -ForegroundColor White
    Write-Host "3. Try removing existing containers: podman rm -f mongodb eureka-server zipkin" -ForegroundColor White
    Write-Host "4. Check Podman logs: podman logs <container-name>" -ForegroundColor White
    exit 1
}

# Made with Bob
