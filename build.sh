#!/usr/bin/env bash
# Build DSH Clicker 1.7 (com.fx.relay.coexist3) without Gradle.
#
# Required tools (set paths if they are not on PATH / in the default spots):
#   JAVA_HOME        JDK 17 home (javac + java)
#   ANDROID_SDK_ROOT Android SDK root containing platforms/android-34/android.jar
#                    and build-tools/34.0.0/{aapt2,d8,zipalign,apksigner}
#   SHIZUKU_DIR      Directory containing Shizuku api/aidl/provider/shared AARs
#
# Signing is optional. To sign, set:
#   KEYSTORE         Path to the .p12/.keystore file (never commit it)
#   KEY_ALIAS        Key alias inside the keystore
#   KS_PASS_FILE     File whose first line is the keystore password, or
#   KS_PASS          Keystore password in the environment (less preferred)
#   KEY_PASS_FILE / KEY_PASS similarly for the key password (defaults to KS pass)
#
# This build uses a new package name and a new signing key. It can be
# installed next to the old coexist2 build, but it cannot update-install over it.
set -euo pipefail
cd "$(dirname "$0")"

JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk-17}"
ANDROID_SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-$HOME/workspace/tools/android-sdk}}"
BUILD_TOOLS_VERSION="${BUILD_TOOLS_VERSION:-34.0.0}"
SHIZUKU_DIR="${SHIZUKU_DIR:-$HOME/workspace/tools/shizuku}"
OUT_APK="${OUT_APK:-build/DSH-Clicker-1.7.apk}"

export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_SDK_ROOT/build-tools/$BUILD_TOOLS_VERSION"
AAPT2="$BT/aapt2"
D8="$BT/d8"
ZIPALIGN="$BT/zipalign"
APKSIGNER="$BT/apksigner"
ANDROID_JAR="$ANDROID_SDK_ROOT/platforms/android-34/android.jar"

for f in "$JAVA_HOME/bin/javac" "$AAPT2" "$D8" "$ZIPALIGN" "$APKSIGNER" "$ANDROID_JAR"; do
  if [ ! -e "$f" ]; then
    echo "Missing build tool/file: $f" >&2
    echo "Set JAVA_HOME / ANDROID_SDK_ROOT / BUILD_TOOLS_VERSION as needed." >&2
    exit 1
  fi
done

find_aar() {
  local name="$1"
  local f
  for f in "$SHIZUKU_DIR/shizuku-$name.aar" "$SHIZUKU_DIR/$name.aar" "$SHIZUKU_DIR/$name"-*.aar "$SHIZUKU_DIR"/*"$name"*.aar; do
    if [ -e "$f" ]; then
      echo "$f"
      return 0
    fi
  done
  echo "Missing Shizuku AAR for '$name' in $SHIZUKU_DIR" >&2
  return 1
}

BUILD=build
rm -rf "$BUILD"
mkdir -p "$BUILD/res-compiled" "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$BUILD/aar" "$(dirname "$OUT_APK")"

# 1. Resources. --custom-package keeps R in com.fx.relay while the manifest
#    package (application id) is com.fx.relay.coexist3.
"$AAPT2" compile --dir app-src/res -o "$BUILD/res-compiled/res.zip"
"$AAPT2" link -o "$BUILD/app-unsigned.apk" -I "$ANDROID_JAR" \
  --manifest app-src/AndroidManifest.xml -A app-src/assets \
  --java "$BUILD/gen" --custom-package com.fx.relay \
  "$BUILD/res-compiled/res.zip"

# 2. Shizuku AARs -> classes.jar for javac/d8.
CP="$ANDROID_JAR"
D8_JARS=()
for a in api aidl provider shared; do
  aar="$(find_aar "$a")"
  mkdir -p "$BUILD/aar/shizuku-$a"
  unzip -o -q "$aar" classes.jar -d "$BUILD/aar/shizuku-$a"
  CP="$CP:$BUILD/aar/shizuku-$a/classes.jar"
  D8_JARS+=("$BUILD/aar/shizuku-$a/classes.jar")
done

# 3. Compile Java. The checked-in R.java is reference only; aapt2 generates R.
find app-src/java -name '*.java' ! -name 'R.java' > "$BUILD/sources.txt"
echo "$BUILD/gen/com/fx/relay/R.java" >> "$BUILD/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -cp "$CP" -d "$BUILD/classes" @"$BUILD/sources.txt"

# 4. Dex.
# shellcheck disable=SC2046
"$D8" --release --min-api 26 --lib "$ANDROID_JAR" --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class') "${D8_JARS[@]}"

# 5. Insert dex and zipalign before signing.
cp "$BUILD/app-unsigned.apk" "$BUILD/app-with-dex.apk"
(cd "$BUILD/dex" && zip -q ../app-with-dex.apk classes.dex)
"$ZIPALIGN" -f -p 4 "$BUILD/app-with-dex.apk" "$BUILD/app-aligned-unsigned.apk"
"$ZIPALIGN" -c 4 "$BUILD/app-aligned-unsigned.apk"
echo "unsigned aligned: $BUILD/app-aligned-unsigned.apk"

# 6. Sign only when a keystore is supplied through the environment.
if [ -n "${KEYSTORE:-}" ]; then
  : "${KEY_ALIAS:?Set KEY_ALIAS when KEYSTORE is set}"
  if [ -n "${KS_PASS_FILE:-}" ]; then
    ks_pass_arg="file:$KS_PASS_FILE"
  elif [ -n "${KS_PASS:-}" ]; then
    ks_pass_arg="env:KS_PASS"
  else
    echo "Set KS_PASS_FILE (preferred) or KS_PASS when KEYSTORE is set." >&2
    exit 1
  fi
  # Omit --key-pass when it equals the keystore password: apksigner then
  # reuses the keystore password (a one-line password file cannot be read
  # twice as both ks-pass and key-pass).
  key_pass_args=()
  if [ -n "${KEY_PASS_FILE:-}" ]; then
    key_pass_args=(--key-pass "file:$KEY_PASS_FILE")
  elif [ -n "${KEY_PASS:-}" ]; then
    key_pass_args=(--key-pass "env:KEY_PASS")
  fi
  "$APKSIGNER" sign --ks "$KEYSTORE" --ks-pass "$ks_pass_arg" \
    --ks-key-alias "$KEY_ALIAS" "${key_pass_args[@]}" \
    --out "$OUT_APK" "$BUILD/app-aligned-unsigned.apk"
  "$APKSIGNER" verify --print-certs -v "$OUT_APK"
  echo "signed: $OUT_APK"
else
  cp "$BUILD/app-aligned-unsigned.apk" "$OUT_APK"
  echo "KEYSTORE not set: copied unsigned APK to $OUT_APK"
fi
