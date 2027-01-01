# Neon Bites – Android app

`NeonBites.apk` is the whole game packed as an Android app (works offline, saves on the phone).

## Install on your phone
1. Send `NeonBites.apk` to your phone (email it to yourself, Google Drive, USB cable, WhatsApp to yourself…).
2. On the phone, tap the file. Android asks to allow installing apps from this source
   (e.g. "Chrome" or "Files") – tap **Settings → Allow from this source**, go back, tap **Install**.
3. If Play Protect says it doesn't recognise the developer, tap **More details → Install anyway**
   (it's your own app, it just isn't on the Play Store).
4. Open **Neon Bites** from your apps. Turn the phone sideways. The phone's back button opens the pause menu.

## Updating
Rebuild with `./build.sh` (needs the Android SDK, build-tools 35 + platform 34, at `$ANDROID_HOME`).
It copies the latest game from `../neon-bites`. **Keep `neonbites.keystore`** – updates must be signed
with the same key or Android refuses to install them over the old version (you'd have to uninstall,
which deletes your save).

## Play Store
To publish on Google Play you need a Google Play developer account (one-off $25) and an .aab bundle
instead of an .apk; this project can be moved into Android Studio for that.
