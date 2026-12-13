#!/usr/bin/env bash
set -euo pipefail
SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
export PATH="$SDK/platform-tools:$SDK/emulator:$PATH"
mkdir -p artifacts
adb kill-server || true
mkdir -p "$HOME/.android"
[ -f "$HOME/.android/adbkey" ] || adb keygen "$HOME/.android/adbkey"
adb start-server
emulator -list-avds
emulator -list-avds | grep -Fx emulator-35 >/dev/null || { echo 'Expected emulator-35 on Ubuntu 24.04 image'; exit 1; }
nohup emulator -avd emulator-35 -no-window -no-audio -no-boot-anim -no-snapshot -gpu swiftshader_indirect > artifacts/emulator.log 2>&1 &
EMU_PID=$!
cleanup(){ adb logcat -d > artifacts/logcat.txt 2>&1 || true; adb emu kill >/dev/null 2>&1 || true; kill "$EMU_PID" 2>/dev/null || true; }
trap cleanup EXIT
for i in $(seq 1 150); do
  [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = 1 ] && break
  sleep 2
done
if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != 1 ]; then adb devices; tail -n 60 artifacts/emulator.log; exit 1; fi
sleep 10
adb shell input keyevent 82 || true
python3 ci/emulator_test.py
