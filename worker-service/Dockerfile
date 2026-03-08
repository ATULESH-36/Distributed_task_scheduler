# Dockerfile for Worker Service
FROM maven:3.8.1-openjdk-11 AS builder

WORKDIR /build

# Copy common models and build it
COPY common-models /build/common-models
RUN cd common-models && mvn clean install -DskipTests

# Copy worker service and build it
COPY worker-service /build/worker-service
RUN cd worker-service && mvn clean package -DskipTests

# Runtime stage
FROM openjdk:11-jre-slim

WORKDIR /app

# Create logs directory
RUN mkdir -p /app/logs

# Copy the jar from builder
COPY --from=builder /build/worker-service/target/worker-service-1.0.0.jar /app/app.jar

# Expose port
EXPOSE 8081

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8081/actuator/health || exit 1

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
