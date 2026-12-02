#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

ZIP="${ZIP:-zip}"

rm -rf dist
mkdir -p dist/GHOST_FOX_KENNY/core dist/GHOST_FOX_KENNY/profile/chrome dist/GHOST_FOX_KENNY/shell dist/GHOST_FOX_KENNY/assets

cp kenny.exe dist/GHOST_FOX_KENNY/
cp INSTALL.txt README.md dist/GHOST_FOX_KENNY/
cp profile/ghost_shield.user.js dist/GHOST_FOX_KENNY/profile/
cp profile/chrome/userContent.css dist/GHOST_FOX_KENNY/profile/chrome/
cp shell/start.html shell/start.js shell/settings.html dist/GHOST_FOX_KENNY/shell/
cp assets/logo.png assets/kenny_orange.png assets/kenny_dance.jpg assets/kenny.ico dist/GHOST_FOX_KENNY/assets/

if [ -f core/librewolf.exe ]; then
  echo "packaging bundled LibreWolf core ($(du -sh core | cut -f1))"
  cp -a core/. dist/GHOST_FOX_KENNY/core/
else
  echo "Unpack LibreWolf portable INTO this folder so that librewolf.exe sits directly inside." > dist/GHOST_FOX_KENNY/core/UNPACK_LIBREWOLF_HERE.txt
fi

cd dist
$ZIP -r -q GHOST_FOX_KENNY_win64.zip GHOST_FOX_KENNY
cd ..
echo "packaged dist/GHOST_FOX_KENNY_win64.zip"
