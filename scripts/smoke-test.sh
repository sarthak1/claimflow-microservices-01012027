#!/usr/bin/env bash
# Walks one claim through the running stack: UI proxy -> claim-service -> Kafka -> policy-service.
set -euo pipefail

base="${1:-http://localhost:4200}"

cover() {
  curl -fsS "$base/api/policies/POL-1001" | jq -r '.remainingCover | floor'
}

curl -fsS "$base/" | grep -q '<app-root'

before=$(cover)
id=$(curl -fsS "$base/api/claims" -H 'Content-Type: application/json' \
  -d '{"policyNumber":"POL-1001","description":"Smoke test","amount":1000}' | jq -r .id)
curl -fsS -X POST "$base/api/claims/$id/approve" | jq -e '.status == "APPROVED"' > /dev/null

for _ in $(seq 30); do
  after=$(cover)
  if [ "$after" -eq "$((before - 1000))" ]; then
    echo "OK: cover went from $before to $after"
    exit 0
  fi
  sleep 1
done

echo "FAILED: cover is still $after" >&2
exit 1
