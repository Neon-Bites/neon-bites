#!/bin/bash
# Rebuilds NeonBites.apk. Needs the Android SDK (build-tools 35 + platform 34) at $ANDROID_HOME.
set -e; cd "$(dirname "$0")"
SDK=${ANDROID_HOME:?set ANDROID_HOME to your Android SDK}; BT=$SDK/build-tools/35.0.0; AJ=$SDK/platforms/android-34/android.jar
rm -rf build assets/img assets/js assets/css assets/index.html; mkdir -p build/res build/classes build/dex
cp -r ../neon-bites/index.html ../neon-bites/css ../neon-bites/js ../neon-bites/img assets/ 2>/dev/null || true
$BT/aapt2 compile --dir res -o build/res
$BT/aapt2 link -o build/app-unsigned.apk -I $AJ --manifest AndroidManifest.xml -A assets build/res/*.flat
javac -source 8 -target 8 -Xlint:-options -bootclasspath $AJ -classpath $AJ -d build/classes src/com/neonbites/game/*.java 2>&1 | grep -v warning || true
$BT/d8 --lib $AJ --output build/dex build/classes/com/neonbites/game/*.class
(cd build/dex && zip -q ../app-unsigned.apk classes.dex)
$BT/zipalign -f -p 4 build/app-unsigned.apk build/app-aligned.apk
[ -f key.properties ] || { echo "key.properties is missing (password=...)"; exit 1; }
KEYPASS=$(sed -n 's/^password=//p' key.properties)      # kept out of the repository, like the key itself
[ -f neonbites.keystore ] || keytool -genkeypair -keystore neonbites.keystore -alias neonbites -keyalg RSA -keysize 2048 -validity 10000 -storepass "$KEYPASS" -keypass "$KEYPASS" -dname "CN=Neon Bites"
$BT/apksigner sign --ks neonbites.keystore --ks-pass "pass:$KEYPASS" --key-pass "pass:$KEYPASS" --out NeonBites.apk build/app-aligned.apk
echo "Built $(pwd)/NeonBites.apk"
