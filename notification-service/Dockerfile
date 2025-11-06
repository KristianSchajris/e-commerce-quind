# ================================
# STAGE 1: Build Stage
# ================================
FROM maven:3.9.9-eclipse-temurin-21 AS builder

# Set working directory
WORKDIR /app

# No extra OS packages needed in build stage

# Do NOT copy Maven wrapper; use Maven from the image

# Copy dependency files first for better caching (changes less frequently than source code)
COPY pom.xml ../pom.xml
COPY notification-service/pom.xml ./pom.xml

# Download dependencies (this layer will be cached unless pom.xml changes)
RUN mvn -B -f ./pom.xml dependency:go-offline

# Copy source code (changes most frequently)
COPY notification-service/src ./src

# Build the application
RUN mvn -B -f ./pom.xml clean package -DskipTests

# ================================
# STAGE 2: Runtime Stage
# ================================
FROM eclipse-temurin:21-jre-alpine

# Set working directory
WORKDIR /app

# Install runtime dependencies (changes rarely)
RUN apk add --no-cache curl

# Create non-root user (changes rarely)
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Change ownership of the directory first
RUN chown -R appuser:appgroup /app

# Copy the built jar from builder stage with correct ownership
COPY --from=builder --chown=appuser:appgroup /app/target/*.jar app.jar

# Switch to non-root user
USER appuser

# Environment variables with defaults (changes occasionally)
ENV SERVER_PORT=8083
ENV SPRING_PROFILES_ACTIVE=docker
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+UseStringDeduplication"

# Health check configuration
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:${SERVER_PORT}/actuator/health || exit 1

# Expose port
EXPOSE ${SERVER_PORT}

# Application entrypoint
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]