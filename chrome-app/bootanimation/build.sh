#!/bin/bash
# Renders the frames and packs bootanimation.zip (a minute or two). usage: build.sh [work folder]
# CAM_Y is the middle of the camera hole, from config_mainBuiltInDisplayCutout.
set -euo pipefail
D=$(cd "$(dirname "$0")" && pwd); W=${1:-$(mktemp -d)}; mkdir -p "$W"; rm -rf "$W/f" "$W/z"; mkdir "$W/f" "$W/z"
g++ -O3 -ffast-math -march=native -w -DCAM_Y=${CAM_Y:-68.6f} "$D/drop.cpp" -o "$W/drop"
for i in 0 1 2; do nice "$W/drop" "$W/f" $i 383 3 & done; wait
python3 -I - "$W" "$D" <<'P'
import sys, zipfile
from PIL import Image
w, d = sys.argv[1:]
parts = [("part0", 0, 132), ("part1", 132, 282), ("part2", 282, 384)]  # fall, loop until booted, back into the camera
z = zipfile.ZipFile(f"{d}/bootanimation.zip", "w", zipfile.ZIP_STORED)
def put(name, data): z.writestr(zipfile.ZipInfo(name, (2026, 1, 1, 0, 0, 0)), data)
put("desc.txt", "1080 2392 60\nc 1 0 part0\nc 0 0 part1\nc 1 0 part2\n")
mem = 0
for p, a, b in parts:
    trim = ""; files = []
    for i in range(a, b):
        im = Image.open(f"{w}/f/{i:03d}.ppm"); box = im.getbbox() or (0, 0, 8, 8)
        box = (max(0, box[0] - 4), max(0, box[1] - 4), min(1080, box[2] + 4), min(2392, box[3] + 4)); c = im.crop(box)
        trim += f"{c.width}x{c.height}+{box[0]}+{box[1]}\n"; mem += c.width * c.height * 4 * (p == "part1")
        f = f"{w}/z/{i:03d}.png"; c.save(f); files.append((f"{p}/{i - a:03d}.png", open(f, "rb").read()))
    put(f"{p}/trim.txt", trim)
    for f in files: put(*f)
z.close(); print("loop textures MB", mem // 2**20)
P
ls -l "$D/bootanimation.zip"
