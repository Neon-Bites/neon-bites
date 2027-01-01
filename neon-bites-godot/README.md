# Neon Bites, native version (Godot 4.5)

The Android app and Windows program, without any web page inside. The game rules, screens and art come from `../neon-bites/js`:
`tools/convert.js` turns that code into Godot scripts, so a change made there reaches every version.

- `./build.sh` makes `../releases/NeonBites-Native.apk` and `NeonBites-Native-PC.zip` (`SAME=1 ./build.sh` keeps the version number)
- `game/` is generated: do not edit it. `native/` is hand-written: drawing (`canvas.gd`), sound, pictures, touch/keys/screen size (`main.gd`)
- `tools/native_parts.js` holds the few functions that are written differently for Godot
- `test/run.sh <play|buy|tut|same|shots>` runs the automatic checks; `saveA`, then `saveB "/tmp/ keep"`, checks saving
- Android package: `com.neonbites.app`, shown as "Neon Bites", signed with `../neon-bites-android/neonbites.keystore`. Keep that key: updates need it.
