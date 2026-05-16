# syntax=docker/dockerfile:1.7
# Multi-Stage Build — Distroless Runtime, Non-Root, HEALTHCHECK.
# ISO 27001 A.8.7 (Container/OS minimization), A.8.28 (Secure coding),
# A.5.23 (Cloud services security). NIS2 Art. 21(2)(d).

# ===== Stage 1: Build =====
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Layer-Cache fuer Dependencies
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -DskipTests dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -ntp -DskipTests clean package && \
    cp target/task-manager-*.jar /workspace/app.jar

# ===== Stage 2: Runtime =====
FROM gcr.io/distroless/java21-debian12:nonroot
WORKDIR /app

# Non-root by default (UID 65532 in distroless:nonroot)
USER nonroot:nonroot

COPY --from=build --chown=nonroot:nonroot /workspace/app.jar /app/app.jar

EXPOSE 8080 8443

# Default ports (override via SPRING_PROFILES_ACTIVE=tls fuer 8443)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

# HEALTHCHECK ueber Actuator (Phase 5). Distroless hat kein wget/curl —
# wir nutzen Java fuer den Check, alternativ K8s liveness/readiness Probes.
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD ["java", "-cp", "/app/app.jar", "org.springframework.boot.loader.launch.JarLauncher", \
         "--actuator-health-check"]

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
