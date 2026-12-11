#!/usr/bin/env bash
# Tells the ticket that its change reached production, so the ticket shows where it shipped.
# Usage: ticket-comment.sh <ticket> <message>. Only GitHub issues of this repository (#12); other refs are skipped.
set -euo pipefail

ticket="${1:-}"
message="$2"
case "$ticket" in
  \#[0-9]*) ;;
  *) echo "ticket '${ticket}' is not an issue of ${GITHUB_REPOSITORY}; not commenting"; exit 0 ;;
esac
gh issue comment "${ticket#\#}" --body "${message}

[Run](${GITHUB_SERVER_URL}/${GITHUB_REPOSITORY}/actions/runs/${GITHUB_RUN_ID})" ||
  echo "::warning::could not comment on ${ticket}"
