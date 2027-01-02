#!/bin/bash
# Packs only what the iPhone and iPad app needs into releases/NeonBites-Apple.zip, without the Android parts and the tests
set -e
cd "$(dirname "$0")/.."
OUT="$PWD/../releases"
WORK=$(mktemp -d)
TO="$WORK/NeonBites-Apple"
mkdir -p "$TO/shared/src" "$TO/apple/src" "$TO/assets/snd" "$OUT"

cp -R shared/src/commonMain "$TO/shared/src/"
cp -R apple/src/commonMain apple/src/iosMain "$TO/apple/src/"
cp -R assets/img assets/fonts "$TO/assets/"
cp assets/snd/*.wav "$TO/assets/snd/"
git ls-files iosApp gradlew gradle | while read -r f; do mkdir -p "$TO/$(dirname "$f")"; cp "$f" "$TO/$f"; done

cat > "$TO/settings.gradle.kts" <<'G'
pluginManagement { repositories { mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { mavenCentral() } }
rootProject.name = "NeonBites"
include(":shared", ":apple")
G
cat > "$TO/build.gradle.kts" <<'G'
plugins { kotlin("multiplatform") version "2.2.21" apply false }
G
cat > "$TO/gradle.properties" <<'G'
org.gradle.jvmargs=-Xmx4g
kotlin.code.style=official
kotlin.native.ignoreDisabledTargets=true
G
cat > "$TO/shared/build.gradle.kts" <<'G'
/* The game itself: plain Kotlin, the same code as in the Android app. */
plugins { kotlin("multiplatform") }

kotlin {
    iosArm64()
    iosSimulatorArm64()
}
G
cat > "$TO/apple/build.gradle.kts" <<'G'
/* What is special to Apple: the window, drawing, pictures, touch, sound and the save file. */
plugins { kotlin("multiplatform") }

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "NeonBitesKit"
            isStatic = true
            binaryOption("bundleId", "com.neonbites.kit")
        }
    }
    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation("org.jetbrains.skiko:skiko:0.9.37.3")
        }
    }
}
G
cat > "$TO/README.md" <<G
# Neon Bites for iPhone and iPad, version $(cat ../version-name.txt)

## Open and run it
You need a Mac with Xcode 26 and Java 21 (for example from adoptium.net), and internet the first time.

1. Open \`iosApp/NeonBites.xcodeproj\`.
2. At the top choose an iPhone or iPad simulator and press the play button. The first time takes 10 minutes or more.

On your own iPhone: connect it, choose it at the top, and under **NeonBites > Signing & Capabilities** pick your Apple account as the team. A free account works for your own phone, for 7 days at a time. TestFlight and the App Store need the Apple Developer Program.

## What is where
| Folder | What it is |
|---|---|
| \`iosApp/App\` | The start of the app in Swift, the icon and the privacy file |
| \`iosApp/Tests\` | A robot that plays the app |
| \`iosApp/music\` | The songs |
| \`apple/src\` | Window, touch, drawing, pictures, sound and the save file of an iPhone |
| \`shared/src\` | The game itself, the same as in the Android app |
| \`assets\` | Pictures, letters and short sounds |
G
rm -f "$OUT/NeonBites-Apple.zip"
(cd "$WORK" && zip -qr "$OUT/NeonBites-Apple.zip" NeonBites-Apple)
rm -r "$WORK"
ls -l "$OUT/NeonBites-Apple.zip"
