#!/bin/bash
# One command after every change: builds the PC version (zip) AND the Android app (apk).
#   ./release.sh   ->  releases/NeonBites-PC.zip  +  releases/NeonBites.apk   (web version)
#                      releases/NeonBites-Native.apk      (Kotlin version, made from the same game code)
#                      releases/NeonBites-Native-PC.zip   (Godot version, made from the same game code)
set -e; cd "$(dirname "$0")"
export ANDROID_HOME=${ANDROID_HOME:-/home/user/.android-sdk}
if [ ! -x "$ANDROID_HOME/build-tools/35.0.0/d8" ]; then        # first run: fetch the Android build tools
  mkdir -p "$ANDROID_HOME" && cd "$ANDROID_HOME"
  curl -sSfL -o clt.zip https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -qo clt.zip && mkdir -p cmdline-tools/latest && mv cmdline-tools/bin cmdline-tools/lib cmdline-tools/NOTICE.txt cmdline-tools/source.properties cmdline-tools/latest/ 2>/dev/null || true
  yes | ./cmdline-tools/latest/bin/sdkmanager --sdk_root="$ANDROID_HOME" "platforms;android-34" "build-tools;35.0.0" >/dev/null
  cd - >/dev/null
fi
# bump the app version so the new APK installs over the old one (keeps your save)
M=neon-bites-android/AndroidManifest.xml
V=$(grep -o 'versionCode="[0-9]*"' $M | grep -o '[0-9]*'); V=$((V+1))
sed -i "s/versionCode=\"[0-9]*\"/versionCode=\"$V\"/; s/versionName=\"[^\"]*\"/versionName=\"1.$V\"/" $M
mkdir -p releases
./neon-bites-android/build.sh | tail -1
cp neon-bites-android/NeonBites.apk releases/NeonBites.apk
rm -f releases/NeonBites-PC.zip && zip -qr releases/NeonBites-PC.zip neon-bites
./neon-bites-godot/build.sh            # first: it also makes the pictures the Kotlin app uses
./neon-bites-kotlin/build.sh
rm -f releases/NeonBites-Google-Play.zip; zip -qj releases/NeonBites-Google-Play.zip releases/NeonBites-Play.aab neon-bites-play/STORE-PAGE.md; (cd neon-bites-play; zip -qr ../releases/NeonBites-Google-Play.zip pictures screenshots)          # all that Google Play needs
echo "Version 1.$V ready:"; ls -la releases
