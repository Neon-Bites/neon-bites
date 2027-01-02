# The website
The front page and a small demo: Chef Pip's tutorial and its trial game. Anything else asks the player to download the game.

- `node build.js` makes the website in `out/`, with only the pictures and songs the demo needs. `node test.js` plays it and tries to get past the limits.
- **Google Play:** when the game is there, put its link in `PLAY` at the top of `src/get.js`. The "coming soon" buttons then become real ones.
- The Android and Windows buttons always use the newest files attached to the releases on GitHub.
- `.github/workflows/website.yml` puts it online after every change (Settings, Pages, Source: GitHub Actions).
