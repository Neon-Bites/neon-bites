#!/bin/bash
# pictures, sounds and icons: the same files as the other versions of the game
cd "$(dirname "$0")/.."; G=../neon-bites-godot
mkdir -p assets/img assets/snd/songs; rm -f assets/img/*; cp $G/img/*.webp assets/img/
rm -rf assets/snd; mkdir -p assets/snd/songs; cp $G/snd/*.ogg $G/snd/*.wav assets/snd/; cp $G/snd/songs/*.ogg assets/snd/songs/
R=androidApp/src/main/res; cp $G/icon_fg.png $R/drawable-nodpi/icon_fg.png; cp $G/icon_bg.png $R/drawable-nodpi/icon_bg.png; cp $G/icon_192.png $R/mipmap-xxxhdpi/icon.png; cp $G/icon_192.png $R/mipmap-xhdpi/icon.png
