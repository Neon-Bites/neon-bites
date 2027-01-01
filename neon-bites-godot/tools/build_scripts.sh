#!/bin/bash
# game code -> Godot scripts, then check them
cd "$(dirname "$0")/.." && node tools/convert.js && ${GODOT:-/home/user/godot/Godot_v4.5.1-stable_linux.x86_64} --headless --import >/dev/null 2>&1; tools/check.sh | awk '!s[$0]++'
