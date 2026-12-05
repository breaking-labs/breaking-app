# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src src
RUN mvn -B -q package -DskipTests

ARG OTEL_JAVA_AGENT_VERSION=2.34.0
RUN mvn -B -q dependency:copy \
    -Dartifact=io.opentelemetry.javaagent:opentelemetry-javaagent:${OTEL_JAVA_AGENT_VERSION} \
    -DoutputDirectory=/src/otel -Dmdep.stripVersion=true

FROM eclipse-temurin:21-jre
RUN useradd --system --uid 10001 app
WORKDIR /app

# Release identity is baked into the image so every span, log and deployment event carries the same IDs.
ARG APP_RELEASE_VERSION=local
ARG APP_RELEASE_COMMIT=
ARG APP_RELEASE_PULL_REQUEST=
ARG APP_RELEASE_TICKET=
ENV APP_RELEASE_VERSION=${APP_RELEASE_VERSION} \
    APP_RELEASE_COMMIT=${APP_RELEASE_COMMIT} \
    APP_RELEASE_PULL_REQUEST=${APP_RELEASE_PULL_REQUEST} \
    APP_RELEASE_TICKET=${APP_RELEASE_TICKET} \
    OTEL_SERVICE_NAME=breaking-app \
    OTEL_EXPORTER_OTLP_PROTOCOL=http/protobuf \
    OTEL_EXPORTER_OTLP_METRICS_TEMPORALITY_PREFERENCE=delta

COPY --from=build /src/otel/opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar
COPY --from=build /src/target/breaking-app.jar /app/app.jar
COPY docker/entrypoint.sh /app/entrypoint.sh
RUN chmod 0755 /app/entrypoint.sh

USER 10001
EXPOSE 8080
ENTRYPOINT ["/app/entrypoint.sh"]
