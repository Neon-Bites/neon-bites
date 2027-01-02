# Neon Bites, phone app in Kotlin

A pure native app for Android, and one for iPhone and iPad in the making: no web page and no game engine inside.

- `shared/` plain Kotlin with nothing from Android in it, shared by the Android and the iPhone app
  - `game/` the game itself, made by `tools/convert.js` from `../neon-bites/js`. Do not edit by hand: change the game there, and every version gets it
  - `engine/` start-up, touch, sound logic, and what the game needs from a phone (`Host.kt`, `Ctx.kt`)
- `androidApp/` only what is special to Android: the screen, drawing, pictures, sounds, the save file
- `tests/twin.js` lets the web version play 63 games and writes them down; `TwinTest` plays them again here and compares every number
- `androidApp/src/test/` more tests: buying, saving, sound, wild tapping, screen shapes, speed

`./build.sh` makes `../releases/NeonBites-Native.apk`. `../release.sh` makes every version at once.

## iPhone and iPad

- `apple/` what is special to Apple: drawing with Skia (the same drawing library Android uses), pictures, sounds, touch, the save file. Only built with `-Papple`
- `iosApp/` the Xcode project. Open `NeonBites.xcodeproj` on a Mac with Xcode 26 and Java 21; it builds the Kotlin code by itself
- `./gradlew -Papple :apple:jvmTest` draws the screens with the iPhone code on any computer, and `tests/compare.py` holds them next to Android's
- `.github/workflows/iphone.yml` builds the app on GitHub's Mac and plays it in a simulated iPhone and iPad
- `tools/apple_zip.sh` packs only the iPhone app's files into `releases/NeonBites-Apple.zip`
- `tools/music.sh` makes the iPhone's music files; run it when a song changes
