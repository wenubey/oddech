#!/usr/bin/env bash
# Rasterises oddech-icon.svg for the platforms that need bitmaps. Run from anywhere after editing the SVG:
#   design/icon/render.sh
# Needs Google Chrome (headless renderer), uv (Pillow for the .ico) and macOS iconutil/sips.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
root="$(cd "$here/../.." && pwd)"
chrome="${CHROME:-/Applications/Google Chrome.app/Contents/MacOS/Google Chrome}"
work="$(mktemp -d)"; trap 'rm -rf "$work"' EXIT
svg="file://$here/oddech-icon.svg"

# $1 output png, $2 size, $3 html body
shot() {
  printf '<html><body style="margin:0;background:transparent">%s</body></html>' "$3" > "$work/page.html"
  "$chrome" --headless --disable-gpu --hide-scrollbars --default-background-color=00000000 \
    --window-size="$2,$2" --screenshot="$1" "file://$work/page.html" 2>/dev/null
}

# Full-bleed square: the platform applies its own mask (iOS squircle, Play rounded square).
shot "$root/iosApp/iosApp/Assets.xcassets/AppIcon.appiconset/app-icon-1024.png" 1024 "<img src='$svg' width=1024 height=1024>"
shot "$here/play-icon-512.png" 512 "<img src='$svg' width=512 height=512>"

# Desktop: macOS-style rounded square on a transparent canvas (824/1024 body, 185 corner radius).
shot "$work/desktop.png" 1024 "<div style='position:absolute;left:100px;top:100px;width:824px;height:824px;border-radius:185px;overflow:hidden'><img src='$svg' width=824 height=824></div>"
out="$root/desktopApp/icons"; mkdir -p "$out"
cp "$work/desktop.png" "$root/desktopApp/src/main/resources/oddech.png"
set_="$work/oddech.iconset"; mkdir -p "$set_"
for s in 16 32 128 256 512; do
  sips -z $s $s "$work/desktop.png" --out "$set_/icon_${s}x${s}.png" >/dev/null
  sips -z $((s*2)) $((s*2)) "$work/desktop.png" --out "$set_/icon_${s}x${s}@2x.png" >/dev/null
done
iconutil -c icns "$set_" -o "$out/oddech.icns"
uv run --quiet --with pillow python - "$work/desktop.png" "$out/oddech.ico" <<'PY'
import sys
from PIL import Image
Image.open(sys.argv[1]).save(sys.argv[2], sizes=[(s, s) for s in (16, 24, 32, 48, 64, 128, 256)])
PY
# Play asks for a 32-bit PNG.
uv run --quiet --with pillow python - "$here/play-icon-512.png" <<'PY'
import sys
from PIL import Image
Image.open(sys.argv[1]).convert("RGBA").save(sys.argv[1])
PY
echo "Rendered: iOS app icon, design/icon/play-icon-512.png, desktopApp/icons/oddech.{icns,ico}, desktop window icon"
