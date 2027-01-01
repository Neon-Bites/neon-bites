# Neon Bites

The game itself: a landscape (16:9) cooking game at a sunny beach, made with plain HTML canvas and JavaScript. No engine, no build step, nothing to install. The Android and Windows versions are converted from this folder, so **every change starts here**.

## Play it
Open `index.html` in a browser. Click or tap to cook, flip and pour; drag food and drinks to where they belong. **Esc** or **P** pauses.

## Where things are
| File in `js/` | What it does |
|---|---|
| `config.js` | All the numbers: shops, prices, foods, upgrades, difficulty, map |
| `save.js` | The saved game |
| `audio.js`, `sounds.js`, `songs/` | Playing sound; the sound files; one song per shop |
| `art.js` | Small drawing helpers |
| `skin.js`, `realism.js` | Everything drawn in code, also used until a picture has loaded |
| `sprites.js` | Puts the painted pictures from `img/` on the screen |
| `fx.js` | Steam, smoke, coins, floating words, shake |
| `entities/station.js` | Cookers, topping bar, drinks machine, bin |
| `entities/plate.js` | Plates, racks and the food warmer |
| `entities/customer.js` | Customers, their orders and patience |
| `game.js` | One shift: customers arriving, serving, money, combo, fever |
| `shift.js` | The challenge of each shift, the food critic, decorations |
| `neon.js` | Sunset, Neon Rush and the seagull |
| `regulars.js`, `talk.js`, `reviews.js` | Regular customers, what people say, comments and reputation |
| `boosts.js`, `styles.js`, `awards.js`, `missions.js`, `daily.js` | The shop, looks, achievements, missions, daily gifts |
| `secrets.js`, `eggs.js` | Secret codes and hidden surprises |
| `tutorial.js`, `tips.js` | Chef Pip's lesson; the loading screen tips |
| `gui.js` | The look of buttons, windows and icons |
| `ui.js` | Every menu screen, the map and the top bar |
| `input.js`, `main.js` | Mouse, touch and keys; starting up and switching screens |

`index.html` loads them in order, and the order matters: later files build on earlier ones.

## Changing things
- **Balance:** the numbers at the top of `config.js`, and `CONFIG.DIFFICULTY`.
- **A new shop:** one entry in `CONFIG.SHOPS`, plus its pictures in `img/` and a song in `js/songs/`.
- **A new achievement, mission, tip or surprise:** one line in the list in its file.
- **Layout of the code:** `.prettierrc.json` in the main folder holds the style. Run `npx prettier@3 --write "js/*.js" "js/entities/*.js" "!js/sounds.js"`.
- **Converters:** a few exact lines of code are swapped for the Android and PC versions (`PATCH` in `native_parts.js` and `parts.js`). If one of those lines changes, the converter stops and names it.

Pictures are made in Blender with the scripts in `../art3d`. Fonts: Lilita One and Fredoka (SIL Open Font License).
