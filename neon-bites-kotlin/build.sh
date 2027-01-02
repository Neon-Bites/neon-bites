#!/bin/bash
# Builds the Kotlin Android app from the game code:  ./build.sh  ->  releases/NeonBites-Native.apk
#   and releases/NeonBites-Play.aab, the file for Google Play
#   SAME=1 ./build.sh keeps the version number
set -e; cd "$(dirname "$0")"; export ANDROID_HOME=${ANDROID_HOME:-/home/user/.android-sdk}
tools/assets.sh                                    # pictures, sounds and icons
(cd tools && node convert.js) | grep converted     # the game rules, from ../neon-bites
[ -n "$SAME" ] || echo $(($(cat version.txt) + 1)) > version.txt
G=${GRADLE:-gradle}; mkdir -p build ../releases
$G --console=plain -q :androidApp:assembleRelease :androidApp:bundleRelease > build/release.log 2>&1 || { grep "^e:\|went wrong" -A4 build/release.log | head -20; exit 1; }
cp androidApp/build/outputs/apk/release/androidApp-release.apk ../releases/NeonBites-Native.apk
cp androidApp/build/outputs/bundle/release/androidApp-release.aab ../releases/NeonBites-Play.aab
echo "Kotlin app version $(cat ../version-name.txt) (build $(cat version.txt)) ready"
