#!/usr/bin/env bash
# Renders the Play feature graphic (1024×500) for each listing language with headless Chrome.
#   design/feature-graphic.sh
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
chrome="${CHROME:-/Applications/Google Chrome.app/Contents/MacOS/Google Chrome}"
work="$(mktemp -d)"; trap 'rm -rf "$work"' EXIT
font="file://$root/.claude/store-assets/Roboto.ttf"
icon="file://$root/design/icon/oddech-icon.svg"

render() { # $1 language, $2 tagline
  out="$root/androidApp/src/main/play/listings/$1/graphics/feature-graphic"; mkdir -p "$out"
  cat > "$work/page.html" <<HTML
<html><head><style>
@font-face { font-family: R; src: url('$font'); }
body { margin:0; width:1024px; height:500px; overflow:hidden; font-family:R;
       background: linear-gradient(135deg, #0EA5E9 0%, #0369A1 100%); display:flex; align-items:center; }
.icon { width:260px; height:260px; border-radius:58px; overflow:hidden; margin-left:96px;
        box-shadow: 0 18px 48px rgba(0,0,0,.28); flex:none; }
.text { margin-left:64px; color:#fff; }
h1 { font-size:104px; font-weight:800; margin:0; letter-spacing:-1px; }
p { font-size:40px; font-weight:500; margin:10px 0 0; opacity:.92; line-height:1.2; }
.levels { display:flex; gap:10px; margin-top:30px; }
.levels i { width:46px; height:14px; border-radius:7px; display:block; }
</style></head><body>
<div class="icon"><img src="$icon" width="260" height="260"></div>
<div class="text"><h1>Oddech</h1><p>$2</p>
<div class="levels"><i style="background:#57B108"></i><i style="background:#B0DD10"></i><i style="background:#FFD911"></i><i style="background:#E58100"></i><i style="background:#E50000"></i><i style="background:#990000"></i></div>
</div></body></html>
HTML
  "$chrome" --headless --disable-gpu --hide-scrollbars --window-size=1024,500 \
    --screenshot="$out/1.png" "file://$work/page.html" 2>/dev/null
  echo "$out/1.png"
}

render pl-PL "Jakość powietrza<br>w całej Polsce"
render en-US "Air quality<br>across Poland"
