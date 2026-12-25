#!/usr/bin/env bash
set -euo pipefail

# Wait for first-boot provisioning (e.g. com.android.sdksetup) to finish
echo "Waiting for emulator provisioning to complete..."
for i in $(seq 1 30); do
  provisioned=$(adb shell settings get global device_provisioned | tr -d '\r')
  setup_complete=$(adb shell settings get secure user_setup_complete | tr -d '\r')
  if [ "$provisioned" = "1" ] && [ "$setup_complete" = "1" ]; then
    echo "Emulator provisioned after ${i}s."
    break
  fi
  sleep 1
done

# Ensure screen is awake, unlocked, and free of system dialogs
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell settings put global stay_on_while_plugged_in 7
adb shell settings put secure anr_show_background 0
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS || true
adb shell input keyevent KEYCODE_HOME

# Wait briefly for a window to take focus after HOME
for i in $(seq 1 15); do
  focus=$(adb shell dumpsys window | grep -E "mCurrentFocus=" | head -n 1 || true)
  if [ -n "$focus" ] && ! echo "$focus" | grep -q "mCurrentFocus=null"; then
    break
  fi
  sleep 1
done

echo "=== Focused window before tests ==="
adb shell dumpsys window | grep -E "mCurrentFocus|mFocusedApp" || true

set +e
./gradlew connectedDebugAndroidTest --stacktrace -Dorg.gradle.jvmargs="-Xmx2g -XX:MaxMetaspaceSize=1g"
EXIT_CODE=$?
set -e

if [ "$EXIT_CODE" -ne 0 ]; then
  echo "=== Focused window after test failure ==="
  adb shell dumpsys window | grep -E "mCurrentFocus|mFocusedApp" || true
  exit "$EXIT_CODE"
fi
