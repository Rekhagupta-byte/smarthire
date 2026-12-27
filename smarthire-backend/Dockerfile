# Multi-stage Dockerfile for SmartHire Spring Boot Backend
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S smarthire && adduser -S smarthire -G smarthire
COPY --from=builder /app/target/*.jar app.jar
RUN mkdir -p /app/uploads/resumes && chown -R smarthire:smarthire /app
USER smarthire

EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
