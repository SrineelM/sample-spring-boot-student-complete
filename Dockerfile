# ============================================================================
# DOCKERFILE - Multi-Stage Build for Production-Ready Image
# ============================================================================
#
# Multi-stage benefits:
# 1. Builder stage: Has compiler, build tools (large image)
# 2. Runtime stage: Only JDK, application JAR (small image)
# Result: 200-300MB instead of 1GB+
#
# Layer caching:
# - Each FROM creates new base layer (cache point)
# - RUN commands are cached if input hasn't changed
# - Docker reuses cached layers during rebuild (fast builds)
#
# Security:
# - Non-root user (no sudo access in container)
# - Minimal attack surface (only runtime dependencies)
# - Health checks (Kubernetes uses for pod readiness)
#
# JVM Tuning for Containers:
# - Limited memory: -XX:+UseG1GC (better for small heaps)
# - Max pause time: -XX:MaxGCPauseMillis=200
# - Explicit heap size: -Xms512m -Xmx1024m (prevents dynamic resizing)
# - String deduplication: -XX:+UseStringDeduplication
# ============================================================================

# ============================================================================
# STAGE 1: Builder - Compile and package application
# ============================================================================
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /app

# Copy source code
COPY . .

# Build application (skip tests for speed in CI/CD)
# Using Gradle wrapper (./gradlew) for reproducible builds
RUN chmod +x ./gradlew && \
    ./gradlew clean bootJar -DskipTests=true -x test

# ============================================================================
# STAGE 2: Runtime - Minimal JDK + application only
# ============================================================================
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Security: Create non-root user (prevents container escape privilege escalation)
RUN groupadd -r appuser && \
    useradd -r -g appuser appuser

# Copy JAR from builder stage
COPY --from=builder /app/build/libs/*.jar app.jar

# Change ownership to non-root user
RUN chown appuser:appuser app.jar

# Create logs directory
RUN mkdir -p /app/logs && chown appuser:appuser /app/logs

# JVM Options for container environment:
# -XX:+UseG1GC: Garbage collection for low-latency, predictable pauses
# -XX:MaxGCPauseMillis=200: Target 200ms pause time (lower = more frequent GCs)
# -XX:+ParallelRefProcEnabled: Parallel reference processing (faster GC)
# -XX:+UseStringDeduplication: Deduplicate strings (saves memory for String-heavy apps)
# -XX:+UnlockDiagnosticVMOptions: Enable diagnostic options
# -XX:G1SummarizeRSetStatsPeriod=1: GC statistics for monitoring
# -Xms512m: Minimum heap (match -Xmx for no resizing)
# -Xmx1024m: Maximum heap (adjust based on container memory limit)
#
# NOTE: Set these in Dockerfile OR in K8s pod via JVM_OPTS env var
#       Production typically sets in pod manifest for easy tuning
ENV JVM_OPTS="-XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+ParallelRefProcEnabled -XX:+UseStringDeduplication -Xms512m -Xmx1024m"

# Switch to non-root user
USER appuser

# Expose port
EXPOSE 8080

# Health check: Kubernetes uses to determine pod readiness
# - interval: Check every 30 seconds
# - timeout: Wait 3 seconds for response
# - start-period: Wait 40 seconds before first check (app startup time)
# - retries: 3 failures = container marked unhealthy
#
# Endpoint: /actuator/health/liveness checks if app is running
#           /actuator/health/readiness checks if app is ready for requests
HEALTHCHECK --interval=30s \
    --timeout=3s \
    --start-period=40s \
    --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health/liveness || exit 1

# Run application
# Use 'exec' form (not shell form) to ensure proper signal handling (graceful shutdown)
# Signals: SIGTERM (Kubernetes sends 30 sec before SIGKILL)
ENTRYPOINT exec java ${JVM_OPTS} -jar app.jar
