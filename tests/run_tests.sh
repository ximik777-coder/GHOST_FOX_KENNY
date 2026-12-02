#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

echo "=== Ghost Fox Kenny test suite ==="

if command -v node >/dev/null 2>&1; then
  node --check shell/start.js
  echo "PASS syntax: shell/start.js"
  node tests/test_ui.js
else
  echo "node not found, skipping JS tests" >&2
  exit 1
fi

bash tests/test_prefs.sh

echo "=== ALL TESTS PASSED ==="
