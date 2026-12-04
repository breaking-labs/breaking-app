#!/bin/sh
set -e

# Dynatrace ingests OTLP at https://<env>.live.dynatrace.com/api/v2/otlp. Without an endpoint, keep the agent quiet.
if [ -z "${OTEL_EXPORTER_OTLP_ENDPOINT}" ]; then
  export OTEL_SDK_DISABLED=true
fi

release_attributes="service.version=${APP_RELEASE_VERSION}"
[ -n "${APP_RELEASE_COMMIT}" ] && release_attributes="${release_attributes},vcs.ref.head.revision=${APP_RELEASE_COMMIT}"
[ -n "${APP_RELEASE_PULL_REQUEST}" ] && release_attributes="${release_attributes},vcs.change.id=${APP_RELEASE_PULL_REQUEST}"
[ -n "${PROMPT_VERSION}" ] && release_attributes="${release_attributes},app.prompt.version=${PROMPT_VERSION}"
[ -n "${LLM_MODEL}" ] && release_attributes="${release_attributes},gen_ai.request.model=${LLM_MODEL}"
export OTEL_RESOURCE_ATTRIBUTES="${release_attributes}${OTEL_RESOURCE_ATTRIBUTES:+,${OTEL_RESOURCE_ATTRIBUTES}}"

exec java -javaagent:/otel/opentelemetry-javaagent.jar ${JAVA_OPTS} -jar /app/app.jar
