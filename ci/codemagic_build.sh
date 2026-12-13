#!/usr/bin/env bash
set -euo pipefail
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [ -z "$SDK" ]; then echo 'Android SDK not configured'; exit 1; fi
export ANDROID_HOME="$SDK" ANDROID_SDK_ROOT="$SDK"
export PATH="$SDK/platform-tools:$PATH"
SDKMANAGER=$(command -v sdkmanager || true)
if [ -z "$SDKMANAGER" ]; then SDKMANAGER="$SDK/cmdline-tools/latest/bin/sdkmanager"; fi
# Accept SDK licenses on the ephemeral build machine, then install pinned SDK.
(yes || true) | "$SDKMANAGER" --licenses >/dev/null
"$SDKMANAGER" 'platforms;android-35' 'build-tools;35.0.0' 'platform-tools'
G="$HOME/.valky-build-tools/gradle-8.9"
if [ ! -x "$G/bin/gradle" ]; then
  mkdir -p "$(dirname "$G")"
  TMP=$(mktemp -d)
  trap 'rm -rf "$TMP"' EXIT
  curl -fLsS --retry 3 https://services.gradle.org/distributions/gradle-8.9-bin.zip -o "$TMP/gradle-8.9-bin.zip"
  curl -fLsS --retry 3 https://services.gradle.org/distributions/gradle-8.9-bin.zip.sha256 -o "$TMP/checksum"
  python3 - "$TMP" <<'PY'
import pathlib, hashlib, sys
p=pathlib.Path(sys.argv[1]); expected=(p/'checksum').read_text().split()[0].lower()
h=hashlib.sha256()
with (p/'gradle-8.9-bin.zip').open('rb') as f:
    for block in iter(lambda:f.read(1024*1024),b''): h.update(block)
actual=h.hexdigest()
if actual != expected: raise SystemExit('Gradle checksum mismatch')
PY
  unzip -q "$TMP/gradle-8.9-bin.zip" -d "$(dirname "$G")"
fi
mkdir -p /tmp/valky-state-test
javac -d /tmp/valky-state-test app/src/main/java/dev/valky/preview/StudioState.java ci/StateTest.java
java -cp /tmp/valky-state-test StateTest
"$G/bin/gradle" --no-daemon :app:assembleDebug
mkdir -p artifacts
cp app/build/outputs/apk/debug/app-debug.apk artifacts/Valky-Lock-Studio-debug.apk
