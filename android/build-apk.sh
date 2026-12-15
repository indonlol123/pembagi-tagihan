#!/usr/bin/env bash
set -euo pipefail

# Build APK tanpa Gradle/AndroidX.
# Wajib: JAVA_HOME dan ANDROID_HOME.
# Opsional: KEYSTORE, KEY_ALIAS, KEYSTORE_PASSWORD, KEY_PASSWORD.
# Tanpa keystore rilis, script membuat debug keystore lokal di android/.signing.

ROOT="$(cd "$(dirname "$0")" && pwd)"
APP="$ROOT/app/src/main"
OUT="$ROOT/build"
PKG="id.ardan.pembagitagihan"
APK_NAME="pembagi-tagihan-v1.0.0.apk"

: "${JAVA_HOME:?Set JAVA_HOME ke folder JDK 17}"
: "${ANDROID_HOME:?Set ANDROID_HOME ke folder Android SDK}"
export PATH="$JAVA_HOME/bin:$PATH"

BUILD_TOOLS="$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)"
PLATFORM="$(find "$ANDROID_HOME/platforms" -mindepth 1 -maxdepth 1 -type d -name 'android-*' | sort -V | tail -n 1)"
test -n "$BUILD_TOOLS"
test -n "$PLATFORM"

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/dex" "$OUT/res"

"$BUILD_TOOLS/aapt2" compile --dir "$APP/res" -o "$OUT/res.zip"
"$BUILD_TOOLS/aapt2" link \
  -I "$PLATFORM/android.jar" \
  --manifest "$APP/AndroidManifest.xml" \
  -o "$OUT/base.apk" \
  "$OUT/res.zip"

find "$APP/java" -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 --release 8 \
  -classpath "$PLATFORM/android.jar" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt"

"$BUILD_TOOLS/d8" --lib "$PLATFORM/android.jar" --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class' | sort)

cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex)
"$BUILD_TOOLS/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [[ -z "${KEYSTORE:-}" ]]; then
  mkdir -p "$ROOT/.signing"
  KEYSTORE="$ROOT/.signing/debug.keystore"
  KEY_ALIAS="androiddebugkey"
  KEYSTORE_PASSWORD="android"
  KEY_PASSWORD="android"
  if [[ ! -f "$KEYSTORE" ]]; then
    keytool -genkeypair -keystore "$KEYSTORE" -storepass "$KEYSTORE_PASSWORD" \
      -keypass "$KEY_PASSWORD" -alias "$KEY_ALIAS" -keyalg RSA -keysize 2048 \
      -validity 10000 -dname "CN=Android Debug,O=Android,C=ID" >/dev/null
  fi
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias "${KEY_ALIAS:?Set KEY_ALIAS}" \
  --ks-pass "pass:${KEYSTORE_PASSWORD:?Set KEYSTORE_PASSWORD}" \
  --key-pass "pass:${KEY_PASSWORD:?Set KEY_PASSWORD}" \
  --out "$OUT/$APK_NAME" \
  "$OUT/aligned.apk"

"$BUILD_TOOLS/apksigner" verify --verbose "$OUT/$APK_NAME"
"$BUILD_TOOLS/aapt2" dump badging "$OUT/$APK_NAME" | head -n 5
echo "APK: $OUT/$APK_NAME"
sha256sum "$OUT/$APK_NAME"
