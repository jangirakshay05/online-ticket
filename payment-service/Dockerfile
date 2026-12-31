# syntax=docker/dockerfile:1

# ==========================================================
# STAGE 1: BUILD SPRING BOOT APPLICATION
# ==========================================================

# Maven and JDK 21 for compiling the application
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

# Set working directory
WORKDIR /app

# Copy parent Maven configuration
COPY pom.xml ./pom.xml

# Copy payment-service Maven configuration
COPY payment-service/pom.xml ./payment-service/pom.xml
COPY user-service/pom.xml ./user-service/pom.xml
COPY bus-ticket-service/pom.xml ./bus-ticket-service/pom.xml


# Copy application source code
COPY payment-service/src ./payment-service/src

# Build payment-service and required Maven modules
# Tests are expected to run separately in the CI pipeline
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp clean package \
    -pl payment-service \
    -am \
    -DskipTests

# ==========================================================
# STAGE 2: PRODUCTION RUNTIME
# ==========================================================

# Lightweight Java 21 runtime
FROM eclipse-temurin:21-jre-alpine AS runtime

# Application working directory
WORKDIR /app

# Create a non-root user for security
RUN addgroup -S spring && \
    adduser -S spring -G spring

# Copy the executable Spring Boot JAR
COPY --from=builder \
    --chown=spring:spring \
    /app/payment-service/target/*.jar \
    /app/app.jar

# Configure Java container memory
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Document application port
EXPOSE 8084

# Run application as non-root user
USER spring:spring

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]