#!/bin/bash

# Start Spring Boot Infrastructure Services with Podman
# This script starts MongoDB, Kafka, Elasticsearch, etc.

echo "=========================================="
echo "Starting Spring Boot Infrastructure..."
echo "=========================================="

# Check if podman-compose is available
if ! command -v podman-compose &> /dev/null; then
    echo "ERROR: podman-compose is not installed"
    echo "Install it with: pip install podman-compose"
    exit 1
fi

# Start infrastructure services
echo "Starting infrastructure services (MongoDB, Kafka, Elasticsearch, etc.)..."
podman-compose -f springboot-infra.yml up -d

# Wait for services to be healthy
echo ""
echo "Waiting for services to be ready..."
sleep 10

# Check service status
echo ""
echo "=========================================="
echo "Infrastructure Service Status:"
echo "=========================================="
podman ps --filter "name=mongo" --filter "name=kafka" --filter "name=elasticsearch" --filter "name=zipkin" --filter "name=jsreport" --filter "name=kafkamanager" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "=========================================="
echo "Infrastructure Services Started!"
echo "=========================================="
echo ""
echo "Service URLs:"
echo "  MongoDB:         mongodb://localhost:27017"
echo "  Kafka:           localhost:9092"
echo "  Kafka Manager:   http://localhost:9000"
echo "  Elasticsearch:   http://localhost:9200"
echo "  Zipkin:          http://localhost:9411"
echo "  JSReport:        http://localhost:5488"
echo ""
echo "To view logs: podman-compose -f springboot-infra.yml logs -f"
echo "To stop:      podman-compose -f springboot-infra.yml down"
echo ""

# Made with Bob
