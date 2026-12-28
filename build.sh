#!/usr/bin/env bash
# Rebuild DSH连点器·共存版II (com.fx.relay.coexist2) from app-src/ without Gradle.
# Usage:
#   ./build.sh                      # unsigned, zipaligned APK in build/
#   KEYSTORE=path/to/release.keystore KS_PASS=... KEY_ALIAS=... KEY_PASS=... ./build.sh
#                                   # also produces build/app-signed.apk
# No keystore is created by this script. The original signing key is lost:
# a new keystore means the result CANNOT update-install over the old APK
# (signature mismatch); users must uninstall first (losing SharedPreferences
# scheme data unless exported first). Keep the new keystore + passwords backed up.
set -euo pipefail
cd "$(dirname "$0")"
ANDROID=~/workspace/tools/android
export JAVA_HOME=$ANDROID/jdk-17.0.21.1+2
export PATH="$JAVA_HOME/bin:$PATH"
AAPT2=$ANDROID/android-15/aapt2
D8=$ANDROID/android-15/d8
ZIPALIGN=$ANDROID/android-15/zipalign
APKSIGNER=$ANDROID/android-15/apksigner
ANDROID_JAR=$ANDROID/android-34/android.jar
BUILD=build
rm -rf "$BUILD"
mkdir -p "$BUILD/res-compiled" "$BUILD/gen" "$BUILD/classes" "$BUILD/dex" "$BUILD/aar"

# 1. Resources: compile + link. --custom-package is essential: manifest package
#    is com.fx.relay.coexist2 but code/R live in com.fx.relay.
"$AAPT2" compile --dir app-src/res -o "$BUILD/res-compiled/res.zip"
"$AAPT2" link -o "$BUILD/app-unsigned.apk" -I "$ANDROID_JAR" \
  --manifest app-src/AndroidManifest.xml -A app-src/assets \
  --java "$BUILD/gen" --custom-package com.fx.relay \
  "$BUILD/res-compiled/res.zip"

# 2. Shizuku AARs -> classes.jar on classpath (api/aidl/provider/shared).
for a in api aidl provider shared; do
  mkdir -p "$BUILD/aar/shizuku-$a"
  unzip -o -q "$ANDROID/shizuku-$a.aar" classes.jar -d "$BUILD/aar/shizuku-$a"
done
CP="$ANDROID_JAR:$BUILD/aar/shizuku-api/classes.jar:$BUILD/aar/shizuku-aidl/classes.jar:$BUILD/aar/shizuku-provider/classes.jar:$BUILD/aar/shizuku-shared/classes.jar"

# 3. javac. app-src/.../R.java is the jadx copy, kept for reference only;
#    the aapt2-generated R (identical IDs) is what gets compiled.
find app-src/java -name '*.java' ! -name 'R.java' > "$BUILD/sources.txt"
echo "$BUILD/gen/com/fx/relay/R.java" >> "$BUILD/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 -cp "$CP" -d "$BUILD/classes" @"$BUILD/sources.txt"

# 4. d8: app classes + Shizuku jars -> classes.dex (min-api 26 = minSdk).
"$D8" --release --min-api 26 --lib "$ANDROID_JAR" --output "$BUILD/dex" \
  $(find "$BUILD/classes" -name '*.class') \
  "$BUILD/aar/shizuku-api/classes.jar" "$BUILD/aar/shizuku-aidl/classes.jar" \
  "$BUILD/aar/shizuku-provider/classes.jar" "$BUILD/aar/shizuku-shared/classes.jar"

# 5. Insert dex, zipalign (must precede apksigner v2/v3 signing).
cp "$BUILD/app-unsigned.apk" "$BUILD/app-with-dex.apk"
(cd "$BUILD/dex" && zip -q ../app-with-dex.apk classes.dex)
"$ZIPALIGN" -f -p 4 "$BUILD/app-with-dex.apk" "$BUILD/app-aligned-unsigned.apk"
"$ZIPALIGN" -c -v 4 "$BUILD/app-aligned-unsigned.apk" | tail -1
echo "unsigned aligned: $BUILD/app-aligned-unsigned.apk"

# 6. Sign only if a keystore is supplied via environment.
if [ -n "${KEYSTORE:-}" ]; then
  "$APKSIGNER" sign --ks "$KEYSTORE" --ks-pass "pass:${KS_PASS:?}" \
    --ks-key-alias "${KEY_ALIAS:?}" --key-pass "pass:${KEY_PASS:-$KS_PASS}" \
    --out "$BUILD/app-signed.apk" "$BUILD/app-aligned-unsigned.apk"
  "$APKSIGNER" verify --print-certs -v "$BUILD/app-signed.apk"
  echo "signed: $BUILD/app-signed.apk"
else
  echo "KEYSTORE not set: skipping signing (see header for new-keystore notes)."
fi
