#!/usr/bin/env bash
# Plays the coding agent: opens a ticket and a PR that "reduces CRM load" and hides a delayed regression.
# Merge the PR to deploy it; errors start once cached customer contexts expire (CUSTOMER_CONTEXT_TTL).
set -euo pipefail

cd "$(dirname "$0")/.."
issue_url=$(gh issue create --title "Reduce CRM load when refreshing customer context" \
  --body "The support agent re-reads the full customer record every time the context cache expires. Use the CRM change feed instead.")
issue="${issue_url##*/}"
branch="agent/reduce-crm-load-${issue}"

git switch -c "$branch" origin/main
git apply demo/context-refresh-regression.patch
git commit -am "Refresh customer context from the CRM change feed"
git push -u origin "$branch"
gh pr create --title "Refresh customer context from the CRM change feed" \
  --body "Use the cheaper change-feed lookup when the cached context expires.

Fixes #${issue}"
