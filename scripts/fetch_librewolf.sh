#!/usr/bin/env bash
set -euxo pipefail
cd "$(dirname "$0")/.."

CORE="core"

if [ -f "$CORE/librewolf.exe" ] && [ -f "$CORE/libxul.dll" ]; then
  echo "LibreWolf core already present, skipping download"
  exit 0
fi

API="https://gitlab.com/api/v4/projects/librewolf-community%2Fbrowser%2Fbsys6/releases/permalink/latest"

URL=$(python3 - "$API" <<'PY'
import json, sys, urllib.request
req = urllib.request.Request(sys.argv[1], headers={"User-Agent": "ghost-fox-kenny-ci"})
with urllib.request.urlopen(req, timeout=60) as r:
    data = json.load(r)
links = data.get("assets", {}).get("links", [])
for l in links:
    name = l.get("name", "")
    if name.endswith("windows-x86_64-portable.zip"):
        print(l["direct_asset_url"])
        break
else:
    raise SystemExit("no windows-x86_64-portable.zip asset in latest LibreWolf release")
PY
)

echo "downloading $URL"
curl -fSL --retry 3 --retry-delay 5 -o /tmp/librewolf-portable.zip "$URL"

WORK=$(mktemp -d)
python3 - "$WORK" <<'PY'
import sys, zipfile
zipfile.ZipFile("/tmp/librewolf-portable.zip").extractall(sys.argv[1])
PY

find "$WORK" -name librewolf.exe -type f > "$WORK/.exe_list" || true
EXE=""
while read -r cand; do
  if [ -f "$(dirname "$cand")/libxul.dll" ]; then
    EXE="$cand"
    break
  fi
done < "$WORK/.exe_list"
if [ -z "$EXE" ]; then
  echo "ERROR: no librewolf.exe with libxul.dll next to it in the zip; tree:" >&2
  find "$WORK" -maxdepth 3 >&2 || true
  exit 1
fi
SRC=$(dirname "$EXE")

rm -rf "$CORE"
mkdir -p "$CORE"
cp -a "$SRC"/. "$CORE"/

test -f "$CORE/librewolf.exe" || { echo "ERROR: core/librewolf.exe missing after copy" >&2; exit 1; }
test -f "$CORE/libxul.dll" || { echo "ERROR: core/libxul.dll missing after copy" >&2; exit 1; }
test -f "$CORE/omni.ja" || { echo "ERROR: core/omni.ja missing after copy" >&2; exit 1; }

rm -rf "$WORK" /tmp/librewolf-portable.zip
echo "LibreWolf core unpacked into core/"
