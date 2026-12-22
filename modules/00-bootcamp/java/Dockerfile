# syntax=docker/dockerfile:1.7
# ---------------------------------------------------------------------------
# Module 0 bootcamp - Java track (Spring Boot + Spring AI). Multi-stage build:
#   1. build    - Maven compiles and packages the jar, then splits it into layers
#   2. runtime  - JRE only (no JDK, no Maven), layered for fast rebuilds, non-root user
# Tests run in CI before the image is built (see .github/workflows), not inside it.
# ---------------------------------------------------------------------------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Dependencies first: cached until pom.xml changes.
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests \
 && java -Djarmode=tools -jar target/bootcamp-java.jar extract --layers --launcher --destination target/extracted

FROM eclipse-temurin:21-jre AS runtime
LABEL org.opencontainers.image.title="bootcamp-java" \
      org.opencontainers.image.description="RAG course Module 0 - Spring Boot + Spring AI service"
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/* \
 && groupadd --system --gid 10001 app \
 && useradd --system --uid 10001 --gid app --no-create-home --shell /usr/sbin/nologin app
WORKDIR /app
# Least-frequently-changing layers first, so a code change only rebuilds the last layer.
COPY --from=build /build/target/extracted/dependencies/ ./
COPY --from=build /build/target/extracted/spring-boot-loader/ ./
COPY --from=build /build/target/extracted/snapshot-dependencies/ ./
COPY --from=build /build/target/extracted/application/ ./
USER app
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
HEALTHCHECK --interval=10s --timeout=3s --start-period=30s --retries=3 \
  CMD ["curl", "-fsS", "http://127.0.0.1:8080/health"]
ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
