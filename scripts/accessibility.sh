#!/usr/bin/env bash
# The accessibility leg, counted.
#
# The four classes are the phone's own ear, and Gradle's connected task can
# print BUILD SUCCESSFUL while its runner records zero tests: a wedged package
# manager installs nothing, the runner reports the failure, and the task still
# exits 0. A green exit with an empty result is a red leg (owner decision,
# 23.9). So this script owns the install and the count:
#
#   * each uninstall gets 60 seconds and each install 180, so a wedged adb
#     fails in about three minutes instead of hanging for half an hour;
#   * the four classes run through am instrument on quran_phone;
#   * the runner must say OK with a test count, every class must have run,
#     no test may have failed or been ignored, and the class counts must add
#     up to the runner's own count.
#
# The raw output and the install logs land in app/build/outputs/accessibility/.
# Run it with quran_phone booted and quiet.

set -euo pipefail

cd "$(dirname "$0")/.."

if [ -z "${JAVA_HOME:-}" ] && [ -d "/c/Program Files/Android/Android Studio/jbr" ]; then
  export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
fi

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$SDK" ] && [ -f local.properties ]; then
  SDK=$(sed -n 's/^sdk\.dir=//p' local.properties | tr -d '\r')
fi
SDK="${SDK//\\//}"
[ -n "$SDK" ] || { echo "no Android SDK: set ANDROID_HOME or local.properties" >&2; exit 1; }
ADB="$SDK/platform-tools/adb"
[ -x "$ADB.exe" ] && ADB="$ADB.exe"
[ -x "$ADB" ] || { echo "no adb at $ADB" >&2; exit 1; }

SERIAL="${ANDROID_SERIAL:-}"
if [ -z "$SERIAL" ]; then
  SERIAL=$("$ADB" devices | awk '$2 == "device" { print $1; exit }')
fi
[ -n "$SERIAL" ] || { echo "no device: boot quran_phone first" >&2; exit 1; }

AVD=$("$ADB" -s "$SERIAL" shell getprop ro.boot.qemu.avd_name 2>/dev/null | tr -d '\r')
if [ "$AVD" != "quran_phone" ]; then
  echo "the accessibility leg runs on quran_phone, not '${AVD:-a physical device}'" >&2
  exit 1
fi

APP="io.github.muntasimulhaque.quran"
TEST_APP="$APP.test"
RUNNER="$TEST_APP/io.github.muntasimulhaque.quran.QuranTestRunner"
CLASSES="io.github.muntasimulhaque.quran.AccessibilityTest,io.github.muntasimulhaque.quran.LargeTextTest,io.github.muntasimulhaque.quran.ReadingSemanticsTest,io.github.muntasimulhaque.quran.KeyboardFocusTest"
LOG_DIR="app/build/outputs/accessibility"
CLEAN=$(mktemp)
trap 'rm -f "$CLEAN"' EXIT
mkdir -p "$LOG_DIR"

echo "building the app and its test APK"
./gradlew :app:assembleDebug :app:assembleDebugAndroidTest --console=plain

echo "clean install on $SERIAL"
for package in "$APP" "$TEST_APP"; do
  timeout 60 "$ADB" -s "$SERIAL" uninstall "$package" >/dev/null 2>&1 || true
  if "$ADB" -s "$SERIAL" shell pm path "$package" >/dev/null 2>&1; then
    echo "could not remove $package; the clean install is not clean" >&2
    exit 1
  fi
done

install_apk() {
  local apk=$1 name=$2
  echo "installing $name (180s limit)"
  if ! timeout 180 "$ADB" -s "$SERIAL" install -r -t "$apk" > "$LOG_DIR/install-$name.log" 2>&1; then
    echo "install of $name failed or timed out after 180s" >&2
    tail -20 "$LOG_DIR/install-$name.log" >&2 || true
    exit 1
  fi
}
install_apk "app/build/outputs/apk/debug/app-debug.apk" app
install_apk "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk" test

echo "running the four accessibility classes (1800s limit)"
set +e
timeout 1800 "$ADB" -s "$SERIAL" shell am instrument -w -r -e class "$CLASSES" "$RUNNER" > "$LOG_DIR/instrumentation.log" 2>&1
CODE=$?
set -e
if [ "$CODE" -eq 124 ]; then
  echo "the accessibility run timed out after 1800s" >&2
  exit 1
fi
if [ "$CODE" -ne 0 ]; then
  echo "am instrument exited $CODE" >&2
  tail -40 "$LOG_DIR/instrumentation.log" >&2 || true
  exit 1
fi

tr -d '\r' < "$LOG_DIR/instrumentation.log" > "$CLEAN"
FINAL=$(grep -E '^[[:space:]]*OK \([0-9]+ tests?\)[[:space:]]*$' "$CLEAN" | tail -1 || true)
if [ -z "$FINAL" ]; then
  echo "the runner did not report OK; the leg is red" >&2
  grep -E 'FAILURES!!!|Tests run:' "$CLEAN" | tail -5 >&2 || true
  tail -40 "$LOG_DIR/instrumentation.log" >&2 || true
  exit 1
fi
TOTAL=$(printf '%s\n' "$FINAL" | sed -E 's/.*OK \(([0-9]+) tests?\).*/\1/')
if [ "$TOTAL" -lt 1 ]; then
  echo "the runner reported zero tests; the leg is red" >&2
  exit 1
fi

FAILED=$(grep -c 'INSTRUMENTATION_STATUS_CODE: -[12]' "$CLEAN" || true)
IGNORED=$(grep -c 'INSTRUMENTATION_STATUS_CODE: -3' "$CLEAN" || true)
if [ "$FAILED" -ne 0 ] || [ "$IGNORED" -ne 0 ]; then
  echo "the runner recorded $FAILED failed and $IGNORED ignored tests; the leg is red" >&2
  exit 1
fi

SUM=0
for class in ${CLASSES//,/ }; do
  COUNT=$(awk -v c="$class" '
    /^INSTRUMENTATION_STATUS: class=/ { cls = substr($0, index($0, "class=") + 6) }
    /^INSTRUMENTATION_STATUS: test=/ {
      t = substr($0, index($0, "test=") + 5)
      if (cls == c) {
        key = cls SUBSEP t
        if (!(key in seen)) { seen[key] = 1; n++ }
      }
    }
    END { print n + 0 }
  ' "$CLEAN")
  if [ "$COUNT" -lt 1 ]; then
    echo "the gate is red: ${class##*.} ran no tests" >&2
    exit 1
  fi
  if [ "$COUNT" -eq 1 ]; then
    printf '  %s: 1 test\n' "${class##*.}"
  else
    printf '  %s: %d tests\n' "${class##*.}" "$COUNT"
  fi
  SUM=$((SUM + COUNT))
done
if [ "$SUM" -ne "$TOTAL" ]; then
  echo "the gate is red: the four classes add up to $SUM, the runner reported $TOTAL" >&2
  exit 1
fi

echo "the accessibility leg is green: $TOTAL tests across the four classes"
