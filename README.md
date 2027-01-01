# Neon Bites

A bright, cartoony cooking game by the sea. Cook, drag the food to hungry customers, keep the combo going, and grow from one hot dog stand to 17 restaurants.

## What is in here
| Folder | What it is |
|---|---|
| `neon-bites` | The game itself (web version, plain JavaScript). **Every change starts here.** Open `index.html` in a browser to play. |
| `neon-bites-kotlin` | The Android app. Its game rules are converted from `neon-bites`. |
| `neon-bites-godot` | The Windows PC version, also converted from `neon-bites`. |
| `neon-bites-android` | An older Android build that wraps the web version. |
| `art3d` | The scripts that make the pictures in Blender. |
| `release.sh` | Builds everything into `releases/`. |

The signing key for the Android app is not in this repository, on purpose. Without `neonbites.keystore` and `key.properties` in `neon-bites-android`, the Android builds can't be signed.
