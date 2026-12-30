#!/usr/bin/env bash
# JVM round-trip test for config sharing with recordings.
# Needs JDK 17 and org.json jar (JSON_JAR, default ~/workspace/tools/downloads/json-20240303.jar).
set -euo pipefail
cd "$(dirname "$0")/../.."
JAVA_HOME="${JAVA_HOME:-$HOME/workspace/tools/jdk-17}"
JSON_JAR="${JSON_JAR:-$HOME/workspace/tools/downloads/json-20240303.jar}"
OUT=build/rec-roundtrip-test
rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/fxrec"
find tests/rec-roundtrip/stubs -name '*.java' > "$OUT/sources.txt"
echo "app-src/java/com/fx/relay/WinStore.java" >> "$OUT/sources.txt"
echo "app-src/java/com/fx/relay/WinCfg.java" >> "$OUT/sources.txt"
echo "app-src/java/com/fx/relay/Lang.java" >> "$OUT/sources.txt"
echo "tests/rec-roundtrip/src/TestMain.java" >> "$OUT/sources.txt"
"$JAVA_HOME/bin/javac" -encoding UTF-8 -cp "$JSON_JAR" -d "$OUT/classes" @"$OUT/sources.txt"
"$JAVA_HOME/bin/java" -Ddsh.fxrec.dir="$PWD/$OUT/fxrec" -cp "$OUT/classes:$JSON_JAR" TestMain
