#!/bin/bash

# Rebuild and Redeploy Spring Boot Microservices with Podman
# This script works on Git Bash (MINGW64) on Windows

echo "=========================================="
echo "Spring Boot Services - Rebuild & Redeploy"
echo "=========================================="

# Check if podman-compose is available
if ! command -v podman-compose &> /dev/null; then
    echo "ERROR: podman-compose is not installed"
    echo "Install it with: pip install podman-compose"
    exit 1
fi

# Navigate to project root
cd "$(dirname "$0")/.." || exit 1

echo ""
echo "Step 1: Stopping existing Spring Boot services..."
podman-compose -f docker-compose-springboot.yml stop \
    product-service \
    pricing-service \
    auth-service \
    policy-service \
    payment-service \
    documents-service \
    chat-service \
    policy-search-service \
    dashboard-service \
    agent-portal-gateway \
    web-vue

echo ""
echo "Step 2: Removing existing containers..."
podman-compose -f docker-compose-springboot.yml rm -f \
    product-service \
    pricing-service \
    auth-service \
    policy-service \
    payment-service \
    documents-service \
    chat-service \
    policy-search-service \
    dashboard-service \
    agent-portal-gateway \
    web-vue

echo ""
echo "Step 3: Building Maven projects (this may take several minutes)..."
mvn clean package -DskipTests -T 4

if [ $? -ne 0 ]; then
    echo "ERROR: Maven build failed!"
    exit 1
fi

echo ""
echo "Step 4: Rebuilding Docker images..."
podman-compose -f docker-compose-springboot.yml build --no-cache \
    product-service \
    pricing-service \
    auth-service \
    policy-service \
    payment-service \
    documents-service \
    chat-service \
    policy-search-service \
    dashboard-service \
    agent-portal-gateway \
    web-vue

if [ $? -ne 0 ]; then
    echo "ERROR: Image build failed!"
    exit 1
fi

echo ""
echo "Step 5: Starting services..."
podman-compose -f docker-compose-springboot.yml up -d \
    product-service \
    pricing-service \
    auth-service \
    policy-service \
    payment-service \
    documents-service \
    chat-service \
    policy-search-service \
    dashboard-service \
    agent-portal-gateway \
    web-vue

echo ""
echo "Step 6: Waiting for services to start (60 seconds)..."
sleep 60

# Check service status
echo ""
echo "=========================================="
echo "Service Status:"
echo "=========================================="
podman ps --filter "name=springboot-" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "=========================================="
echo "Health Check Results:"
echo "=========================================="

# Function to check health
check_health() {
    local service=$1
    local port=$2
    local response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:${port}/actuator/health 2>/dev/null)
    if [ "$response" = "200" ]; then
        echo "✓ $service (port $port): HEALTHY (HTTP $response)"
    elif [ "$response" = "000" ]; then
        echo "✗ $service (port $port): NOT RESPONDING"
    else
        echo "✗ $service (port $port): UNHEALTHY (HTTP $response)"
    fi
}

check_health "Product Service" 8080
check_health "Pricing Service" 8082
check_health "Auth Service" 8083
check_health "Policy Service" 8084
check_health "Payment Service" 8085
check_health "Documents Service" 8086
check_health "Chat Service" 8087
check_health "Policy Search Service" 8088
check_health "Dashboard Service" 8089
check_health "Agent Portal Gateway" 8070

echo ""
echo "=========================================="
echo "Rebuild & Redeploy Complete!"
echo "=========================================="
echo ""
echo "Service URLs:"
echo "  Product Service:        http://localhost:8080"
echo "  Pricing Service:        http://localhost:8082"
echo "  Auth Service:           http://localhost:8083"
echo "  Policy Service:         http://localhost:8084"
echo "  Payment Service:        http://localhost:8085"
echo "  Documents Service:      http://localhost:8086"
echo "  Chat Service:           http://localhost:8087"
echo "  Policy Search Service:  http://localhost:8088"
echo "  Dashboard Service:      http://localhost:8089"
echo "  Agent Portal Gateway:   http://localhost:8070"
echo "  Web UI (Vue):           http://localhost:8081"
echo ""
echo "Useful Commands:"
echo "  View logs:     podman-compose -f docker-compose-springboot.yml logs -f [service-name]"
echo "  Restart:       podman-compose -f docker-compose-springboot.yml restart [service-name]"
echo "  Stop all:      podman-compose -f docker-compose-springboot.yml down"
echo ""

# Made with Bob