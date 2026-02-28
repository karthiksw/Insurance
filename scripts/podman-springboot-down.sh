#!/bin/bash

# Stop all Spring Boot services and infrastructure

echo "=========================================="
echo "Stopping Spring Boot Services..."
echo "=========================================="

# Stop microservices
echo "Stopping microservices..."
podman-compose -f springboot-app.yml down

# Stop infrastructure
echo "Stopping infrastructure..."
podman-compose -f springboot-infra.yml down

echo ""
echo "=========================================="
echo "All Services Stopped!"
echo "=========================================="
echo ""
echo "To remove volumes (WARNING: This will delete all data!):"
echo "  podman volume rm mongo-data elasticsearch-data"
echo ""

# Made with Bob
