#!/bin/bash
# Checks every script for mistakes (4 at a time).
cd "$(dirname "$0")/.."; export GD=${GODOT:-/home/user/godot/Godot_v4.5.1-stable_linux.x86_64}
one() { timeout 50 $GD --headless --check-only --script "res://$1" 2>&1 | grep -A1 'Parse Error' | grep -v '^--' | paste - - ; }
export -f one; ls game/*.gd native/*.gd | xargs -P4 -I{} bash -c 'one {}' | grep -v "Could not resolve class\|because of a parser error\|Could not preload" | sed 's/SCRIPT ERROR: Parse Error: //; s/at: GDScript::reload//'
