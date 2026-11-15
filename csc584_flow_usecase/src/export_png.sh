#!/bin/bash
# Re-generate SVGs and export 2x PNGs with headless Google Chrome (no installs needed).
export PATH="/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:$PATH"
cd "$(dirname "$0")/.." || exit 1
python3 src/build_diagrams.py || exit 1
CH="/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
mkdir -p png
for f in svg/*.svg; do
  n=$(basename "$f" .svg)
  w=$(grep -o 'width="[0-9]*"' "$f" | head -1 | tr -dc 0-9)
  h=$(grep -o 'height="[0-9]*"' "$f" | head -1 | tr -dc 0-9)
  "$CH" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=2 \
    --window-size=$w,$h --screenshot="$PWD/png/$n.png" "file://$PWD/$f" 2>/dev/null
done
ls -1 png
