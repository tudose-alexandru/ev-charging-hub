#!/usr/bin/env bash

set -euo pipefail

BASE_URL="http://localhost:8072/reservation/reservations/1"

echo "==> Checking gateway endpoint: $BASE_URL"
if ! curl -sI "$BASE_URL" >/dev/null; then
  echo "Gateway not reachable at $BASE_URL. Is docker-compose up?" >&2
  exit 1
fi

HDRS=$(curl -sI "$BASE_URL" | tr -d '\r')
STATUS=$(echo "$HDRS" | awk 'BEGIN{IGNORECASE=1} /^HTTP\//{print $2}')
API_VERSION=$(echo "$HDRS" | awk 'BEGIN{IGNORECASE=1} /^X-API-Version:/{print $2}')

STATUS=${STATUS:-"-"}
API_VERSION=${API_VERSION:-"(missing)"}

echo "Status=$STATUS, X-API-Version=$API_VERSION"

echo "Done. Tip: docker logs -f gatewayserver"
