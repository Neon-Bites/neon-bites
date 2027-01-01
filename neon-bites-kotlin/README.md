# Neon Bites, Android app in Kotlin

A pure native Android app: no web page and no game engine inside.

- `shared/` plain Kotlin with nothing from Android in it, meant to be reused for an iPhone version
  - `game/` the game itself, made by `tools/convert.js` from `../neon-bites/js`. Do not edit by hand: change the game there, and every version gets it
  - `engine/` start-up, touch, sound logic, and what the game needs from a phone (`Host.kt`, `Ctx.kt`)
- `androidApp/` only what is special to Android: the screen, drawing, pictures, sounds, the save file
- `tests/twin.js` lets the web version play 63 games and writes them down; `TwinTest` plays them again here and compares every number
- `androidApp/src/test/` more tests: buying, saving, sound, wild tapping, screen shapes, speed

`./build.sh` makes `../releases/NeonBites-Native.apk`. `../release.sh` makes every version at once.

For an iPhone app: add the iOS targets in `shared/build.gradle.kts`, write the iPhone counterparts of `AndroidPlatform`, `AndroidCtx`, `Sounds` and `GameView`, and build on a Mac.
