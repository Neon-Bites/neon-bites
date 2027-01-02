#!/bin/bash
# Xcode runs this first: it builds the Kotlin code and puts the pictures and sounds into the app
set -e
cd "$SRCROOT/.."
[ -n "$JAVA_HOME" ] || export JAVA_HOME="$(/usr/libexec/java_home -v 21)"

./gradlew -q -Papple :apple:embedAndSignAppleFrameworkForXcode

RESOURCES="$TARGET_BUILD_DIR/$UNLOCALIZED_RESOURCES_FOLDER_PATH"
mkdir -p "$RESOURCES/snd"
rsync -a --delete assets/img assets/fonts iosApp/music "$RESOURCES/"
rsync -a assets/snd/*.wav "$RESOURCES/snd/"
