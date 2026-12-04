#!/usr/bin/env bash
# Sends steady chat traffic from a pool of customers so error-rate changes are visible in Dynatrace.
# Usage: scripts/loadgen.sh [base-url] [requests-per-second] [customers]
set -euo pipefail

base_url="${1:-http://localhost:8080}"
rps="${2:-2}"
customers="${3:-50}"
messages=("Where is my order?" "I want to return a jacket" "Can I change my delivery address?" "Do you ship to Portugal?")

while true; do
  for _ in $(seq "$rps"); do
    customer="c-$((1000 + RANDOM % customers))"
    message="${messages[$((RANDOM % ${#messages[@]}))]}"
    curl -s -o /dev/null -w "%{http_code} ${customer}\n" -X POST "${base_url}/api/chat" \
      -H 'Content-Type: application/json' \
      -d "{\"customerId\": \"${customer}\", \"message\": \"${message}\"}" &
  done
  wait
  sleep 1
done
