#!/bin/bash
# iPhones cannot play .ogg files: make .m4a ones from them (only when the music changes)
cd "$(dirname "$0")/.."; mkdir -p iosApp/music/songs
for f in assets/snd/*.ogg assets/snd/songs/*.ogg; do
  o="iosApp/music/${f#assets/snd/}"; o="${o%.ogg}.m4a"; [ "$o" -nt "$f" ] || echo "$f|$o"
done | xargs -P 3 -I{} bash -c 'IFS="|" read -r a b <<< "{}"; ffmpeg -v error -y -i "$a" -map 0:a -map_metadata -1 -c:a aac -b:a 112k "$b"'
