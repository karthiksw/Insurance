#!/bin/bash

# Health Check Script for Spring Boot Services
# Works on Git Bash (MINGW64) on Windows

echo "=========================================="
echo "Spring Boot Services - Health Check"
echo "=========================================="
echo ""

# Function to check health
check_health() {
    local service=$1
    local port=$2
    local response=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:${port}/actuator/health 2>/dev/null)
    
    if [ "$response" = "200" ]; then
        echo "✓ $service (port $port): HEALTHY (HTTP $response)"
        return 0
    elif [ "$response" = "000" ]; then
        echo "✗ $service (port $port): NOT RESPONDING"
        return 1
    else
        echo "✗ $service (port $port): UNHEALTHY (HTTP $response)"
        return 1
    fi
}

# Check all services
healthy=0
total=10

check_health "Product Service" 8080 && ((healthy++))
check_health "Pricing Service" 8082 && ((healthy++))
check_health "Auth Service" 8083 && ((healthy++))
check_health "Policy Service" 8084 && ((healthy++))
check_health "Payment Service" 8085 && ((healthy++))
check_health "Documents Service" 8086 && ((healthy++))
check_health "Chat Service" 8087 && ((healthy++))
check_health "Policy Search Service" 8088 && ((healthy++))
check_health "Dashboard Service" 8089 && ((healthy++))
check_health "Agent Portal Gateway" 8070 && ((healthy++))

echo ""
echo "=========================================="
echo "Summary: $healthy/$total services are healthy"
echo "=========================================="

if [ $healthy -eq $total ]; then
    echo "✓ All services are running properly!"
    exit 0
else
    echo "✗ Some services are not healthy. Check logs with:"
    echo "  podman-compose -f docker-compose-springboot.yml logs -f [service-name]"
    exit 1
fi

# Made with Bob