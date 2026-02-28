#!/bin/bash

# Start Spring Boot Microservices with Podman
# This script starts all 10 Spring Boot microservices

echo "=========================================="
echo "Starting Spring Boot Microservices..."
echo "=========================================="

# Check if podman-compose is available
if ! command -v podman-compose &> /dev/null; then
    echo "ERROR: podman-compose is not installed"
    echo "Install it with: pip install podman-compose"
    exit 1
fi

# Check if infrastructure is running
echo "Checking infrastructure services..."
if ! podman ps | grep -q "mongo"; then
    echo "WARNING: MongoDB is not running!"
    echo "Start infrastructure first: ./podman-springboot-infra-up.sh"
    read -p "Continue anyway? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        exit 1
    fi
fi

# Build and start microservices
echo ""
echo "Building and starting Spring Boot microservices..."
podman-compose -f springboot-app.yml up -d --build

# Wait for services to start
echo ""
echo "Waiting for services to start (this may take 1-2 minutes)..."
sleep 30

# Check service status
echo ""
echo "=========================================="
echo "Microservice Status:"
echo "=========================================="
podman ps --filter "name=springboot-" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "=========================================="
echo "Spring Boot Microservices Started!"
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
echo "Health Check URLs (add /actuator/health to any service):"
echo "  Example: http://localhost:8080/actuator/health"
echo ""
echo "To view logs:     podman-compose -f springboot-app.yml logs -f [service-name]"
echo "To stop:          podman-compose -f springboot-app.yml down"
echo "To restart:       podman-compose -f springboot-app.yml restart [service-name]"
echo ""

# Made with Bob
