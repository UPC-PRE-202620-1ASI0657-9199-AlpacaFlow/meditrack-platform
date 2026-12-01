#!/usr/bin/env bash
# Loads demo data for the presentation into a running platform (docker compose up -d --build).
# Everything is created through the API Gateway, with the same endpoints the web application uses.
#
#   ./scripts/seed-demo.sh
#
# Then open http://localhost:4200 and log in with the accounts printed at the end.
# To start again from an empty database: docker compose down -v && docker compose up -d
set -euo pipefail

GATEWAY="${GATEWAY:-http://localhost:8080}"
API="$GATEWAY/api/v1"
JSON='Content-Type: application/json'
PASSWORD="Demo1234"
ADMIN_EMAIL="ana.torres@clinicasanpablo.pe"
RELATIVE_EMAIL="lucia.perez@gmail.com"
TOKEN=""

field() { python3 -c "import sys, json; print(json.load(sys.stdin)$1)"; }
post() { # post <path> <json body>, authorized with $TOKEN when it is set
  if [ -n "$TOKEN" ]; then
    curl -fs -H "$JSON" -H "Authorization: Bearer $TOKEN" -d "$2" "$API$1"
  else
    curl -fs -H "$JSON" -d "$2" "$API$1"
  fi
}

echo "Waiting for the API Gateway..."
for _ in $(seq 1 60); do curl -fs "$GATEWAY/actuator/health" | grep -q '"UP"' && break; sleep 3; done

if post /authentication/sign-in "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$PASSWORD\"}" >/dev/null 2>&1; then
  echo "Demo data already loaded (to reset: docker compose down -v && docker compose up -d)"
  exit 0
fi

# 1. Clinic administrator: IAM creates the user and, through its ACL, the organization and the admin
echo "Clinic and administrator..."
ADMIN=""
for _ in $(seq 1 60); do
  ADMIN=$(post /authentication/sign-up "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$PASSWORD\",\"role\":\"admin\",\"firstName\":\"Ana\",\"lastName\":\"Torres\",\"organizationName\":\"Clínica San Pablo\",\"organizationType\":\"clinic\"}") && break
  sleep 3
done
[ -n "$ADMIN" ] || { echo "Could not create the clinic administrator" >&2; exit 1; }
TOKEN=$(echo "$ADMIN" | field '["token"]')
ADMIN_ID=$(echo "$ADMIN" | field '["id"]')
ORGANIZATION_ID=$(curl -fs -H "Authorization: Bearer $TOKEN" "$API/admins" \
  | python3 -c "import sys, json; print(next(a['organizationId'] for a in json.load(sys.stdin) if a['userId'] == $ADMIN_ID))")

device() { post /devices '{"model":"MediTrack Patch v1","holderId":1}' | field '["id"]'; }
senior() { # senior <organizationId> <firstName> <lastName> <birthDate> <gender> <dni> <deviceId>
  post /senior-citizens "{\"organizationId\":$1,\"firstName\":\"$2\",\"lastName\":\"$3\",\"birthDate\":\"$4\",\"gender\":\"$5\",\"weight\":62.0,\"dni\":\"$6\",\"height\":1.60,\"imageUrl\":\"/assets/logo-medi-png.png\",\"deviceId\":$7}" | field '["id"]'
}
vitals() { # vitals <deviceId>: normal readings, so they do not create alerts
  for bpm in 72 75 78 74 80; do post "/devices/$1/measurements/heart-rate" "{\"bpm\":$bpm}" >/dev/null; done
  for celsius in 36.5 36.8 36.6; do post "/devices/$1/measurements/temperature" "{\"celsius\":$celsius}" >/dev/null; done
  for spo2 in 97 96 98; do post "/devices/$1/measurements/oxygen" "{\"spo2\":$spo2}" >/dev/null; done
  post "/devices/$1/measurements/blood-pressure" '{"systolic":125,"diastolic":90}' >/dev/null
  post "/devices/$1/measurements/blood-pressure" '{"systolic":130,"diastolic":92}' >/dev/null
}

# 2. Senior citizens of the clinic, each with a smart patch and its history
echo "Senior citizens of the clinic..."
DEVICE_ROSA=$(device)
senior "$ORGANIZATION_ID" Rosa Quispe 1945-03-12 Female 08123456 "$DEVICE_ROSA" >/dev/null
vitals "$DEVICE_ROSA"
DEVICE_CARLOS=$(device)
senior "$ORGANIZATION_ID" Carlos Mendoza 1941-07-25 Male 07456789 "$DEVICE_CARLOS" >/dev/null
vitals "$DEVICE_CARLOS"
post "/devices/$DEVICE_CARLOS/measurements/temperature" '{"celsius":38.6}' >/dev/null # alert + notification

# 3. Relative: her senior citizen goes to the default "Individual Users" organization (organizationId 0)
echo "Relative and her senior citizen..."
TOKEN=""
RELATIVE=$(post /authentication/sign-up "{\"email\":\"$RELATIVE_EMAIL\",\"password\":\"$PASSWORD\",\"role\":\"relative\"}")
TOKEN=$(echo "$RELATIVE" | field '["token"]')
RELATIVE_USER_ID=$(echo "$RELATIVE" | field '["id"]')
DEVICE_MARTA=$(device)
MARTA_ID=$(senior 0 Marta Rojas 1948-11-02 Female 09876543 "$DEVICE_MARTA")
vitals "$DEVICE_MARTA"
post /relatives "{\"userId\":$RELATIVE_USER_ID,\"firstName\":\"Lucía\",\"lastName\":\"Pérez\",\"phoneNumber\":\"987654321\",\"planType\":\"FREEMIUM\",\"seniorCitizenId\":$MARTA_ID}" >/dev/null

cat <<SUMMARY

Demo data loaded. Web application: http://localhost:4200
  Clinic administrator: $ADMIN_EMAIL / $PASSWORD
      Clínica San Pablo: Rosa Quispe (patch $DEVICE_ROSA), Carlos Mendoza (patch $DEVICE_CARLOS, 1 temperature alert)
  Relative:             $RELATIVE_EMAIL / $PASSWORD
      Marta Rojas (patch $DEVICE_MARTA)

Live alert for the demo: an out-of-range heart rate on Rosa's patch, e.g. from Swagger
  POST /api/v1/devices/$DEVICE_ROSA/measurements/heart-rate   {"bpm": 145}
SUMMARY
