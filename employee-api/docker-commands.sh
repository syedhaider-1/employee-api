#!/bin/bash
# ============================================================
#  Employee API — Docker Commands Reference
# ============================================================

# ─── OPTION 1: Using Docker Compose (Recommended) ───────────

# Build and start the container
docker-compose up --build

# Start in background (detached mode)
docker-compose up --build -d

# Stop the container
docker-compose down

# View logs
docker-compose logs -f

# Restart
docker-compose restart


# ─── OPTION 2: Using Docker directly ────────────────────────

# Build the image
docker build -t employee-api:1.0 .

# Run the container
docker run -d \
  --name employee-api-container \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=default \
  employee-api:1.0

# View running containers
docker ps

# View logs
docker logs -f employee-api-container

# Stop the container
docker stop employee-api-container

# Remove the container
docker rm employee-api-container

# Remove the image
docker rmi employee-api:1.0


# ─── ACCESS THE API ──────────────────────────────────────────

# API Base URL
# http://localhost:8080/api/v1/employees

# H2 Database Console
# http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:employeedb
# Username: sa | Password: (empty)


# ─── VERIFY IT IS RUNNING ────────────────────────────────────

# Test the API
curl http://localhost:8080/api/v1/employees

# Expected response:
# {"success":true,"message":"Employees retrieved successfully (4 found)","data":[...]}
