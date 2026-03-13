
# Chroniq 1.0.0

Standalone Quartz Control Plane (Aggregator-ready architecture).

## Features
- Smart JDBC auto-detection
- Auto-DDL (disable via config)
- Execution tracking listener
- Cluster-ready design
- REST API at /chroniq-ui/api
- Java 17 / Spring Boot 3+

## Build

mvn clean install

## Access UI API

GET /chroniq-ui/api/today-count
