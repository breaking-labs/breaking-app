#!/usr/bin/env bash
# Sends a deployment or configuration event to Dynatrace (Events API v2) and attaches it to the service,
# so Davis can relate the change to a problem and the ops agent can link problem -> change -> commit -> PR -> ticket.
#
# Usage: dynatrace-event.sh <CUSTOM_DEPLOYMENT|CUSTOM_CONFIGURATION> <title>
# Env:   DT_ENV_URL, DT_API_TOKEN (scope events.ingest), SERVICE_NAME, RELEASE_STAGE and the change fields below.
set -euo pipefail

event_type="$1"
title="$2"

if [ -z "${DT_ENV_URL:-}" ] || [ -z "${DT_API_TOKEN:-}" ]; then
  echo "DT_ENV_URL or DT_API_TOKEN not set; skipping Dynatrace event" >&2
  exit 0
fi

payload=$(jq -n \
  --arg eventType "$event_type" \
  --arg title "$title" \
  --arg selector "type(SERVICE),entityName.equals(\"${SERVICE_NAME}\")" \
  --arg name "${SERVICE_NAME} ${RELEASE_VERSION:-}" \
  --arg version "${RELEASE_VERSION:-}" \
  --arg stage "${RELEASE_STAGE:-demo}" \
  --arg product "${SERVICE_NAME}" \
  --arg project "${GITHUB_REPOSITORY:-}" \
  --arg ciLink "${GITHUB_SERVER_URL:-https://github.com}/${GITHUB_REPOSITORY:-}/actions/runs/${GITHUB_RUN_ID:-}" \
  --arg commit "${RELEASE_COMMIT:-}" \
  --arg pr "${RELEASE_PULL_REQUEST:-}" \
  --arg ticket "${RELEASE_TICKET:-}" \
  --arg revision "${CONTAINER_APP_REVISION:-}" \
  --arg previousRevision "${PREVIOUS_REVISION:-}" \
  --arg promptVersion "${PROMPT_VERSION:-}" \
  --arg model "${LLM_MODEL:-}" \
  --arg changeKind "${CHANGE_KIND:-code}" \
  --arg actor "${GITHUB_ACTOR:-}" \
  '{
    eventType: $eventType,
    title: $title,
    entitySelector: $selector,
    properties: {
      "dt.event.deployment.name": $name,
      "dt.event.deployment.version": $version,
      "dt.event.deployment.release_stage": $stage,
      "dt.event.deployment.release_product": $product,
      "dt.event.deployment.project": $project,
      "dt.event.deployment.ci_back_link": $ciLink,
      "dt.event.is_rootcause_relevant": "true",
      "change.kind": $changeKind,
      "vcs.repository": $project,
      "vcs.commit": $commit,
      "vcs.pull_request": $pr,
      "ticket.id": $ticket,
      "azure.containerapp.revision": $revision,
      "azure.containerapp.previous_revision": $previousRevision,
      "app.prompt.version": $promptVersion,
      "gen_ai.request.model": $model,
      "actor": $actor
    }
  } | .properties |= with_entries(select(.value != ""))')

curl -sS --fail-with-body --retry 4 --retry-delay 5 --retry-all-errors -X POST "${DT_ENV_URL%/}/api/v2/events/ingest" \
  -H "Authorization: Api-Token ${DT_API_TOKEN}" \
  -H "Content-Type: application/json; charset=utf-8" \
  -d "$payload"
echo
