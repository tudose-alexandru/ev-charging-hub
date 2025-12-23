#!/usr/bin/env bash

set -euo pipefail

BASE_URL="http://localhost:8072/billing/invoices"

echo "==> Checking gateway endpoint: $BASE_URL"
if ! curl -sI "$BASE_URL" >/dev/null; then
  echo "Gateway not reachable at $BASE_URL. Is docker-compose up?" >&2
  exit 1
fi

extract_headers() {
  awk '
    BEGIN{IGNORECASE=1}
    /^HTTP\//{print; next}
    /^x-ratelimit-limit:/{print; next}
    /^x-ratelimit-remaining:/{print; next}
    /^x-ratelimit-reset:/{print; next}
    /^retry-after:/{print; next}
  '
}

print_headers() {
  local desc="$1"; shift
  echo -e "\n--- $desc ---"
  "$@" -i 2>/dev/null | extract_headers
}

print_headers "No token (anonymous)" \
  curl -s "$BASE_URL"

print_headers "With token X-RateLimit-Token: user-123" \
  curl -s -H "X-RateLimit-Token: user-123" "$BASE_URL"

print_headers "Blank token header (treated as anonymous)" \
  curl -s -H "X-RateLimit-Token:" "$BASE_URL"


reset=$(curl -sI "$BASE_URL" | awk -F": " 'BEGIN{IGNORECASE=1} /^X-RateLimit-Reset:/{gsub("\r","",$2); print $2}')
now=$(date +%s)
if [[ -n "${reset:-}" ]]; then
  diff=$((reset - now))
  echo -e "\nX-RateLimit-Reset is $diff seconds ahead."
else
  echo -e "\nCould not read X-RateLimit-Reset header."
fi


echo -e "\n=== Stress test (token = user-123) ==="
echo "Trimit 20 request-uri rapid, afișez Remaining de fiecare dată."

TOKEN="user-123"
MAX=20


for i in $(seq 1 $MAX); do
  RES=$(curl -sI -H "X-RateLimit-Token: $TOKEN" "$BASE_URL" | tr -d '\r')

  STATUS=$(echo "$RES" | awk 'BEGIN{IGNORECASE=1} /^HTTP\//{print $2}')
  LIMIT=$(echo "$RES" | awk 'BEGIN{IGNORECASE=1} /^X-RateLimit-Limit:/{print $2}')
  REMAIN=$(echo "$RES" | awk 'BEGIN{IGNORECASE=1} /^X-RateLimit-Remaining:/{print $2}')
  RESET=$(echo "$RES" | awk 'BEGIN{IGNORECASE=1} /^X-RateLimit-Reset:/{print $2}')
  RETRY=$(echo "$RES" | awk 'BEGIN{IGNORECASE=1} /^Retry-After:/{print $2}')

  STATUS=${STATUS:-"-"}
  LIMIT=${LIMIT:-"-"}
  REMAIN=${REMAIN:-"-"}
  RESET=${RESET:-"-"}
  RETRY=${RETRY:-"-"}

  printf "[%2d] Status=%s, Limit=%s, Remaining=%s, Reset=%s" "$i" "$STATUS" "$LIMIT" "$REMAIN" "$RESET"

  if [[ "$STATUS" == "429" ]]; then
    printf "  --> TOO MANY REQUESTS (Retry-After=%s)\n" "$RETRY"
    break
  else
    printf "\n"
  fi
done

echo -e "\nDone. Tail logs via: docker logs -f gatewayserver"
