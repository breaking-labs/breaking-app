#!/usr/bin/env bash
# Calls the ops agent for a command typed on an incident issue and reports the result on that issue.
# Usage: agent-command.sh <approve|reject|feedback> '<json body>'
# Env:   AGENT_URL, AGENT_TOKEN, INCIDENT, ISSUE, COMMAND, GH_TOKEN
set -euo pipefail

action="$1"
body="$2"
run_url="${GITHUB_SERVER_URL}/${GITHUB_REPOSITORY}/actions/runs/${GITHUB_RUN_ID}"
if [ -z "${AGENT_URL:-}" ] || [ -z "${AGENT_TOKEN:-}" ]; then
  gh issue comment "$ISSUE" --body "\`/${COMMAND}\` failed: AGENT_URL or AGENT_APPROVAL_TOKEN is not configured ([run](${run_url}))."
  exit 1
fi

response=$(mktemp)
# No retries: approve rolls back production, and a second call would only be refused.
status=$(curl -sS -o "$response" -w '%{http_code}' --max-time 120 -X POST \
  -H @- -H "Content-Type: application/json" --data-binary "$body" \
  "${AGENT_URL%/}/incidents/${INCIDENT}/${action}" <<<"Authorization: Bearer ${AGENT_TOKEN}") || status=000

if [[ "$status" == 2* ]]; then
  summary=$(jq -r '"Incident `\(.id)` is now **\(.status)**."' "$response")
  gh issue comment "$ISSUE" --body "\`/${COMMAND}\` done. ${summary} ([run](${run_url}))"
else
  detail=$(jq -r '.detail // empty' "$response" 2>/dev/null || true)
  gh issue comment "$ISSUE" --body "\`/${COMMAND}\` failed: HTTP ${status}${detail:+, ${detail}} ([run](${run_url}))."
  exit 1
fi
