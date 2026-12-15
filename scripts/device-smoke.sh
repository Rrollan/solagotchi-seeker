#!/usr/bin/env bash
# For a disposable emulator with the debug and instrumentation APKs already installed.
set -euo pipefail
classes=(DeviceTest PocketDeviceTest AgeJourneyDeviceTest PaymentMatchTest TransferQrTest MarketSnapshotTest ProfileStatusDeviceTest WidgetSurfaceTest ScoutTagTest GrowthDeviceTest TerraceNativeTest)
targets=""
for name in "${classes[@]}"; do
  targets="${targets:+$targets,}com.solagotchi.$name"
done
out="$(adb shell am instrument -w -e class "$targets" com.solagotchi.test/androidx.test.runner.AndroidJUnitRunner)"
printf '%s\n' "$out"
grep -Eq '^OK \([1-9][0-9]* tests\)' <<<"$out"
