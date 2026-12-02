#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

CC="${CC:-x86_64-w64-mingw32-gcc}"
OUT="${OUT:-kenny.exe}"

$CC -O2 -Wall -Wextra -Werror -municode -mwindows \
    launcher/gf.c -o "$OUT" -luser32 -lkernel32
echo "built $OUT"
