#!/bin/bash
set -eu
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
TOOLS="$SDK/build-tools/${BUILD_TOOLS:-35.0.1}"
JAR="$SDK/platforms/android-33/android.jar"
bash test.sh
mkdir -p build out
B=$(mktemp -d build/apk.XXXXXX)
trap 'rm -rf "$B"' EXIT
mkdir -p "$B"/{classes,dex}
KEYS="${SIGN_DIR:-$HOME/.satir-saati}"
"$TOOLS/aapt2" compile --dir res -o "$B/res.zip"
"$TOOLS/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -A assets -o "$B/app.apk" "$B/res.zip"
javac --release 8 -classpath "$JAR" -encoding UTF-8 -d "$B/classes" src/*.java
jar cf "$B/classes.jar" -C "$B/classes" .
"$TOOLS/d8" --lib "$JAR" --min-api 23 --output "$B/dex" "$B/classes.jar"
zip -qj "$B/app.apk" "$B/dex/classes.dex"
"$TOOLS/zipalign" -f 4 "$B/app.apk" "$B/aligned.apk"
if [ ! -f "$KEYS/local.p12" ];then
  if [ -n "${SIGN_DIR:-}" ] || [ -f "$KEYS/local.pass" ];then
    echo 'İmza dizininde local.p12 bulunamadı.' >&2
    exit 1
  fi
  umask 077
  mkdir -p "$KEYS"
  openssl rand -hex 24 > "$KEYS/local.pass"
  keytool -genkeypair -keystore "$KEYS/local.p12" -storepass:file "$KEYS/local.pass" -alias satir -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Satir Saati" -storetype PKCS12
fi
out=out/SatirSaati.apk
"$TOOLS/apksigner" sign --v4-signing-enabled false --ks "$KEYS/local.p12" --ks-pass "file:$KEYS/local.pass" --out "$out" "$B/aligned.apk"
"$TOOLS/apksigner" verify --verbose "$out"
"$TOOLS/aapt" dump badging "$out" | head -15
