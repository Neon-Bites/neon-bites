#!/bin/bash
# Builds the PC app from the game code:  ./build.sh  ->  releases/NeonBites-Native-PC.zip
#   ANDROID=1 ./build.sh also makes build/NeonBites.apk, the old Android app (the Android app now comes from ../neon-bites-kotlin)
set -e; cd "$(dirname "$0")"; HERE=$PWD; OUT=$HERE/../releases
export GODOT=${GODOT:-/home/user/godot/Godot_v4.5.1-stable_linux.x86_64} ANDROID_HOME=${ANDROID_HOME:-/home/user/.android-sdk}
export GODOT_ANDROID_KEYSTORE_RELEASE_PATH=$HERE/../neon-bites-android/neonbites.keystore GODOT_ANDROID_KEYSTORE_RELEASE_USER=neonbites GODOT_ANDROID_KEYSTORE_RELEASE_PASSWORD="$(sed -n 's/^password=//p' "$HERE/../neon-bites-android/key.properties")"
E=~/.config/godot/editor_settings-4.5.tres                       # where Godot finds Java and the Android tools
grep -q 'android_sdk_path = "/' $E || { sed -i '/export\/android\/\(java\|android\)_sdk_path/d' $E; printf 'export/android/java_sdk_path = "%s"\nexport/android/android_sdk_path = "%s"\n' "$(dirname "$(dirname "$(readlink -f "$(which javac)")")")" "$ANDROID_HOME" >> $E; }
cp ../neon-bites/img/*.webp img/                                  # pictures, then the ones that need baking
node tools/bake.js
BAD=$(tools/build_scripts.sh | grep -v '^converted' || true); [ -z "$BAD" ] || { echo "$BAD"; exit 1; }
V=${SAME:+$(cat version.txt)}; V=${V:-$(($(cat version.txt)+1))}; echo $V > version.txt; NAME=$(cat ../version-name.txt)      # SAME=1 ./build.sh keeps the number
sed -i "s/^version\/code=.*/version\/code=$V/; s/^version\/name=.*/version\/name=\"$NAME\"/; s/_version=\"[0-9.]*\"/_version=\"$NAME.0.0\"/" export_presets.cfg; sed -i "s/^config\/version=.*/config\/version=\"$NAME\"/" project.godot
mkdir -p build/NeonBites "$OUT"; rm -f build/NeonBites.apk build/NeonBites/*
[ -z "$ANDROID" ] || $GODOT --headless --export-release Android build/NeonBites.apk > build/android.log 2>&1 || true
$GODOT --headless --export-release Windows build/NeonBites/NeonBites.exe > build/windows.log 2>&1 || true
[ -s build/NeonBites/NeonBites.exe ] || { grep -h ERROR build/*.log; exit 1; }
rm -f "$OUT/NeonBites-Native-PC.zip"; (cd build && zip -qr "$OUT/NeonBites-Native-PC.zip" NeonBites)
echo "Native version $NAME (build $V) ready"
