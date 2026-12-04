#!/usr/bin/env bash
# Resolves the PR and ticket behind a commit and writes them to $GITHUB_OUTPUT.
# Ticket convention: "Fixes #123" / "Closes #123" / "Resolves #123" in the PR body, or a Jira-style key (ABC-123)
# in the PR title or branch name.
set -euo pipefail

sha="$1"
pr_json=$(gh api "repos/${GITHUB_REPOSITORY}/commits/${sha}/pulls" --jq '[.[] | select(.merged_at != null)][0] // empty' || true)

pr_number=""
ticket=""
if [ -n "$pr_json" ]; then
  pr_number=$(jq -r '.number' <<<"$pr_json")
  body=$(jq -r '.body // ""' <<<"$pr_json")
  title=$(jq -r '.title // ""' <<<"$pr_json")
  branch=$(jq -r '.head.ref // ""' <<<"$pr_json")
  ticket=$(grep -oiE '(fixes|closes|resolves) #[0-9]+' <<<"$body" | head -1 | grep -oE '[0-9]+' || true)
  if [ -n "$ticket" ]; then
    ticket="#${ticket}"
  else
    ticket=$(grep -oE '\b[A-Z][A-Z0-9]+-[0-9]+\b' <<<"${title} ${branch}" | head -1 || true)
  fi
fi

echo "pull_request=${pr_number}" >> "$GITHUB_OUTPUT"
echo "ticket=${ticket}" >> "$GITHUB_OUTPUT"
echo "Commit ${sha}: PR '${pr_number}', ticket '${ticket}'"
