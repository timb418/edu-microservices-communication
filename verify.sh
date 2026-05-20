#!/usr/bin/env bash
# verify.sh — End-to-end verification of all communication patterns
#
# Run AFTER implementing all TODOs and starting all services.
# Usage: ./verify.sh
#
# Expected output: all checks show [PASS]
# Exit code: 0 if all pass, non-zero if any fail
# ─────────────────────────────────────────────────────────────────────────────

set -euo pipefail

GATEWAY="http://localhost:8080"
NGINX="http://localhost:8090"
INVENTORY="http://localhost:8083"
PAYMENT="http://localhost:8084"

PASS=0
FAIL=0
SKIP=0

GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

pass() { echo -e "${GREEN}[PASS]${NC} $1"; ((PASS++)); }
fail() { echo -e "${RED}[FAIL]${NC} $1"; echo "       → $2"; ((FAIL++)); }
skip() { echo -e "${YELLOW}[SKIP]${NC} $1"; ((SKIP++)); }
header() { echo ""; echo "═══ $1 ═══"; }

http_get()  { curl -sf --max-time 5 "$1" 2>/dev/null || echo ""; }
http_post() { curl -sf --max-time 5 -X POST "$1" -H 'Content-Type: application/json' -d "$2" 2>/dev/null || echo ""; }
http_code() { curl -so /dev/null -w '%{http_code}' --max-time 5 "$1" 2>/dev/null || echo "000"; }

# ─────────────────────────────────────────────────────────────────────────────
header "Infrastructure"

CODE=$(http_code "http://localhost:9093")
if [ "$CODE" = "200" ]; then pass "Kafka UI reachable (http://localhost:9093)";
else fail "Kafka UI not reachable" "Run: docker compose up -d  and wait ~15 seconds"; fi

CODE=$(http_code "http://localhost:8090/nginx-health")
if [ "$CODE" = "200" ]; then pass "Nginx reachable (http://localhost:8090)";
else fail "Nginx not reachable" "Run: docker compose up -d"; fi

# ─────────────────────────────────────────────────────────────────────────────
header "User Service (REST baseline — pre-built)"

RESP=$(http_post "$GATEWAY/api/users" '{"name":"Verify Bot","email":"verify-'$RANDOM'@example.com"}')
if echo "$RESP" | grep -q '"id"'; then pass "Create user via gateway → user created";
else fail "Create user failed" "Is user-service running? Is api-gateway running? Got: $RESP"; fi

# ─────────────────────────────────────────────────────────────────────────────
header "Inventory Service (REST stock view — pre-built)"

RESP=$(http_get "$INVENTORY/api/inventory/PROD-001")
if echo "$RESP" | grep -q '"availableStock"'; then
    STOCK=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin).get('availableStock','?'))" 2>/dev/null || echo "?")
    pass "PROD-001 stock visible: availableStock=$STOCK"
else
    fail "Inventory endpoint failed" "Is inventory-service running on :8083? Got: $RESP"
fi

# ─────────────────────────────────────────────────────────────────────────────
header "Task 1 + 2 — Order creation (gRPC + Kafka producer)"

RESP=$(http_post "$GATEWAY/api/orders" '{"productId":"PROD-001","quantity":2,"userId":"user-test"}')

ORDER_ID=""
if echo "$RESP" | grep -q '"status":"PENDING"'; then
    ORDER_ID=$(echo "$RESP" | python3 -c "import sys,json; print(json.load(sys.stdin).get('id',''))" 2>/dev/null || echo "")
    pass "Order created with status=PENDING (Tasks 1+2 working)"
elif echo "$RESP" | grep -q 'UnsupportedOperationException'; then
    fail "Task 1 or 2 not implemented" "Still throwing UnsupportedOperationException — implement Tasks 1 and 2"
elif echo "$RESP" | grep -q 'circuit'; then
    fail "Circuit breaker fallback (Task 7 active, inventory-service down?)" "Got: $RESP"
else
    fail "Order creation failed unexpectedly" "Got: $RESP"
fi

# ─────────────────────────────────────────────────────────────────────────────
header "Task 3 + 5 — Kafka consumer chain (payment flow)"

if [ -z "$ORDER_ID" ]; then
    skip "Order status check — no ORDER_ID (Task 1+2 must pass first)"
else
    echo "    Waiting 4 seconds for async Kafka processing..."
    sleep 4

    ORDER_RESP=$(http_get "$GATEWAY/api/orders/$ORDER_ID")
    STATUS=$(echo "$ORDER_RESP" | python3 -c "import sys,json; print(json.load(sys.stdin).get('status',''))" 2>/dev/null || echo "")

    if [ "$STATUS" = "PAYMENT_CONFIRMED" ]; then
        pass "Order status updated to PAYMENT_CONFIRMED (Tasks 3+5 working)"
    elif [ "$STATUS" = "PENDING" ]; then
        fail "Order still PENDING after 4s" "Implement Task 3 (payment-service consumer) and Task 5 (order-service feedback consumer)"
    else
        fail "Unexpected order status: '$STATUS'" "Got response: $ORDER_RESP"
    fi

    # Verify payment record exists
    PAYMENT_RESP=$(http_get "$PAYMENT/api/payments/by-order/$ORDER_ID")
    if echo "$PAYMENT_RESP" | grep -q '"success":true'; then
        pass "Payment record created in payment-service (Task 3 working)"
    else
        fail "Payment record not found for order $ORDER_ID" "Is Task 3 implemented? Got: $PAYMENT_RESP"
    fi
fi

# ─────────────────────────────────────────────────────────────────────────────
header "Task 4 — Notification Service (manual check)"

echo "    [MANUAL] Check notification-service terminal for lines like:"
echo "      ══════════════════════════════════════════════════════════"
echo "      [ORDER NOTIFICATION] Order confirmation for order ..."
echo "      [PAYMENT NOTIFICATION] Payment CONFIRMED for order ..."
echo "      ══════════════════════════════════════════════════════════"
echo "    If you see these, Task 4 is working."
skip "Notification Service — verify manually in terminal"

# ─────────────────────────────────────────────────────────────────────────────
header "Task 6 — Nginx Load Balancing"

echo "    Sending 6 requests to Nginx (http://localhost:8090/api/orders)..."
LB_OK=0
for i in 1 2 3 4 5 6; do
    CODE=$(curl -so /dev/null -w '%{http_code}' --max-time 5 "$NGINX/api/orders" 2>/dev/null || echo "000")
    if [ "$CODE" = "200" ]; then ((LB_OK++)); fi
done

if [ "$LB_OK" -eq 6 ]; then
    pass "All 6 Nginx requests returned 200 (Task 6 infrastructure working)"
    echo "    [MANUAL] Check BOTH order-service terminals (:8081 and :8082)"
    echo "             to verify requests were distributed across instances."
else
    fail "Nginx load balancing failed ($LB_OK/6 requests succeeded)" \
         "Fill in nginx.conf upstream block (Task 6a) then: docker compose restart nginx"
fi

# ─────────────────────────────────────────────────────────────────────────────
header "Task 7 — Circuit Breaker"

echo "    Testing circuit breaker (requires inventory-service to be STOPPED)."
echo "    If inventory-service is still running, this test will fail gracefully."

CB_RESP=$(http_post "$GATEWAY/api/orders" '{"productId":"PROD-001","quantity":1,"userId":"cb-test"}')
if echo "$CB_RESP" | grep -q '"Inventory service unavailable'; then
    pass "Circuit breaker fallback active (Task 7 working)"
elif echo "$CB_RESP" | grep -q '"status":"PENDING"'; then
    skip "Circuit breaker — inventory-service is UP, stop it first to test Task 7"
else
    fail "Circuit breaker not configured" "Add @CircuitBreaker annotation (Task 7) and stop inventory-service to test"
fi

# ─────────────────────────────────────────────────────────────────────────────
echo ""
echo "════════════════════════════════════════════════════"
echo " Results: ${GREEN}${PASS} passed${NC}  ${RED}${FAIL} failed${NC}  ${YELLOW}${SKIP} skipped${NC}"
echo "════════════════════════════════════════════════════"
echo ""

if [ "$FAIL" -gt 0 ]; then
    echo "Next step: implement the failing tasks (see README.md)"
    exit 1
else
    echo "All automated checks passed!"
    exit 0
fi
