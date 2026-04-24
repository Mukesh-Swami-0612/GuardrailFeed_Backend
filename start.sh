#!/bin/bash

echo " Starting Backend Assignment..."

# Start Docker containers
echo "Starting Docker containers..."
docker-compose up -d

# Wait for containers to be ready
echo " Waiting for PostgreSQL and Redis to be ready..."
sleep 5

# Build the application
echo "Building the application..."
mvn clean install -DskipTests

# Run the application
echo "▶Starting Spring Boot application..."
mvn spring-boot:run
