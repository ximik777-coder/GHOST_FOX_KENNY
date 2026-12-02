#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

CC="${CC:-x86_64-w64-mingw32-gcc}"
WINDRES="${WINDRES:-x86_64-w64-mingw32-windres}"
OUT="${OUT:-kenny.exe}"

"$WINDRES" launcher/kenny.rc -O coff -o kenny.res.o
$CC -O2 -Wall -Wextra -Werror -municode -mwindows \
    launcher/gf.c kenny.res.o -o "$OUT" -luser32 -lkernel32
rm -f kenny.res.o
echo "built $OUT"
