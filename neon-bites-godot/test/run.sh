#!/bin/bash
# test/run.sh <what> [folder for pictures] [size]
cd "$(dirname "$0")/.."; timeout ${T:-110} xvfb-run -a -s "-screen 0 1600x1200x24" ${GODOT:-/home/user/godot/Godot_v4.5.1-stable_linux.x86_64} --path . --audio-driver Dummy --resolution ${3:-1200x540} res://test/test.tscn -- $1 ${2:-/tmp/} 2>&1 | grep -v "^ALSA\|^$\|V-Sync\|vsync\|^OpenGL\|^Godot" | awk '!s[$0]++' | cut -c1-210 | head -${L:-45}
