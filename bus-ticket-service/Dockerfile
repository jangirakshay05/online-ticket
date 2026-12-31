# syntax=docker/dockerfile:1

# ==========================================
# STAGE 1: BUILD APPLICATION
# ==========================================

FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copy parent Maven POM
COPY pom.xml ./pom.xml

# Copy all child module POM files
COPY user-service/pom.xml ./user-service/pom.xml
COPY bus-ticket-service/pom.xml ./bus-ticket-service/pom.xml
COPY payment-service/pom.xml ./payment-service/pom.xml

# Copy bus-ticket-service source code
COPY bus-ticket-service/src ./bus-ticket-service/src

# Build selected module and required dependencies
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp clean package \
    -pl bus-ticket-service \
    -am \
    -DskipTests


# ==========================================
# STAGE 2: PRODUCTION RUNTIME
# ==========================================

FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Create non-root application user
RUN addgroup -S spring && \
    adduser -S spring -G spring

# Copy executable JAR from builder
COPY --from=builder \
    --chown=spring:spring \
    /app/bus-ticket-service/target/*.jar \
    /app/app.jar

# Run application as non-root user
USER spring:spring

# Spring Boot application port
EXPOSE 8082

# Configure JVM container memory
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]