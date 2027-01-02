#!/bin/bash
# Puts the finished app, its text and its version on the branch "release-files" for the release button (.github/workflows/release.yml).
# ./release_files.sh [commit on main]: the newest one if left out. GitHub may refuse one whose workflow files differ from the newest.
# The branch always holds one commit, so old apps don't pile up. The signing key is never part of it.
set -e
cd "$(dirname "$0")"
V=$(cat version-name.txt); COMMIT=$(git rev-parse --verify "${1:-origin/main}^{commit}"); T=$(mktemp -d); trap 'rm -rf "$T"' EXIT
git merge-base --is-ancestor "$COMMIT" origin/main || { echo "$COMMIT is not on GitHub yet"; exit 1; }
[ "$(git show "$COMMIT:version-name.txt")" = "$V" ] || { echo "$COMMIT is not version $V"; exit 1; }
cp releases/github/NeonBites.apk "$T/"
tail -n +3 "releases/RELEASE-NOTES-$V.md" > "$T/notes.md" # without the title
echo "$V" > "$T/version.txt"; echo "$COMMIT" > "$T/commit.txt"
(cd "$T" && sha256sum NeonBites.apk > NeonBites.apk.sha256)
URL=$(git remote get-url origin); WHO=$(git config user.name); MAIL=$(git config user.email)
git -C "$T" init -q -b release-files
git -C "$T" add -A
git -C "$T" -c user.name="$WHO" -c user.email="$MAIL" commit -q -m "Neon Bites $V, ready for the release button"
git -C "$T" push -q --force "$URL" release-files
echo "Version $V is ready for the release button"
