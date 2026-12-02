#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

fail=0

req() {
  if grep -qF "$1" profile/ghost_shield.user.js; then
    echo "PASS pref: $1"
  else
    echo "FAIL missing pref: $1"
    fail=1
  fi
}

ban() {
  if grep -qF "$1" profile/ghost_shield.user.js; then
    echo "FAIL forbidden pref value: $1"
    fail=1
  else
    echo "PASS absent: $1"
  fi
}

echo "--- ghost-shield fingerprint audit ---"
req 'user_pref("privacy.resistFingerprinting", true)'
req 'user_pref("privacy.resistFingerprinting.letterboxing", true)'
req 'user_pref("privacy.fingerprintingProtection", true)'

echo "--- tracking / data-leak audit ---"
req 'user_pref("privacy.trackingprotection.enabled", true)'
req 'user_pref("privacy.trackingprotection.socialtracking.enabled", true)'
req 'user_pref("network.cookie.cookieBehavior", 5)'
req 'user_pref("geo.enabled", false)'
req 'user_pref("dom.battery.enabled", false)'
req 'user_pref("device.sensors.enabled", false)'
req 'user_pref("network.prefetch-next", false)'
req 'user_pref("network.dns.disablePrefetch", true)'
req 'user_pref("network.captive-portal-service.enabled", false)'
req 'user_pref("network.connectivity-service.enabled", false)'
req 'user_pref("toolkit.telemetry.unified", false)'
req 'user_pref("datareporting.healthreport.uploadEnabled", false)'
req 'user_pref("datareporting.policy.dataSubmissionEnabled", false)'
req 'user_pref("app.shield.optoutstudies.enabled", false)'
req 'user_pref("app.normandy.enabled", false)'
req 'user_pref("extensions.pocket.enabled", false)'
req 'user_pref("browser.urlbar.suggest.quicksuggest.sponsored", false)'
req 'user_pref("dom.push.enabled", false)'

ban 'user_pref("toolkit.telemetry.enabled", true)'
ban 'user_pref("geo.enabled", true)'

if [ "$fail" -ne 0 ]; then
  echo "PREF AUDIT FAILED"
  exit 1
fi
echo "PREF AUDIT OK"
