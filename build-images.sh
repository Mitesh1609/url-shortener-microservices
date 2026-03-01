#!/bin/bash
# build-images.sh

echo "Building Docker images..."

# Eureka Server
echo "Building eureka-server..."
cd eureka-server
docker build -t urlshortener/eureka-server:latest .
cd ..

# URL Service
echo "Building url-service..."
cd url-shortener
docker build -t urlshortener/url-service:latest .
cd ..

# Analytics Service
echo "Building analytics-service..."
cd analytics-worker
docker build -t urlshortener/analytics-service:latest .
cd ..

# Rate Limiter Service
echo "Building rate-limiter-service..."
cd rate-limiter-service
docker build -t urlshortener/rate-limiter-service:latest .
cd ..

# API Gateway
echo "Building api-gateway..."
cd api-gateway
docker build -t urlshortener/api-gateway:latest .
cd ..

echo "✅ All images built successfully!"
docker images | grep urlshortener