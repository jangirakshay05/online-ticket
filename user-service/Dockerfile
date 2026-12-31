# syntax=docker/dockerfile:1

# ==========================================================
# STAGE 1: BUILD USER SERVICE
# ==========================================================

# Maven + JDK 21 for building the application
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

# Set application working directory
WORKDIR /app

# Copy parent Maven POM
COPY pom.xml ./pom.xml

# Copy all Maven module POM files
# Required for Maven multi-module reactor
COPY user-service/pom.xml ./user-service/pom.xml
COPY bus-ticket-service/pom.xml ./bus-ticket-service/pom.xml
COPY payment-service/pom.xml ./payment-service/pom.xml

# Copy User Service source code
COPY user-service/src ./user-service/src

# Build only User Service and its required dependencies
# Maven dependencies are cached between Docker builds
# Tests should be executed separately in CI pipeline
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp clean package \
    -pl user-service \
    -am \
    -DskipTests


# ==========================================================
# STAGE 2: PRODUCTION RUNTIME
# ==========================================================

# Lightweight Java 21 runtime
FROM eclipse-temurin:21-jre-alpine AS runtime

# Set working directory
WORKDIR /app

# Create a dedicated non-root user
RUN addgroup -S spring && \
    adduser -S spring -G spring

# Copy executable JAR from builder stage
COPY --from=builder \
    --chown=spring:spring \
    /app/user-service/target/*.jar \
    /app/app.jar

# Run application with non-root privileges
USER spring:spring

# Expose User Service port
EXPOSE 8081

# Configure JVM container memory
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]