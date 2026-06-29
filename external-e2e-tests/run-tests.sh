#!/usr/bin/env bash
set -euo pipefail

echo "============================================="
echo " SmartCollect External E2E Tests"
echo "============================================="
echo

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

chmod +x ./gradlew

BASE_URL="${BASE_URL:-http://localhost:8084}"
echo "Target: $BASE_URL"
echo

./gradlew test -Dbase.url="$BASE_URL"

echo
echo "[PASSED] All tests passed."
echo "See: build/reports/tests/test/index.html"
