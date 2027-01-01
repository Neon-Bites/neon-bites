#!/bin/bash
# like run.sh, but with the release engine (real speed): builds first
cd "$(dirname "$0")/.."; GD=${GODOT:-/home/user/godot/Godot_v4.5.1-stable_linux.x86_64}; $GD --headless --export-release "Linux test" build/test.x86_64 2>&1 | grep -E "SCRIPT|Failed"
timeout 80 xvfb-run -a -s "-screen 0 1600x1200x24" build/test.x86_64 --audio-driver Dummy --resolution 1200x540 res://test/test.tscn -- $1 ${2:-/tmp/} 2>&1 | grep -E "draw ms|FAIL|checks|SCRIPT" | head -40
