#!/usr/bin/env bash
set -euo pipefail

BASE_URL="http://localhost:8080"

echo "=== AC-1: Create Decorated Dress with Apprentice Workshop Discount ==="
CREATE_RESP=$(curl -sS -X POST "$BASE_URL/api/commissions" \
  -H "Content-Type: application/json" \
  -d '{
    "clientName": "Elena Vance",
    "garmentType": "DRESS",
    "fabric": "Linen Blend",
    "measurements": { "bustCm": 88.0, "waistCm": 70.0, "hipCm": 96.0, "lengthCm": 105.0 },
    "embellishments": ["SILK_LINING", "HIDDEN_POCKETS"],
    "pricingTier": "APPRENTICE_WORKSHOP"
  }')
echo "$CREATE_RESP" | jq .
DRESS_ID=$(echo "$CREATE_RESP" | jq -r '.id')

echo ""
echo "=== AC-2: Fetch 6-Phase Sewing & Stitch Guide ==="
curl -sS "$BASE_URL/api/commissions/$DRESS_ID/guide" | jq .

echo ""
echo "=== AC-3: Reject Invalid Garment (400 INVALID_COMMISSION_REQUEST) ==="
curl -sS -w "\nHTTP %{http_code}\n" -X POST "$BASE_URL/api/commissions" \
  -H "Content-Type: application/json" \
  -d '{
    "clientName": "Elena Vance",
    "garmentType": "CAPE",
    "fabric": "Wool",
    "measurements": { "bustCm": 88.0, "waistCm": 70.0, "hipCm": 96.0, "lengthCm": 105.0 },
    "embellishments": [],
    "pricingTier": "STANDARD"
  }'

echo ""
echo "=== AC-5 (Part A): Illegal Transition DRAFTED -> COMPLETED (409) ==="
curl -sS -w "\nHTTP %{http_code}\n" -X PATCH "$BASE_URL/api/commissions/$DRESS_ID/stage" \
  -H "Content-Type: application/json" \
  -d '{"targetStage":"COMPLETED"}'

echo ""
echo "=== AC-4: Advance Valid Stages DRAFTED -> CUTTING -> SEWING -> FITTING -> COMPLETED ==="
for STAGE in CUTTING SEWING FITTING COMPLETED; do
  echo "--> Transitioning to $STAGE"
  curl -sS -X PATCH "$BASE_URL/api/commissions/$DRESS_ID/stage" \
    -H "Content-Type: application/json" \
    -d "{\"targetStage\":\"$STAGE\"}" | jq '{id, stage, finalTotal}'
done

echo ""
echo "=== AC-5 (Part B): Unknown ID (404 COMMISSION_NOT_FOUND) ==="
curl -sS -w "\nHTTP %{http_code}\n" "$BASE_URL/api/commissions/does-not-exist"

echo ""
echo "=== AC-6: Create Additional Commissions & Filter by stage=SEWING ==="
SKIRT_ID=$(curl -sS -X POST "$BASE_URL/api/commissions" -H "Content-Type: application/json" \
  -d '{"clientName":"Mina Park","garmentType":"SKIRT","fabric":"Cotton Twill","measurements":{"bustCm":84,"waistCm":66,"hipCm":92,"lengthCm":65},"embellishments":["LACE_TRIM"],"pricingTier":"STANDARD"}' | jq -r '.id')
GOWN_ID=$(curl -sS -X POST "$BASE_URL/api/commissions" -H "Content-Type: application/json" \
  -d '{"clientName":"Aria Chen","garmentType":"GOWN","fabric":"Silk Satin","measurements":{"bustCm":86,"waistCm":68,"hipCm":94,"lengthCm":148},"embellishments":["HAND_EMBROIDERY"],"pricingTier":"RUSH"}' | jq -r '.id')

for ID in "$SKIRT_ID" "$GOWN_ID"; do
  curl -sS -X PATCH "$BASE_URL/api/commissions/$ID/stage" -H "Content-Type: application/json" -d '{"targetStage":"CUTTING"}' >/dev/null
  curl -sS -X PATCH "$BASE_URL/api/commissions/$ID/stage" -H "Content-Type: application/json" -d '{"targetStage":"SEWING"}' >/dev/null
done

curl -sS "$BASE_URL/api/commissions?stage=SEWING" | jq '[.[] | {id, clientName, garmentType, stage, createdAt}]'
