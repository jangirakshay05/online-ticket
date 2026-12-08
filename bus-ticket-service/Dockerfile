# Stage 1: Build bus-ticket-service from parent context
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app

# Copy parent and module pom files
COPY pom.xml .
COPY user-service/pom.xml ./user-service/
COPY bus-ticket-service/pom.xml ./bus-ticket-service/

# Copy source code and build only bus-ticket-service
COPY bus-ticket-service/src ./bus-ticket-service/src
RUN mvn clean package -pl bus-ticket-service -DskipTests

# Stage 2: Lightweight Production Runtime (JRE 21)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=builder /app/bus-ticket-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
