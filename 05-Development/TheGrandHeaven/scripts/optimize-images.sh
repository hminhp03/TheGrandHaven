#!/usr/bin/env bash
# Creates a .webp twin next to every large PNG/JPEG under web/images.
# StaticAssetFilter serves the twin under the original URL to browsers that accept WebP, so no JSP, CSS or database
# value has to change. Needs `cwebp` (brew install webp / apt install webp). Re-run after adding new images.
set -euo pipefail
cd "$(dirname "$0")/../web/images"
MIN_BYTES=30000        # smaller files are not worth a twin
MAX_WIDTH=2400         # wider sources are scaled down (no screen shows more)
created=0
while IFS= read -r -d '' src; do
  size=$(wc -c < "$src")
  [ "$size" -ge "$MIN_BYTES" ] || continue
  twin="${src%.*}.webp"
  [ "$twin" -nt "$src" ] && continue
  width=$(file "$src" | sed -nE 's/.* ([0-9]+) ?x ?[0-9]+.*/\1/p' | head -1)
  resize=()
  [ -n "$width" ] && [ "$width" -gt "$MAX_WIDTH" ] && resize=(-resize "$MAX_WIDTH" 0)
  cwebp -quiet -q 82 -m 5 ${resize[@]+"${resize[@]}"} "$src" -o "$twin"
  # keep the twin only if it is clearly smaller
  if [ "$(wc -c < "$twin")" -gt $((size * 7 / 10)) ]; then rm -f "$twin"; else created=$((created + 1)); fi
done < <(find . \( -name '*.png' -o -name '*.jpg' -o -name '*.jpeg' \) -print0)
echo "WebP twins created: $created"
