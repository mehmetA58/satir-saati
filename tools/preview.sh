#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p build/preview docs
javac -encoding UTF-8 -d build/preview src/{Place,Pixel,Skyline}.java tools/Preview.java
java -Djava.awt.headless=true -cp build/preview tr.akbayir.satirsaati.Preview animate |
  ffmpeg -v error -y -f image2pipe -framerate 8 -c:v png -i - -filter_complex '[0:v]split[a][b];[a]palettegen[p];[b][p]paletteuse=dither=none' -loop 0 docs/satir-saati.gif
