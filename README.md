# Neon Bites

A bright, cartoony cooking game by the sea. Cook, drag the food to hungry customers, keep the combo going, and grow from one hot dog stand to 17 restaurants.

<p align="center"><img src=".github/images/screenshot.jpg" width="640" alt="The start screen of Neon Bites"></p>

<p align="center"><a href="https://github.com/Neon-Bites/neon-bites/releases/latest/download/NeonBites.apk"><img src=".github/images/button.png" width="340" alt="Download for Android"></a></p>

<p align="center">Free, 31 MB, for Android 7 or newer. This is an early version, so you may find bugs: <a href="https://github.com/Neon-Bites/neon-bites/issues">tell us about them</a>.</p>

<p align="center"><a href="https://neon-bites.github.io/neon-bites/"><b>Try the free demo in your browser</b></a></p>

## How to install it
1. On your Android phone, tap the green button above.
2. Open **NeonBites.apk** when the download is done.
3. If Android asks, allow your browser to install apps, then tap **Install**.

Android may warn you because the game does not come from the Play Store. To update, download it again and install it over the old one. You keep your progress.

## What is in here
| Folder | What it is |
|---|---|
| `neon-bites` | The game itself (web version, plain JavaScript). **Every change starts here.** Open `index.html` in a browser to play. |
| `neon-bites-kotlin` | The Android app, and the iPhone app in the making. The game rules are converted from `neon-bites`. |
| `neon-bites-godot` | The Windows PC version, also converted from `neon-bites`. |
| `neon-bites-android` | An older Android build that wraps the web version. |
| `neon-bites-site` | The [website](https://neon-bites.github.io/neon-bites/) with the small demo. |
| `neon-bites-play` | The Google Play page: texts, answers and pictures. |
| `art3d` | The scripts that make the pictures in Blender. |
| `release.sh` | Builds everything into `releases/`. |
| `release_files.sh` | Puts the finished app on the branch `release-files`. After that, [the release button](https://github.com/Neon-Bites/neon-bites/actions/workflows/release.yml) makes the release. |

The signing key for the Android app is not in this repository, on purpose. Without `neonbites.keystore` and `key.properties` in `neon-bites-android`, the Android builds can't be signed.
