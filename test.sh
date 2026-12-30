#!/bin/bash
set -eu
cd "$(dirname "$0")"
mkdir -p build/test
javac --release 8 -encoding UTF-8 -d build/test src/{Shelf,Place,Pixel,Skyline}.java Test.java
java -Dfile.encoding=UTF-8 -cp build/test tr.akbayir.satirsaati.Test
