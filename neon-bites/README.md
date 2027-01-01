# Neon Bites

A landscape (16:9) time-management cooking game at a sunny beach street-food stand.
It's built with plain **HTML5 Canvas + JavaScript**: no engine, no build step, no installs.

## Play it on your PC right now
1. Download or copy the whole `neon-bites` folder.
2. Double-click `index.html`. It opens in Chrome, Edge or Firefox and fills the window in 16:9.
3. Use the mouse instead of taps. **Esc** or **P** pauses.

(Optional: for a phone preview, press F12 in Chrome → the phone icon → pick a phone, then rotate it to landscape.)

## How to play
| Station | What to do | Twist |
|---|---|---|
| **Grill** | Tap an empty burner to cook a patty | Tap **FLIP!** at halfway, or it burns |
| **Fryer** (level 2+) | Tap to fry chips; finished chips go to the **Fries rack** (3 cartons) | None: it just cooks |
| **Ramen** (level 3+) | Tap a pot to boil noodles | Tap **STIR!** in time or it boils over and loses progress |
| **Drinks** | Tap to pour; finished cups go to the **Drinks rack** (3 cups), not a food plate | Buy **Auto-refill** and it pours the next cup by itself |
| **Buns** | Tap to put a bun on a free plate | Patties go onto a waiting bun to make a burger |
| **Trash** | Tap trash, then a plate or a cup, to bin it | Tap burnt food to throw it away |

- When food is done (✓), tap it to move it to a plate. If you leave it, steam warns you and then it burns: the screen shakes and flashes red.
- Tap a finished plate (**SERVE**) and it goes to the customer who has the least patience left and wants it.
- **Combo:** serve again within 6 seconds for up to ×2.5 pay.
- **Heat gauge:** fast serves fill it, while burning food or losing a customer drains it. When it's full you get **FEVER**: 10 seconds of Double Tips.
- Each level lasts 60 seconds. Reach the coin target to pass; 1.75× and 2.75× the target earn 2 and 3 stars.
- **Difficulty** (title screen): Easy = 75 s levels, more patience, slower burning, lower targets. Hard = 50 s, less patience, faster burning, higher targets. Tune it in `CONFIG.DIFFICULTY`.
- **Upgrades** (title screen or after a level): Turbo burners, Extra plate, Premium menu, Auto-refill.

## Project structure
```
neon-bites/
├── index.html            – loads the scripts in order
├── css/style.css         – centres the 16:9 canvas
├── assets/               – put your PNG sprites here
└── js/
    ├── config.js         – ALL tuning: level rules, foods, stations, upgrades, colours, sprites
    ├── save.js           – localStorage save (coins, levels, stars, upgrades)
    ├── audio.js          – synth sound effects (swap for real audio later)
    ├── art.js            – basic drawing helpers
    ├── skin.js           – the beach look: glossy food, steel stations, beach background, plates
    ├── tips.js           – the tips on the loading screen (add your own lines here)
    ├── neon.js           – sunset, Neon Rush and the seagull
    ├── regulars.js       – the 12 customers: names, quirks, hearts and gifts
    ├── tutorial.js       – Chef Pip's lesson and trial game (steps are one list)
    ├── gui.js            – the look of all menus: icons, buttons, windows with ribbons, bars, counters
    ├── sprites.js        – draws the glossy cartoon pictures from img/ (food, cookers, people, beach, map)
    ├── fx.js             – particles (steam, smoke, coins), floating text, shake, flash
    ├── entities/
    │   ├── station.js    – CookSlot state machine + Cook/Source/Trash stations
    │   ├── plate.js      – assembly plates + fries and drinks racks
    │   └── customer.js   – customers, orders, patience bars
    ├── game.js           – level loop: spawning, serving, economy, combo, heat/fever
    ├── ui.js             – HUD, menus, buttons
    ├── input.js          – Pointer Events (mouse + touch, one code path)
    └── main.js           – boot, 9:16 resize, game loop, screen switching
```

## Extending it
- **New food station:** add an entry to `CONFIG.STATIONS` (`kind:'cook'`, a position, `produces`, `cookTime`, `burnTime`, `twist`), a food in `CONFIG.FOODS`, add it to `menuFor()`, and draw it in `Art.food()`. A brand-new twist means one `case` in `CookSlot.update()` / `tap()`.
- **Levels:** change `targetFor`, `menuFor`, `maxItemsFor` and `patienceFor` in `config.js`.
- **Your own art:** save `assets/burger.png` (etc.) and add `burger: 'assets/burger.png'` to `CONFIG.SPRITES`. It replaces the placeholder automatically.
- **Rename the game:** change `GAME_NAME` and the title text in `ui.js` / `index.html`.

## Turning it into a phone app (later)
Use **Capacitor**, which wraps this folder as a native Android or iOS app:
```
npm init -y
npm install @capacitor/core @capacitor/cli @capacitor/android
npx cap init "Neon Bites" com.yourname.neonbites --web-dir .
npx cap add android
npx cap open android          # builds/runs in Android Studio
```
(iOS: `npm install @capacitor/ios`, `npx cap add ios`; this needs a Mac with Xcode.)
Lock the orientation to landscape in Android Studio (`android:screenOrientation="sensorLandscape"`).

## World map & shops
Tap **🗺 MAP** on the title screen. The map is a seaside town seen from above, bigger than the screen in both
directions. Drag it any way you like (flick to glide), press the four arrow buttons (hold to keep moving), or use
the keyboard arrow keys (two at once = diagonal). Zoom with a pinch, the mouse wheel, the + and − keys or the + and −
buttons; tapping a shop while zoomed out flies in to it. Shops you don't own are grey, and the next
one to save for has a progress sign. Plot positions are in `CONFIG.MAP` (js/config.js).
Each shop sells one food plus drinks: **Bun Intended** (burgers, free), **Slice Slice Baby** (pizza, 250 shells),
**Taco 'Bout It** (tacos, 600 shells), **Oodles of Noodles** (ramen, 1000 shells), **Top Dog** (1500 shells),
**Glaze of Glory** (2200 shells) and **How We Roll** (3000 shells). Shells and upgrades are shared; each
shop keeps its own levels and stars. Add a shop with one entry in `CONFIG.SHOPS` (js/config.js).

## Sound and music
- Three original tunes (menus, cooking, Neon Rush) and 26 sounds, all made by `neon-bites-godot/tools/sounds.py`; running it writes `js/sounds.js` and the Godot files. `App.sound()` picks the music; volumes are at the top of `js/audio.js`.
- Every shop has its own song in the style of its food (`js/songs/<shop>.js`, made by `neon-bites-godot/tools/songs.py`); it is loaded when you play there. The menus and the Neon Rush have their own music.
- SETTINGS (gear on the start screen, button in the pause menu): a volume slider and an on/off button each for music and sound effects. Off is instant, and everything is saved.

## Achievements (`js/awards.js`)
- 18 achievements in three kinds. EASY gives shells and a shop boost, MEDIUM gives **Double money** (2x for one shift), HARD gives **Gold rush** (3x for 60 seconds), Double money and 2000 shells.
- Prizes are collected with GET PRIZE and switched ON or off at the bottom of the screen. The one that is ON is used up at the first sale of the next shift. Money boosts never multiply each other.
- To add one: a new line in `Awards.LIST` (goal `n`, and `now` = how far the player is).

## Shift extras (`js/shift.js`)
- **Challenge:** one extra goal per shift (five-star comments, no burning, combo, FEVER...), shown on the level card, the pause menu and the results, with a shell reward.
- **Secret food critic** (from level 3): once per shift a customer called ??? carries a notebook. Their review counts five times, and 4+ stars earns a bonus.
- **Decorations:** flags at POPULAR, flags and gold stars at FAMOUS, cobwebs at QUIET, cobwebs and flies at AVOIDED.

## The SHOP (boosts)
- Start screen > SHOP: Extra time (+30 s), Money boost (+50%), Calm crowd (+40% patience), paid with shells. One of each you own is switched on in the next shift and used up at the first sale.
- Prices follow the goal of the level you are on. Everything is in `js/boosts.js`.
- Shell packs for real money show **SOON**: they need Google Play's payment system (developer account + published app) before they can work.

## Customer comments & reputation
- Every customer says something when they get their food (or walk out), and it is about what really happened: waiting time, hot / cold / reheated food, something burning in the kitchen.
- The 1-5 stars in the bubble are the shift's rating. Each review also moves that restaurant's **reputation** (saved per shop, starts at 3.0).
- AVOIDED / QUIET / NICE PLACE / POPULAR / FAMOUS: a better name brings customers faster and changes tips from -50% to +50%.
- Food on a plate is hot for 9 s and cold after 24 s. All numbers and all lines are at the top of `js/reviews.js`.

## Difficulty: customers, toppings and drinks
| | Customers at once | Toppings per shop | Drink flavours | Money boost |
|---|---|---|---|---|
| Easy | 3 | none to choose | cola | none |
| Medium | 4 | 2 | cola, orange | +10% |
| Hard | 5 | 3 | cola, orange, lemonade | +25% |

On Normal and Hard every order shows the toppings it needs under the food: tap the matching bins (+1 shell each)
and pour drinks from the matching tap. Normal uses the first 2 toppings in the shop's list. All of this is
set in `CONFIG.DIFFICULTY`; where customers stand is `CONFIG.CUSTOMER_X`.

## Shifts, ratings & upgrades
Shifts last 2:30 (Easy), 2:00 (Normal) or 1:40 (Hard); the coin goal grows with the shift length.
Every customer leaves a 1–5 star review (fast service and combos score high, walk-outs score 1);
the results screen shows your average rating, a verdict, sample reviews and your best ever.
Upgrades: Turbo burners, Extra plate, Premium menu, Auto-refill, Comfy benches (patience),
Tip jar (+2 shell tips), Non-stick pans (slower burning) and Party lights (longer Fever).
Upgrades are bought **per shop**: a new shop starts with none, and each shop has its own themed
upgrades (e.g. Slice Slice Baby's "Hotter wood fire", Oodles of Noodles's "Pressure pot") that cost more in pricier shops.
See `CONFIG.SHOP_UPGRADES` in js/config.js.

### Unique shop upgrades & kitchens
Each shop has one gold ★ upgrade of its own: Robo spatula (beach – burgers flip themselves),
Pizza peel (pizzas slide onto plates), Fiesta combo (taco – bigger combos), Noodle robot (ramen – auto-stir).
Every shop also has its own kitchen layout (`layout` in CONFIG.SHOPS) and materials: steel (beach),
marble & brick (pizza), talavera tiles (taco) and dark wood (ramen), drawn as 3D cabinets in js/skin.js.

On Normal and Hard, the toppings sit in the same ingredient tray as the buns (one bar, side-by-side compartments).

### Shop order (easiest → hardest)
Top Dog (free starter, EASY) → Glaze of Glory 250 shells (EASY) → Slice Slice Baby 600 shells (MEDIUM) →
Bun Intended 1000 shells (MEDIUM – burgers need bun + patty) → Taco 'Bout It 1500 shells (HARD) →
Oodles of Noodles 2200 shells (HARD – stirring) → How We Roll 3000 shells (EXPERT). Harder shops cook with shorter
burn/flip windows but sell for more. Old saves keep every shop they already own.

### Food warmer
Next to the plates is a WARMER (heat-lamp shelf, 3 spots). When the plates are full, a finished
item you tap on the grill/oven/pot goes into the warmer instead. Tap it later:
it is handed straight to a customer who wants it, or moved onto a plate (e.g. a patty onto a bun, or a
pizza that still needs toppings on Hard). In trash mode you can bin warmer items too.
Food there lasts 18 s, then goes cold. Tap REHEAT within 9 s and it is good for another 9 s, but only once;
after that it is ruined and blocks the spot until you bin it. Times are in `CONFIG.WARMER`. Two upgrades per shop help:
one makes hot food last up to 2.2× longer (3 steps), the other bins ruined food by itself.

### 10 more shops
After How We Roll: The Great Escrêpe 4000 shells, Waffley Good 5000 shells, Skewer Crew 6000 shells (EXPERT), Steam Team 7000 shells, Pho-nomenal 8500 shells, Curry Up 10000 shells, Oh My Cod 12000 shells (MASTER), Rib Ticklers 14000 shells,
Paella Fella 17000 shells, Scoop Dreams 20000 shells (LEGEND). Each has its own food, 3 Hard-mode toppings,
themed upgrades and a ★ special. They're defined in one table at the end of js/config.js.

### Realism pass (js/realism.js)
More lifelike customers (arms, eyes with irises that blink and look around, mood eyebrows, 4 hair
styles, woven straw hats), a detailed beach (sun glow, shaded clouds, island, sailboat, sun glitter,
rolling foam, sand grain and shells), glazed plates, wood-grain counters and soft warm lighting.

### How often customers order food or drinks
Set `foodShare` on a shop in `CONFIG.SHOPS` (0.8 = 80% food, 20% drinks). Without it, orders are half and half.

### Glossy cartoon art (js/sprites.js + img/)
Every food (with each topping mix), cooker, tray, customer, island and the beach is a picture in `img/`,
modelled in 3D in Blender and given a painted, dark-outlined finish. `sprites.js` places them; tap areas,
timings and rules live in the entity files and did not change. Kitchens are rounded wooden trays with slate cooker tops and black pans. Pictures load per shop, and the older drawn
shapes are used until a picture is ready. Fonts: Lilita One and Fredoka (SIL Open Font License).

### Loading screen, goal and red ! boxes
The loading screen (name, Chef Pip, a tip) shows only when the game is opened. Its bar runs at a random pace for up to
3 seconds, longer only if pictures are still coming in. Levels, map and tutorial open straight away (`App.soon`). The map has a NEXT sign with the next shop and the coins needed
(tap it to fly there), and a small red ! box marks every button where you can afford something.

### What makes Neon Bites different
- **Neon Rush:** the sun sets during each shift; for the last 30 s the beach turns neon and everything pays 50% more (`CONFIG.RUSH`).
- **Regulars:** 12 characters with their own quirks. Happy visits earn hearts at 3, 8 and 15 visits, each with a gift of coins;
  every heart also adds 1 shell to their tips and 8% to their patience. See them under MY REGULARS on the start screen.
- **The seagull** (from level 2) goes for finished food on a plate. Tap it for 5 shells, or it steals the food (`CONFIG.GULL`).

### Tutorial
Chef Pip (img/guide.webp, five poses) leads it. First a lesson where the player cooks one order step by step,
then a trial game: a 90-second shift with four customers and a 60 shell goal, where Pip points if the player is stuck.
New players are offered it; the TUTORIAL button on the start screen replays it. It never touches the real save.
Finishing it the first time gives 40 shells. Steps are in `Tutorial.script`, the trial in `Tutorial.TRIAL` (js/tutorial.js).

### Buying a restaurant
Tap any restaurant on the map (building, name or price) and its card opens: what it cooks, how hard it is, the price next to
your coins and one BUY button. Arrows step through all restaurants, cheapest first (`UI.openCard`, `buildCard`, `drawCard`).
