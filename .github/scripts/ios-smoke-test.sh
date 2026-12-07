#!/usr/bin/env bash
# Starts Sketch Beasts in an iPhone simulator on GitHub's Mac and keeps
# pictures, a short video and the app's log, so the iOS app can be checked
# without owning a Mac. Fails if the app has stopped after 20 seconds.
#
# Usage: ios-smoke-test.sh <Xcode derived data folder>
set -euo pipefail

derived_data="$1"
bundle_id="io.github.sillymarvellouschad.sketchbeasts.SketchBeasts"
out_dir="ios-smoke"
mkdir -p "$out_dir"

app_path=$(find "$derived_data/Build/Products" -maxdepth 2 -name '*.app' -print -quit)
if [ -z "$app_path" ]; then
  echo "No .app found under $derived_data/Build/Products" >&2
  exit 1
fi
echo "App: $app_path"

# Pick an iPhone on the newest iOS that this Xcode has.
udid=$(xcrun simctl list devices available --json | python3 -c '
import json, sys
devices = json.load(sys.stdin)["devices"]
for runtime in sorted(devices, reverse=True):
    if "iOS" not in runtime:
        continue
    for device in devices[runtime]:
        if device["name"].startswith("iPhone"):
            print(device["udid"])
            sys.exit(0)
sys.exit("No iPhone simulator found")
')
echo "Simulator: $(xcrun simctl list devices | grep "$udid" | sed 's/^ *//')"

xcrun simctl boot "$udid"
xcrun simctl bootstatus "$udid" -b
xcrun simctl status_bar "$udid" override --time 9:41 --batteryLevel 100 --batteryState charged || true
xcrun simctl install "$udid" "$app_path"

xcrun simctl io "$udid" recordVideo --codec=h264 --force "$out_dir/launch.mp4" &
recorder=$!
sleep 2

xcrun simctl launch "$udid" "$bundle_id"
sleep 4
xcrun simctl io "$udid" screenshot "$out_dir/1-after-4-seconds.png"
sleep 8
xcrun simctl io "$udid" screenshot "$out_dir/2-after-12-seconds.png"
sleep 8
xcrun simctl io "$udid" screenshot "$out_dir/3-after-20-seconds.png"

# Read the list into a variable first: grep -q in a pipe can make
# launchctl fail with SIGPIPE, which pipefail would count as "not running".
services=$(xcrun simctl spawn "$udid" launchctl list)

kill -INT "$recorder"
wait "$recorder" || true

xcrun simctl spawn "$udid" log show --last 5m --style compact \
  --predicate 'process == "SketchBeasts"' > "$out_dir/app-log.txt" || true
cp ~/Library/Logs/DiagnosticReports/SketchBeasts* "$out_dir/" 2>/dev/null || true

if grep -q "$bundle_id" <<< "$services"; then
  echo "Sketch Beasts is still running after 20 seconds."
else
  echo "Sketch Beasts is not running. It may have crashed: see app-log.txt in the artifact." >&2
  exit 1
fi
