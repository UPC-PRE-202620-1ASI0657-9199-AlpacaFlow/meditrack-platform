#!/usr/bin/env bash
# End-to-end smoke test of the platform running with Docker Compose.
# Every request goes through the API Gateway, as a client would do.
#
#   docker compose up -d --build
#   ./scripts/smoke-test.sh
#
# Covers the flow that crosses microservices (and the @integration scenarios of
# notifications.feature): IAM -> Devices -> Monitoring -> Notification.
set -euo pipefail

GATEWAY="${GATEWAY:-http://localhost:8080}"
API="$GATEWAY/api/v1"
EMAIL="smoke.$(date +%s)@meditrack.com"
PASSWORD="Secret123"
JSON='Content-Type: application/json'

step() { printf '\n== %s\n' "$1"; }
fail() { printf 'FAIL: %s\n' "$1" >&2; exit 1; }
field() { python3 -c "import sys, json; print(json.load(sys.stdin)$1)"; }
expect_status() { # expect_status <expected> <actual> <description>
  [ "$2" = "$1" ] || fail "$3: expected HTTP $1, got $2"
  echo "ok  $3 -> $2"
}

step "Waiting for the API Gateway"
for _ in $(seq 1 60); do
  curl -fs "$GATEWAY/actuator/health" | grep -q '"UP"' && break
  sleep 3
done
curl -fs "$GATEWAY/actuator/health" | grep -q '"UP"' || fail "API Gateway is not UP"
echo "ok  gateway UP"

step "IAM: sign-up and sign-in (waits until the service accepts requests)"
for _ in $(seq 1 60); do
  STATUS=$(curl -s -o /dev/null -w '%{http_code}' -H "$JSON" \
    -d "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\",\"role\":\"relative\"}" "$API/authentication/sign-up")
  [ "$STATUS" = "201" ] && break
  sleep 3
done
expect_status 201 "$STATUS" "sign-up"
TOKEN=$(curl -fs -H "$JSON" -d "{\"email\":\"$EMAIL\",\"password\":\"$PASSWORD\"}" "$API/authentication/sign-in" | field '["token"]')
[ -n "$TOKEN" ] || fail "sign-in returned no token"
echo "ok  sign-in returned a JWT"
AUTH="Authorization: Bearer $TOKEN"

step "Gateway rejects requests without token"
expect_status 401 "$(curl -s -o /dev/null -w '%{http_code}' "$API/notifications")" "GET /notifications without token"

step "Devices: register a smart patch"
DEVICE_ID=$(curl -fs -H "$AUTH" -H "$JSON" -d '{"model":"MediTrack Patch v1","holderId":1}' "$API/devices" | field '["id"]')
echo "ok  device $DEVICE_ID registered"

count_alerts() { curl -fs -H "$AUTH" "$API/alerts" | python3 -c "import sys, json; print(sum(1 for a in json.load(sys.stdin) if a['deviceId'] == $DEVICE_ID))"; }
count_notifications() { curl -fs -H "$AUTH" "$API/notifications?deviceId=$DEVICE_ID" | python3 -c "import sys, json; print(len(json.load(sys.stdin)))"; }
heart_rate() { curl -s -o /dev/null -w '%{http_code}' -H "$AUTH" -H "$JSON" -d "{\"bpm\":$1}" "$API/devices/$DEVICE_ID/measurements/heart-rate"; }

step "Monitoring: measurement inside the safe range does not notify"
expect_status 201 "$(heart_rate 78)" "heart rate 78 bpm"
[ "$(count_alerts)" = "0" ] || fail "an alert was created for 78 bpm"
[ "$(count_notifications)" = "0" ] || fail "a notification was created for 78 bpm"
echo "ok  no alert and no notification"

step "Monitoring -> Notification: out-of-range measurement creates an alert and a notification"
expect_status 201 "$(heart_rate 145)" "heart rate 145 bpm"
[ "$(count_alerts)" = "1" ] || fail "expected 1 alert for 145 bpm"
NOTIFICATION=$(curl -fs -H "$AUTH" "$API/notifications?deviceId=$DEVICE_ID")
echo "$NOTIFICATION" | python3 -c "
import sys, json
n = json.load(sys.stdin)
assert len(n) == 1, n
assert n[0]['status'] == 'UNREAD' and n[0]['severity'] == 'DANGER', n
" || fail "expected 1 UNREAD notification"
echo "ok  1 alert and 1 UNREAD notification"

if [ "${SKIP_OUTAGE:-false}" != "true" ]; then
  step "Resilience: the alert is saved even if the notification service is down"
  docker compose stop notification-service >/dev/null 2>&1
  expect_status 201 "$(heart_rate 150)" "heart rate 150 bpm with notification-service stopped"
  [ "$(count_alerts)" = "2" ] || fail "the alert was not saved while notification-service was down"
  echo "ok  alert saved without notification"
  docker compose start notification-service >/dev/null 2>&1
fi

printf '\nSMOKE TEST PASSED\n'
