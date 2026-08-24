#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"

login() {
  local username="$1"
  local password="$2"
  curl -s -X POST "$BASE_URL/api/auth/login" \
    -H 'Content-Type: application/json' \
    -d "{\"username\":\"$username\",\"password\":\"$password\"}" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p'
}

ALICE_TOKEN="$(login alice alice123)"
BOB_TOKEN="$(login bob bob123)"
ADMIN_TOKEN="$(login admin admin123)"

curl -fsS "$BASE_URL/api/orders/10" -H "Authorization: Bearer $ALICE_TOKEN" >/dev/null
curl -fsS "$BASE_URL/api/orders/11" -H "Authorization: Bearer $ALICE_TOKEN" >/dev/null

STATUS="$(curl -s -o /dev/null -w '%{http_code}' "$BASE_URL/api/orders/secure/11" -H "Authorization: Bearer $ALICE_TOKEN")"
test "$STATUS" = "404"

curl -fsS "$BASE_URL/api/orders/secure/11" -H "Authorization: Bearer $BOB_TOKEN" >/dev/null
curl -fsS -X DELETE "$BASE_URL/api/admin/secure/users/1002" -H "Authorization: Bearer $ADMIN_TOKEN" >/dev/null

echo "Smoke test OK"
