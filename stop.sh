#!/bin/bash

echo "Stopping Backend Assignment..."

# Stop Docker containers
echo "Stopping Docker containers..."
docker-compose down

echo "All services stopped"
