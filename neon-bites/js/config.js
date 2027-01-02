/* =====================================================================
   CONFIG – every tunable number, food, station, upgrade and level rule.
   Add a new station or food here first; the rest of the code reads it.
   ===================================================================== */
const CONFIG = {
  W: 960,
  H: 540, // logical landscape resolution (16:9). Everything is drawn in these units.
  CURRENCY: '¤', // money is seashells: Art.text draws a little shell wherever this sign stands (the code still calls them coins)

  // ---- level rules ----
  EARN: 0.5, // orders pay this part of their full price; the goals below were lowered by the same amount
  targetFor: lvl => 50 + (lvl - 1) * 11, // coins needed to pass
  starsAt: [1, 1.75, 2.75], // 1, 2 and 3 stars, as multiples of the target
  INTRO: 2.6, // seconds the "LEVEL n" card shows before the clock starts
  starsFor: (coins, target) => CONFIG.starsAt.filter(k => coins >= target * k).length,
  menuFor: lvl => (lvl === 1 ? ['burger', 'soda'] : lvl === 2 ? ['burger', 'fries', 'soda'] : ['burger', 'fries', 'ramen', 'soda']),
  maxItemsFor: lvl => Math.min(3, 1 + Math.floor((lvl + 1) / 2)),
  patienceFor: lvl => Math.max(16, 30 - lvl * 1.2), // seconds a customer waits
  // where customers stand (screen x), by how many can queue at once
  CUSTOMER_X: { 3: [190, 480, 770], 4: [125, 362, 598, 835], 5: [96, 288, 480, 672, 864] },

  // ---- difficulty (player picks on the title screen) ----
  // customers: how many can queue at once; toppings/flavors: how many kinds each shop uses (0 = orders don't ask for any)
  // patience/burn: multipliers on waiting & burn windows; target: multiplier on coin goal; pay: money boost on every order; time: level seconds
  DIFFICULTY: {
    easy: { label: 'EASY', patience: 1.5, burn: 1.6, target: 0.7, pay: 1, time: 150, customers: 3, toppings: 0, flavors: 0 },
    normal: { label: 'MEDIUM', patience: 1.0, burn: 1.0, target: 1.0, pay: 1.1, time: 120, customers: 4, toppings: 2, flavors: 2 },
    hard: { label: 'HARD', patience: 0.75, burn: 0.7, target: 1.3, pay: 1.25, time: 100, customers: 5, toppings: 3, flavors: 3 },
  },
  diff: () => CONFIG.DIFFICULTY[Save.data.difficulty] || CONFIG.DIFFICULTY.normal,
  SPAWN_DELAY: [1.2, 3.0], // random seconds between arrivals

  // ---- combo & heat (Rush Hour gauge) ----
  COMBO_WINDOW: 6, // serve again within this many seconds to keep the streak
  COMBO_STEP: 0.1, // +10% pay per streak step
  COMBO_MAX: 1.8,
  HEAT_PER_SERVE: 18,
  HEAT_FAST_BONUS: 12, // extra heat if served while patience > 50%
  HEAT_BURN_PENALTY: 30,
  HEAT_LEAVE_PENALTY: 15,
  FEVER_TIME: 10, // seconds of Double Tips

  // ---- foods: what customers order and what each pays ----
  FOODS: { burger: { name: 'Smash burger', value: 9 }, fries: { name: 'Loaded fries', value: 6 }, soda: { name: 'Neon soda', value: 4 } },

  // ---- stations (positions in logical pixels) ----
  // kind 'cook': slots that cook over time.  twist: 'flip' | 'shake' | 'autorefill'
  STATIONS: [
    // bottom row (y 382–536)
    {
      id: 'grill',
      kind: 'cook',
      label: 'GRILL',
      x: 10,
      y: 382,
      w: 340,
      h: 152,
      color: '#ff5a36',
      slots: [
        [70, 471],
        [180, 471],
        [290, 471],
      ],
      produces: 'patty',
      cookTime: 4.0,
      burnTime: 5.0,
      twist: 'flip',
      flipWindow: 3.0,
    },
    {
      id: 'fryer',
      kind: 'cook',
      label: 'FRYER',
      x: 358,
      y: 382,
      w: 250,
      h: 152,
      color: '#f2a900',
      slots: [
        [426, 471],
        [540, 471],
      ],
      produces: 'fries',
      cookTime: 3.5,
      burnTime: 6.0,
      twist: null,
    }, // no extra tap needed
    { id: 'buns', kind: 'source', label: 'BURGER BAR', x: 616, y: 382, w: 334, h: 152, color: '#e8822a', gives: 'bun' },
    // counter row (y 262–374): drinks machine and trash sit beside the plates
    {
      id: 'drinks',
      kind: 'cook',
      label: 'DRINKS',
      x: 458,
      y: 262,
      w: 186,
      h: 114,
      color: '#d81e1e',
      r: 26,
      slots: [
        [510, 340, 'cola'],
        [592, 340, 'cola'],
      ],
      hardSlots: [
        [492, 340, 'cola'],
        [551, 340, 'orange'],
        [610, 340, 'lemon'],
      ], // Hard: one tap per flavour
      produces: 'soda',
      cookTime: 2.2,
      burnTime: Infinity,
      twist: 'autorefill',
    },
    { id: 'trash', kind: 'trash', label: 'TRASH', x: 804, y: 262, w: 146, h: 114, color: '#3a9a4a' },
  ],

  // ---- custom orders (Normal: the first 2 toppings and flavours, Hard: all 3) ----
  TOPPINGS: ['cheese', 'lettuce', 'tomato'], // burgers must have exactly the toppings shown
  FLAVORS: {
    // drinks come in flavours
    cola: { name: 'Cola', color: '#7a2e0e', dark: '#3a1004' },
    orange: { name: 'Orange', color: '#ff9a1a', dark: '#d9620a' },
    lemon: { name: 'Lemonade', color: '#fff07a', dark: '#e8c62a' },
  },
  customOrders: () => CONFIG.diff().toppings > 0, // Normal and Hard: orders list toppings and a drink flavour
  flavorList: () => Object.keys(CONFIG.FLAVORS).slice(0, CONFIG.diff().flavors),

  // ---- assembly plates ----
  PLATE_Y: 300,
  PLATE_AREA_W: 320, // plates (burgers & ramen) use the left part of the counter…
  // …chips and drinks wait in their own racks, so they never use up a plate
  RACKS: {
    fries: { x: 324, y: 262, w: 130, h: 114, cups: 3, item: 'fries', label: 'FRIES', color: '#f2a900' },
    soda: { x: 648, y: 262, w: 152, h: 114, cups: 3, item: 'soda', label: 'DRINKS', color: '#d81e1e' },
  },
  BASE_PLATES: 2,

  // ---- between-level upgrades (costs per level) ----
  UPGRADES: {
    speed: { name: 'Turbo burners', desc: 'Everything cooks faster', costs: [80, 180, 320], mult: [1, 0.8, 0.65, 0.5] },
    plates: { name: 'Extra plate', desc: 'Assemble more at once', costs: [100, 240] },
    value: { name: 'Premium menu', desc: 'Every item sells for more', costs: [120, 260, 440] },
    refill: { name: 'Auto-refill', desc: 'Drink machine restarts itself', costs: [160] },
    patience: { name: 'Comfy benches', desc: 'Customers wait 15% longer', costs: [140, 300, 520], mult: [1, 1.15, 1.3, 1.45] },
    tips: { name: 'Tip jar', desc: 'Happy customers tip more', costs: [120, 280, 480] },
    nonstick: { name: 'Non-stick pans', desc: 'Food takes longer to burn', costs: [140, 320], mult: [1, 1.35, 1.7] },
    fever: { name: 'Party lights', desc: 'Fever (Double Tips) lasts +4s', costs: [180, 400] },
    keepwarm: { name: 'Better warmer', desc: 'Warmer food lasts longer', costs: [100, 220, 380], mult: [1, 1.4, 1.8, 2.2] },
    autobin: { name: 'Auto-bin', desc: 'Spoiled food bins itself', costs: [200] },
    server: { name: 'Auto server', desc: 'Slowly serves ready food', costs: [400, 900, 1600], every: [0, 9, 7, 5], not: 'chef' },
    chef: { name: 'Auto cook', desc: 'Slowly cooks the orders', costs: [400, 900, 1600], every: [0, 9, 7, 5], not: 'server' },
    pay: { name: 'Famous chef', desc: 'Customers pay 5% more', costs: [180, 360, 640, 1040, 1600], mult: [1, 1.05, 1.1, 1.15, 1.2, 1.25] },
  },

  // ---- food warmer (seconds): fresh → cold (tap to reheat, once) → ruined → bin it ----
  WARMER: { fresh: 18, cold: 9, reheat: 1.8, again: 9, box: 1.5 }, // box: a freezer or fridge keeps food this much longer

  COLORS: {
    pink: '#ff2e88',
    cyan: '#22e4ff',
    yellow: '#ffe14d',
    green: '#39ff88',
    red: '#ff3b3b',
    white: '#ffffff',
    ink: '#0b0418',
    steel: '#3a3355',
  },
};

/* =====================================================================
   SHOPS – the world map. Each shop sells ONE food (plus drinks).
   On Hard, that food must get the exact toppings the customer shows.
   cook: the station that makes the food. bar: the topping bar
   (the burger bar also hands out buns, so it is always there).
   ===================================================================== */
CONFIG.SHOPS = {
  beach: {
    layout: { theme: 'steel', cookLeft: true, plates: 0, drinks: 458, rack: 648, trash: 804 },
    name: 'Bun Intended',
    tagline: 'build burgers bun-by-bun by the sea',
    cost: 3200,
    difficulty: 'MEDIUM',
    color: '#ff9a1a',
    icon: 'burger',
    tint: null,
    main: 'burger',
    food: { name: 'Smash burger', value: 12 },
    toppings: ['cheese', 'lettuce', 'tomato'],
    cook: {
      id: 'grill',
      label: 'GRILL',
      color: '#ff5a36',
      produces: 'patty',
      cookTime: 4.0,
      burnTime: 5.0,
      twist: 'flip',
      flipWindow: 3.0,
    },
    bar: { label: 'BURGER BAR', color: '#e8822a', gives: 'bun' },
  },
  pizza: {
    layout: { theme: 'stone', cookLeft: false, plates: 506, drinks: 10, rack: 200, trash: 356 },
    name: 'Slice Slice Baby',
    tagline: 'wood-fired pizza on the pier',
    cost: 2200,
    difficulty: 'MEDIUM',
    color: '#e8262a',
    icon: 'pizza',
    tint: 'rgba(255,120,40,.18)',
    main: 'pizza',
    food: { name: 'Pizza', value: 11 },
    toppings: ['pepperoni', 'mushroom', 'olive'],
    cook: {
      id: 'oven',
      base: 'oven',
      label: 'PIZZA OVEN',
      color: '#c0392b',
      produces: 'pizza',
      cookTime: 4.5,
      burnTime: 5.0,
      twist: 'flip',
      flipWindow: 3.0,
      flipLabel: 'TURN!',
    },
    bar: { label: 'PIZZA TOPPINGS', color: '#c0392b' },
  },
  taco: {
    layout: { theme: 'tile', cookLeft: true, plates: 196, drinks: 10, rack: 650, trash: 806 },
    name: "Taco 'Bout It",
    tagline: 'spicy tacos on the cliffs',
    cost: 4500,
    difficulty: 'HARD',
    color: '#2fbf6a',
    icon: 'taco',
    tint: 'rgba(255,60,140,.14)',
    foodShare: 0.8, // 8 in 10 things ordered are tacos, the rest drinks (shops without this: half and half)
    main: 'taco',
    food: { name: 'Street taco', value: 13 },
    toppings: ['salsa', 'guac', 'sourcream'],
    cook: {
      id: 'plancha',
      base: 'grill',
      label: 'TACO GRILL',
      color: '#ff5a36',
      produces: 'taco',
      cookTime: 3.8,
      burnTime: 4.5,
      twist: 'flip',
      flipWindow: 2.6,
    },
    bar: { label: 'TACO TOPPINGS', color: '#2fbf6a' },
  },
  ramen: {
    layout: { theme: 'wood', cookLeft: false, plates: 316, drinks: 764, rack: 10, trash: 166 },
    name: 'Oodles of Noodles',
    tagline: 'midnight noodles in the harbour',
    cost: 6000,
    difficulty: 'HARD',
    color: '#ff2e88',
    icon: 'ramen',
    tint: 'rgba(80,40,160,.22)',
    main: 'ramen',
    food: { name: 'Midnight ramen', value: 14 },
    toppings: ['egg', 'nori', 'pork'],
    cook: {
      id: 'ramen',
      base: 'pot',
      label: 'RAMEN POT',
      color: '#ff2e88',
      r: 42,
      produces: 'ramen',
      cookTime: 5.0,
      burnTime: 8.0,
      twist: 'stir',
      stirAt: 0.4,
      stirWindow: 2.5,
      burntLabel: 'SOGGY',
      startLabel: 'BOIL',
      wet: true,
    },
    bar: { label: 'RAMEN TOPPINGS', color: '#ff2e88' },
  },
  hotdog: {
    layout: { theme: 'steel', cookLeft: true, plates: 506, drinks: 10, rack: 200, trash: 356 },
    name: 'Top Dog',
    tagline: 'snappy dogs by the boats',
    cost: 0,
    difficulty: 'EASY',
    color: '#e8402a',
    icon: 'hotdog',
    tint: 'rgba(255,200,60,.14)',
    main: 'hotdog',
    food: { name: 'Hot dog', value: 9 },
    toppings: ['ketchup', 'mustard', 'onion'],
    cook: {
      id: 'roller',
      base: 'grill',
      label: 'HOT DOG GRILL',
      color: '#e8402a',
      produces: 'hotdog',
      cookTime: 3.0,
      burnTime: 6.5,
      twist: 'flip',
      flipWindow: 3.8,
      flipLabel: 'ROLL!',
    },
    bar: { label: 'SAUCE BAR', color: '#e8a01a' },
  },
  donut: {
    layout: { theme: 'tile', cookLeft: false, plates: 0, drinks: 458, rack: 648, trash: 804 },
    name: 'Glaze of Glory',
    tagline: 'glazed rings on the boardwalk',
    cost: 1200,
    difficulty: 'EASY',
    color: '#ff7ac0',
    icon: 'donut',
    tint: 'rgba(255,120,200,.16)',
    main: 'donut',
    food: { name: 'Donut', value: 10 },
    toppings: ['chocolate', 'pinkglaze', 'sprinkles'],
    cook: {
      id: 'donutfryer',
      base: 'fryer',
      label: 'DONUT FRYER',
      color: '#ff7ac0',
      produces: 'donut',
      cookTime: 3.2,
      burnTime: 5.8,
      twist: 'flip',
      flipWindow: 3.4,
    },
    bar: { label: 'GLAZE BAR', color: '#ff7ac0' },
  },
  sushi: {
    layout: { theme: 'wood', cookLeft: true, plates: 196, drinks: 10, rack: 650, trash: 806 },
    name: 'How We Roll',
    tagline: 'fresh rolls on the water',
    cost: 7500,
    difficulty: 'EXPERT',
    color: '#2fb8c8',
    icon: 'sushi',
    tint: 'rgba(40,120,200,.18)',
    main: 'sushi',
    food: { name: 'Sushi roll', value: 16 },
    toppings: ['salmon', 'avocado', 'roe'],
    cook: {
      id: 'ricepot',
      base: 'pot',
      r: 42,
      label: 'SUSHI RICE',
      color: '#2fb8c8',
      produces: 'sushi',
      cookTime: 4.6,
      burnTime: 7.0,
      twist: 'stir',
      stirAt: 0.45,
      stirWindow: 2.2,
      burntLabel: 'MUSHY',
      startLabel: 'COOK',
      wet: true,
    },
    bar: { label: 'FISH BAR', color: '#2fb8c8' },
  },
};
/* Filling the whole screen: the layout is always W x H, and VIEW says how much extra room there is on
   each side (x) and above/below (y) on longer or squarer screens. Backgrounds paint into that room. */
CONFIG.VIEW = { x: 0, y: 0, MAX_X: 200, MAX_Y: 100 };
CONFIG.edgeX = () => Math.max(0, CONFIG.VIEW.x - 50); // how far buttons may move out: stays clear of the camera and round corners
CONFIG.fill = ctx => {
  const { x, y } = CONFIG.VIEW;
  ctx.fillRect(-x, -y, CONFIG.W + 2 * x, CONFIG.H + 2 * y);
};
/* Squarer screens (tablets, iPads) have room above and below. During a shift it is used up: the bar sits at the very top,
   the customers and the kitchen get bigger. The game itself keeps counting in the 16:9 layout; these turn its places into
   places on the screen and back. On phones and 16:9 screens VIEW.y is 0 and nothing changes. */
CONFIG.BAR = 49; // the bar at the top ends here
CONFIG.DESK = 258; // the counter starts here
CONFIG.barZoom = () => 1 + CONFIG.VIEW.y * 0.0024;
CONFIG.folkZoom = () => 1 + CONFIG.VIEW.y * 0.0039;
CONFIG.deskZoom = () => 1 + CONFIG.VIEW.y * 0.0026;
CONFIG.deskY = () => CONFIG.H + CONFIG.VIEW.y - (CONFIG.H - CONFIG.DESK) * CONFIG.deskZoom();
CONFIG.barEnd = () => CONFIG.BAR * CONFIG.barZoom() - CONFIG.VIEW.y;
/* game height -> height on the screen */
CONFIG.lift = y => {
  const top = CONFIG.BAR + 9;
  if (y >= CONFIG.DESK) return CONFIG.deskY() + (y - CONFIG.DESK) * CONFIG.deskZoom();
  if (y >= top) return CONFIG.deskY() - (CONFIG.DESK - y) * CONFIG.folkZoom();
  if (y <= CONFIG.BAR) return y * CONFIG.barZoom() - CONFIG.VIEW.y;
  const a = CONFIG.barEnd(),
    b = CONFIG.deskY() - (CONFIG.DESK - top) * CONFIG.folkZoom();
  return a + ((b - a) * (y - CONFIG.BAR)) / 9;
};
/* height on the screen -> game height */
CONFIG.unlift = y => {
  const top = CONFIG.BAR + 9,
    a = CONFIG.barEnd(),
    b = CONFIG.deskY() - (CONFIG.DESK - top) * CONFIG.folkZoom();
  if (y >= CONFIG.deskY()) return CONFIG.DESK + (y - CONFIG.deskY()) / CONFIG.deskZoom();
  if (y >= b) return CONFIG.DESK - (CONFIG.deskY() - y) / CONFIG.folkZoom();
  if (y <= a) return (y + CONFIG.VIEW.y) / CONFIG.barZoom();
  return CONFIG.BAR + (9 * (y - a)) / Math.max(0.001, b - a);
};
CONFIG.liftRect = r => [r[0], CONFIG.lift(r[1]), r[2], CONFIG.lift(r[1] + r[3]) - CONFIG.lift(r[1])];
/* Draws f, which belongs at (x, y) in the game, at its place on the screen and as much bigger as the people are. */
CONFIG.at = (ctx, x, y, f) => {
  if (CONFIG.VIEW.y <= 0) {
    f();
    return;
  }
  const k = CONFIG.folkZoom();
  ctx.save();
  ctx.translate(x, CONFIG.lift(y));
  ctx.scale(k, k);
  ctx.translate(-x, -y);
  f();
  ctx.restore();
};
/* Draws the kitchen (f) in its place. Its boxes get a little taller; food and words keep their shape and grow (see CONFIG.keep). */
CONFIG.tall = 1;
CONFIG.desk = (ctx, f) => {
  if (CONFIG.VIEW.y <= 0) {
    f();
    return;
  }
  ctx.save();
  ctx.translate(0, CONFIG.deskY());
  ctx.scale(1, CONFIG.deskZoom());
  ctx.translate(0, -CONFIG.DESK);
  CONFIG.tall = CONFIG.deskZoom();
  f();
  CONFIG.tall = 1;
  ctx.restore();
};
/* Inside the taller kitchen: draws f around (x, y) in its own shape, a bit bigger. */
CONFIG.keep = (ctx, x, y, f) => {
  const t = CONFIG.tall,
    k = 1 + (t - 1) * 0.6;
  CONFIG.tall = 1;
  ctx.save();
  ctx.translate(x, y);
  ctx.scale(k, k / t);
  ctx.translate(-x, -y);
  f();
  ctx.restore();
  CONFIG.tall = t;
};
/* Draws a W-wide picture (f) enlarged just enough to cover the extra room, zooming around height cy. */
CONFIG.cover = (ctx, cy, f) => {
  const { x, y } = CONFIG.VIEW;
  if (y > 0 && cy === 150) {
    // the beach behind the customers: down to the counter, which sits lower or higher here
    const q = (CONFIG.deskY() + y) / CONFIG.DESK;
    ctx.save();
    ctx.translate(CONFIG.W / 2, CONFIG.deskY());
    ctx.scale(q, q);
    ctx.translate(-CONFIG.W / 2, -CONFIG.DESK);
    f();
    ctx.restore();
    return;
  }
  const k = Math.max(1 + (2 * x) / CONFIG.W, (cy + y) / cy);
  ctx.save();
  if (k > 1) {
    ctx.translate(CONFIG.W / 2, cy);
    ctx.scale(k, k);
    ctx.translate(-CONFIG.W / 2, -cy);
  }
  f();
  ctx.restore();
};
CONFIG.shop = () => CONFIG.SHOPS[Save.data.shop] || CONFIG.SHOPS.beach;

/* Build the kitchen for a shop. The topping bar only appears when it is needed. */
CONFIG.buildStations = (s, custom) => {
  const L = s.layout,
    withBar = !!s.bar.gives || custom;
  const cw = withBar ? 470 : 940,
    n = withBar ? 4 : 6,
    cx = withBar && !L.cookLeft ? 480 : 10;
  const cook = {
    kind: 'cook',
    ...s.cook,
    x: cx,
    y: 382,
    w: cw,
    h: 152,
    slots: Array.from({ length: n }, (_, i) => [Math.round(cx + ((i + 0.5) * cw) / n), 471]),
  };
  // the drinks machine moves with the layout: shift its taps by the same amount
  const D = CONFIG.DRINKS_STATION,
    dx = L.drinks - D.x,
    shift = a => a.map(([x, y, f]) => [x + dx, y, f]);
  const fl = CONFIG.flavorList(),
    taps = fl.length === 3 ? D.hardSlots : D.slots.map(([x, y, f], i) => [x, y, fl[i] || f]);
  const drinks = { ...D, x: L.drinks, slots: shift(taps) };
  const list = [cook, drinks, { ...CONFIG.TRASH_STATION, x: L.trash }];
  if (withBar) list.splice(1, 0, { id: 'bar', kind: 'source', ...s.bar, x: L.cookLeft ? 488 : 10, y: 382, w: 462, h: 152 });
  return list;
};
CONFIG.DRINKS_STATION = CONFIG.STATIONS.find(s => s.id === 'drinks');
CONFIG.TRASH_STATION = CONFIG.STATIONS.find(s => s.id === 'trash');
CONFIG.PLATE_AREA_W = 302; // plates; the food warmer takes the rest of the plate counter
CONFIG.SODA_RACK = CONFIG.RACKS.soda;
CONFIG.RACKS = { soda: CONFIG.SODA_RACK };
CONFIG.PLATE_X = 0;

/* Point the game at a shop: swaps the foods, stations, toppings and menu. */
CONFIG.useShop = id => {
  const s = CONFIG.SHOPS[id] || CONFIG.SHOPS.beach;
  CONFIG.FOODS = { [s.main]: s.food, soda: { name: 'Neon soda', value: 4 } };
  CONFIG.TOPPINGS = CONFIG.customOrders() ? s.toppings.slice(0, CONFIG.diff().toppings) : s.toppings;
  CONFIG.STATIONS = CONFIG.buildStations(s, CONFIG.customOrders());
  CONFIG.RACKS = { soda: { ...CONFIG.SODA_RACK, x: s.layout.rack } };
  CONFIG.PLATE_X = s.layout.plates;
  CONFIG.THEME = s.layout.theme;
  CONFIG.menuFor = () => [s.main, 'soda'];
};

/* Each shop has its OWN upgrades (bought separately, themed to its food).
   Effects are shared by key; names, descriptions and prices differ per shop. */
CONFIG.SHOP_UPGRADES = {
  beach: {
    special: { key: 'autoflip', name: '★ Robo spatula', desc: 'Burgers flip themselves', costs: [1300] },
    costMult: 1.8,
    names: {
      speed: ['Turbo grill', 'Patties cook faster'],
      plates: ['Extra burger tray', 'Build more burgers at once'],
      value: ['Angus beef', 'Every item sells for more'],
      refill: ['Soda fountain', 'Drink machine restarts itself'],
      patience: ['Beach umbrellas', 'Customers wait 15% longer'],
      tips: ['Surf-shack tip jar', 'Happy customers tip more'],
      nonstick: ['Cast-iron griddle', 'Patties take longer to burn'],
      fever: ['Beach party speakers', 'Fever lasts +4s'],
    },
  },
  pizza: {
    special: { key: 'autopeel', name: '★ Pizza peel', desc: 'Pizzas hop onto the plates', costs: [1200] },
    costMult: 1.5,
    names: {
      speed: ['Hotter wood fire', 'Pizzas bake faster'],
      plates: ['Extra pizza board', 'Hold more pizzas at once'],
      value: ['Buffalo mozzarella', 'Every item sells for more'],
      refill: ['Italian soda tap', 'Drink machine restarts itself'],
      patience: ['Pier deck chairs', 'Customers wait 15% longer'],
      tips: ['Accordion player', 'Happy customers tip more'],
      nonstick: ['Stone baking floor', 'Pizzas take longer to burn'],
      fever: ['Pier fairy lights', 'Fever lasts +4s'],
    },
  },
  taco: {
    special: { key: 'combo', name: '★ Fiesta combo', desc: 'Combos grow 50% faster', costs: [900, 1400] },
    costMult: 2.1,
    names: {
      speed: ['Comal upgrade', 'Tacos cook faster'],
      plates: ['Extra taco rack', 'Hold more tacos at once'],
      value: ['Fresh corn tortillas', 'Every item sells for more'],
      refill: ['Agua fresca jug', 'Drink machine restarts itself'],
      patience: ['Shady cliff tables', 'Customers wait 15% longer'],
      tips: ['Mariachi band', 'Happy customers tip more'],
      nonstick: ['Seasoned plancha', 'Tacos take longer to burn'],
      fever: ['Fiesta piñatas', 'Fever lasts +4s'],
    },
  },
  ramen: {
    special: { key: 'autostir', name: '★ Noodle robot', desc: 'Pots stir themselves', costs: [1500] },
    costMult: 2.4,
    names: {
      speed: ['Pressure pot', 'Ramen boils faster'],
      plates: ['Extra bowl stand', 'Hold more bowls at once'],
      value: ['Rich tonkotsu broth', 'Every item sells for more'],
      refill: ['Ramune cooler', 'Drink machine restarts itself'],
      patience: ['Warm noren curtains', 'Customers wait 15% longer'],
      tips: ['Lucky cat', 'Happy customers tip more'],
      nonstick: ['Slow simmer burner', 'Noodles go soggy slower'],
      fever: ['Paper lanterns', 'Fever lasts +4s'],
    },
  },
};
Object.assign(CONFIG.SHOP_UPGRADES, {
  hotdog: {
    special: { key: 'autoflip', name: '★ Roller grill', desc: 'Hot dogs turn themselves', costs: [800] },
    costMult: 1,
    names: {
      speed: ['Hotter rollers', 'Hot dogs cook faster'],
      plates: ['Extra bun tray', 'Hold more hot dogs at once'],
      value: ['Gourmet franks', 'Every item sells for more'],
      refill: ['Lemonade barrel', 'Drink machine restarts itself'],
      patience: ['Dockside benches', 'Customers wait 15% longer'],
      tips: ['Sea shanty singer', 'Happy customers tip more'],
      nonstick: ['Steel rollers', 'Hot dogs take longer to burn'],
      fever: ['Ship horns', 'Fever lasts +4s'],
    },
  },
  donut: {
    special: { key: 'autopeel', name: '★ Donut conveyor', desc: 'Donuts hop onto the plates', costs: [1000] },
    costMult: 1.2,
    names: {
      speed: ['Bigger fryer', 'Donuts fry faster'],
      plates: ['Extra display tray', 'Hold more donuts at once'],
      value: ['Fancy flour', 'Every item sells for more'],
      refill: ['Milkshake machine', 'Drink machine restarts itself'],
      patience: ['Cosy booths', 'Customers wait 15% longer'],
      tips: ['Free coffee refills', 'Happy customers tip more'],
      nonstick: ['Thermo fryer', 'Donuts take longer to burn'],
      fever: ['Disco ball', 'Fever lasts +4s'],
    },
  },
  sushi: {
    special: { key: 'autostir', name: '★ Rice robot', desc: 'Rice stirs itself', costs: [1600] },
    costMult: 2.8,
    names: {
      speed: ['Fast rice cooker', 'Rice cooks faster'],
      plates: ['Extra sushi boat', 'Hold more rolls at once'],
      value: ['Premium fish', 'Every item sells for more'],
      refill: ['Green tea urn', 'Drink machine restarts itself'],
      patience: ['Tatami mats', 'Customers wait 15% longer'],
      tips: ['Zen garden', 'Happy customers tip more'],
      nonstick: ['Wooden hangiri', 'Rice goes mushy slower'],
      fever: ['Taiko drums', 'Fever lasts +4s'],
    },
  },
});
/* [longer-lasting warmer, auto-bin] names per shop */
CONFIG.WARMER_UPGRADES = {
  hotdog: ['Steamy bun box', 'Hungry seagull'],
  donut: ['Glass donut dome', 'Crumb sweeper'],
  pizza: ['Insulated pizza box', 'Leftovers chute'],
  beach: ['Foil burger wraps', 'Beach clean-up bot'],
  taco: ['Tortilla blanket', 'Cactus compactor'],
  ramen: ['Lidded bowls', 'Alley cat'],
  sushi: ['Fresh wasabi leaves', 'Pelican pal'],
  crepe: ['Warm crêpe cloche', 'Tidy pigeon'],
  waffle: ['Waffle cosy', 'Wagon waste chute'],
  kebab: ['Thick foil wraps', 'Pop-up bin'],
  dumpling: ['Double bamboo lids', 'Harbour otter'],
  pho: ['Clay bowl covers', 'Compost robot'],
  curry: ['Copper tiffin tins', 'Clever crow'],
  fishchips: ['Newspaper wraps', 'Greedy gull'],
  bbq: ['Butcher paper wrap', 'Bin raccoon'],
  paella: ['Heavy pan lids', 'Plaza sweeper'],
  icecream: ['Frosty dome', 'Melt drain'],
};
/* the upgrade that makes customers pay more, per shop */
CONFIG.PAY_UPGRADES = {
  hotdog: 'Secret mustard',
  donut: 'Golden sprinkles',
  pizza: "Nonna's recipe",
  beach: 'Famous burger sauce',
  taco: "Abuela's salsa",
  ramen: 'Master broth',
  sushi: 'Sushi master',
  crepe: 'French flair',
  waffle: 'Royal waffles',
  kebab: 'Secret spice mix',
  dumpling: "Grandma's folds",
  pho: 'Family recipe',
  curry: 'Rare saffron',
  fishchips: 'Catch of the day',
  bbq: 'Prize-winning rub',
  paella: 'Seafood deluxe',
  icecream: 'Gelato award',
};
/* the slow helper that carries finished food to the customers, per shop */
CONFIG.SERVER_UPGRADES = {
  hotdog: 'Trained sea lion',
  donut: 'Roller-skate waiter',
  pizza: 'Cousin Luigi',
  beach: 'Surfing waiter',
  taco: 'Helpful burro',
  ramen: 'Noodle ninja',
  sushi: 'Sushi belt',
  crepe: 'Polite garçon',
  waffle: 'Puppy on wheels',
  kebab: 'Serving drone',
  dumpling: 'Panda porter',
  pho: 'Bicycle waiter',
  curry: 'Tiffin runner',
  fishchips: 'Old sea captain',
  bbq: 'Rodeo waiter',
  paella: 'Dancing waiter',
  icecream: 'Penguin waiter',
};
/* Who cooks for you once the auto cook is bought. */
CONFIG.CHEF_UPGRADES = {
  hotdog: 'Parrot cook',
  donut: 'Night baker',
  pizza: 'Nonna Rosa',
  beach: 'Crab with a spatula',
  taco: 'Cactus cook',
  ramen: 'Broth robot',
  sushi: 'Octopus chef',
  crepe: 'Crêpe machine',
  waffle: 'Waffle robot',
  kebab: 'Grill robot',
  dumpling: 'Panda cook',
  pho: 'Heron cook',
  curry: 'Elephant cook',
  fishchips: 'Otter at the fryer',
  bbq: 'Bear pitmaster',
  paella: 'Paella robot',
  icecream: 'Polar bear',
};
/* What putting life back into food is called; ice cream and sushi don't get "reheated". */
CONFIG.reheatWord = () => ({ icecream: 'CHILL', sushi: 'FRESHEN' })[Save.data.shop] || 'REHEAT';
/* Cold food is kept in a freezer or a fridge instead of a warmer, and lasts longer there. '' = this shop has a warmer. */
CONFIG.coldBox = () => ({ icecream: 'FREEZER', sushi: 'FRIDGE' })[Save.data.shop] || '';
CONFIG.keeper = () => CONFIG.coldBox() || 'WARMER';
/* How food goes wrong when it stays on too long: it burns, but ice cream melts and noodles, rice and dumplings go soggy. */
CONFIG.RUIN = {
  burn: {
    verb: 'burns',
    task: 'Burn nothing at all',
    turbo: 'Everything cooks much faster. And burns faster!',
    name: 'It smells burnt',
    count: 'smelled something burnt',
    short: "Don't let it burn",
    how: 'Take food off in time, and tap burnt food to clear it away.',
    combo: 'Burning food breaks your combo, so keep an eye on what is cooking.',
    clear: 'Customers can smell burnt food. Tap it to clear it away before you serve!',
  },
  melt: {
    verb: 'melts',
    task: 'Let nothing melt',
    turbo: 'Ice cream is ready much faster. And melts faster!',
    name: 'They see melted ice cream',
    count: 'saw melted ice cream',
    short: "Don't let it melt",
    how: 'Take ice cream out in time, and tap melted ice cream to clear it away.',
    combo: 'Melted ice cream breaks your combo, so keep an eye on the machine.',
    clear: 'Customers do not like a sticky mess. Tap melted ice cream to clear it away before you serve!',
  },
  soggy: {
    verb: 'goes soggy',
    task: 'Let nothing go soggy',
    turbo: 'Everything cooks much faster. And goes soggy faster!',
    name: 'They see overcooked food',
    count: 'saw overcooked food',
    short: "Don't overcook it",
    how: 'Take food out in time, and tap soggy food to clear it away.',
    combo: 'Overcooked food breaks your combo, so keep an eye on the pots.',
    clear: 'Customers notice overcooked food. Tap it to clear it away before you serve!',
  },
};
CONFIG.ruinKind = () =>
  Save.data.shop === 'icecream' ? 'melt' : ['ramen', 'sushi', 'pho', 'dumpling'].includes(Save.data.shop) ? 'soggy' : 'burn';
CONFIG.ruin = () => CONFIG.RUIN[CONFIG.ruinKind()];
CONFIG.shopOrder = id => Object.keys(CONFIG.SHOPS).indexOf(id);
CONFIG.servedCold = () => ['icecream', 'sushi'].includes(Save.data.shop); // food that should be fresh, not hot
/* Upgrade list for the current shop: [key, {name, desc, costs, mult}] */
CONFIG.shopUpgrades = () => {
  const su = CONFIG.SHOP_UPGRADES[Save.data.shop] || CONFIG.SHOP_UPGRADES.beach;
  const [keep, bin] = CONFIG.WARMER_UPGRADES[Save.data.shop] || CONFIG.WARMER_UPGRADES.beach,
    names = {
      ...su.names,
      keepwarm: [
        keep,
        CONFIG.coldBox()
          ? `${CONFIG.coldBox() === 'FREEZER' ? 'Freezer' : 'Fridge'} food stays fresh longer`
          : CONFIG.UPGRADES.keepwarm.desc,
      ],
      autobin: [bin, CONFIG.UPGRADES.autobin.desc],
      server: [CONFIG.SERVER_UPGRADES[Save.data.shop] || CONFIG.UPGRADES.server.name, CONFIG.UPGRADES.server.desc],
      chef: [CONFIG.CHEF_UPGRADES[Save.data.shop] || CONFIG.UPGRADES.chef.name, CONFIG.UPGRADES.chef.desc],
      pay: [CONFIG.PAY_UPGRADES[Save.data.shop] || CONFIG.UPGRADES.pay.name, CONFIG.UPGRADES.pay.desc],
    };
  const all = Object.entries(CONFIG.UPGRADES).map(([k, u]) => [
    k,
    { ...u, name: names[k][0], desc: names[k][1], costs: u.costs.map(c => Math.round((c * su.costMult) / 5) * 5) },
  ]);
  // then this shop's unique upgrade, and at the very end the two of which you can only have one
  return all
    .filter(([, u]) => !u.not)
    .concat([[su.special.key, su.special]])
    .concat(all.filter(([, u]) => u.not));
};
/* auto server or auto cook: whoever buys one can not buy the other in that restaurant */
CONFIG.barred = key => !!(CONFIG.UPGRADES[key] && CONFIG.UPGRADES[key].not && Save.upg(CONFIG.UPGRADES[key].not) > 0);

/* =====================================================================
   10 MORE SHOPS – built from one compact table so they're easy to tweak.
   [id, name, tagline, cost, difficulty, food, value, cook base, twist,
    station label, toppings, cookTime, burnTime, window, colour, theme,
    special upgrade name, 8 themed upgrade names]
   ===================================================================== */
(() => {
  const T = [
    [
      'crepe',
      'The Great Escrêpe',
      'paper-thin crêpes on the promenade',
      9000,
      'EXPERT',
      'Crêpe',
      18,
      'grill',
      'flip',
      'CRÊPE PAN',
      ['strawberry', 'banana', 'chocsauce'],
      3.4,
      4.2,
      2.4,
      '#ff8a5a',
      'stone',
      'Crêpe robot',
      [
        'Wider crêpe pan',
        'Extra crêpe plate',
        'French butter',
        'Citron pressé tap',
        'Café chairs',
        'Street accordion',
        'Seasoned pan',
        'Fairy-light awning',
      ],
    ],
    [
      'waffle',
      'Waffley Good',
      'golden waffles by the lighthouse',
      10500,
      'EXPERT',
      'Waffle',
      19,
      'oven',
      'flip',
      'WAFFLE IRON',
      ['berries', 'cream', 'syrup'],
      3.8,
      4.0,
      2.3,
      '#e8a01a',
      'tile',
      'Auto-flip iron',
      [
        'Double waffle iron',
        'Extra waffle tray',
        'Belgian batter',
        'Hot cocoa tap',
        'Wagon parasols',
        'Lighthouse view',
        'Non-stick iron',
        'Waffle party horns',
      ],
    ],
    [
      'kebab',
      'Skewer Crew',
      'sizzling skewers on the seafront',
      12000,
      'EXPERT',
      'Kebab wrap',
      20,
      'grill',
      'flip',
      'KEBAB GRILL',
      ['onion', 'tomato', 'chilli'],
      3.6,
      3.8,
      2.2,
      '#c8402a',
      'steel',
      'Rotisserie spit',
      [
        'Charcoal booster',
        'Extra wrap board',
        'Marinated lamb',
        'Ayran fridge',
        'Seafront stools',
        'Saz player',
        'Steel skewers',
        'Neon kebab sign',
      ],
    ],
    [
      'dumpling',
      'Steam Team',
      'steamed dumplings in the old harbour',
      14000,
      'MASTER',
      'Dumplings',
      21,
      'pot',
      'stir',
      'STEAMER',
      ['soy', 'chillioil', 'scallion'],
      4.6,
      6.0,
      2.0,
      '#d84a3a',
      'wood',
      'Steam timer',
      [
        'Bamboo steamer stack',
        'Extra steamer basket',
        'Hand-pleated wrappers',
        'Jasmine tea urn',
        'Round tables',
        'Lucky red envelopes',
        'Gentle steam',
        'Dragon dance',
      ],
    ],
    [
      'pho',
      'Pho-nomenal',
      'fragrant noodle soup at sunset',
      16000,
      'MASTER',
      'Pho',
      22,
      'pot',
      'stir',
      'PHO POT',
      ['basil', 'lime', 'beef'],
      5.0,
      6.0,
      1.9,
      '#3aa84a',
      'wood',
      'Broth robot',
      [
        'Big stock pot',
        'Extra bowl rack',
        '12-hour broth',
        'Iced coffee tap',
        'Plastic stools',
        'Street musician',
        'Low simmer',
        'Lantern string',
      ],
    ],
    [
      'curry',
      'Curry Up',
      'spicy curries on the boardwalk',
      18500,
      'MASTER',
      'Curry',
      24,
      'pot',
      'stir',
      'CURRY POT',
      ['naan', 'coriander', 'yogurt'],
      5.2,
      5.6,
      1.8,
      '#e8a01a',
      'tile',
      'Masala mixer',
      [
        'Tandoor heat',
        'Extra thali tray',
        'Fresh spice blend',
        'Mango lassi tap',
        'Shady canopy',
        'Sitar player',
        'Heavy-base pot',
        'Festival lights',
      ],
    ],
    [
      'fishchips',
      'Oh My Cod',
      'proper fish & chips on the pier',
      21000,
      'MASTER',
      'Fish & chips',
      25,
      'fryer',
      'flip',
      'FISH FRYER',
      ['lemon', 'peas', 'tartar'],
      4.0,
      3.6,
      1.9,
      '#2a7ac8',
      'steel',
      'Batter bot',
      [
        'Bigger fryer',
        'Extra paper wraps',
        'Line-caught cod',
        'Ginger beer tap',
        'Pier windbreaks',
        'Brass band',
        'Clean oil',
        'Seagull show',
      ],
    ],
    [
      'bbq',
      'Rib Ticklers',
      'slow-smoked ribs on the dunes',
      24000,
      'LEGEND',
      'BBQ ribs',
      27,
      'oven',
      'flip',
      'SMOKER',
      ['bbqsauce', 'coleslaw', 'pickle'],
      4.6,
      3.4,
      1.8,
      '#8a3a1a',
      'wood',
      'Pit master',
      [
        'Hotter smoker',
        'Extra butcher board',
        'Hickory wood',
        'Sweet tea barrel',
        'Picnic benches',
        'Banjo player',
        'Low & slow',
        'Bonfire night',
      ],
    ],
    [
      'paella',
      'Paella Fella',
      'giant paella pans in the square',
      27000,
      'LEGEND',
      'Paella',
      29,
      'pot',
      'stir',
      'PAELLA PAN',
      ['shrimp', 'mussel', 'lemon'],
      5.4,
      5.0,
      1.7,
      '#ffb000',
      'stone',
      'Saffron stirrer',
      [
        'Giant paella pan',
        'Extra serving dish',
        'Saffron rice',
        'Sangria-free punch',
        'Plaza umbrellas',
        'Flamenco guitar',
        'Thick-base pan',
        'Fiesta fireworks',
      ],
    ],
    [
      'icecream',
      'Scoop Dreams',
      'the finest scoops in the world',
      30000,
      'LEGEND',
      'Sundae',
      32,
      'fryer',
      'flip',
      'SOFT-SERVE',
      ['cherry', 'chocsauce', 'sprinkles'],
      3.0,
      2.8,
      1.6,
      '#4ad0ff',
      'tile',
      'Swirl machine',
      [
        'Faster churner',
        'Extra cone holder',
        'Real vanilla',
        'Float fountain',
        'Palm-shade seats',
        'Ice cream jingle',
        'Colder swirl machine',
        'Island carnival',
      ],
    ],
  ];
  const layouts = [
    { theme: 'steel', cookLeft: true, plates: 0, drinks: 458, rack: 648, trash: 804 },
    { theme: 'steel', cookLeft: false, plates: 506, drinks: 10, rack: 200, trash: 356 },
    { theme: 'steel', cookLeft: true, plates: 196, drinks: 10, rack: 650, trash: 806 },
    { theme: 'steel', cookLeft: false, plates: 316, drinks: 764, rack: 10, trash: 166 },
  ];
  const DESC = {
    plates: 'Hold more food at once',
    value: 'Every item sells for more',
    refill: 'Drink machine restarts itself',
    patience: 'Customers wait 15% longer',
    tips: 'Happy customers tip more',
    fever: 'Fever lasts +4s',
  };
  const KEYS = ['speed', 'plates', 'value', 'refill', 'patience', 'tips', 'nonstick', 'fever'];
  const OWN = {
    // [turbo, takes longer to go wrong, the special upgrade], in words that fit the food
    crepe: ['Crêpes cook faster', 'Crêpes take longer to burn', 'Crêpes flip themselves'],
    waffle: ['Waffles bake faster', 'Waffles take longer to burn', 'Waffles flip themselves'],
    kebab: ['Kebabs grill faster', 'Kebabs take longer to burn', 'Kebabs turn themselves'],
    dumpling: ['Dumplings steam faster', 'Dumplings go soggy slower', 'Steamers shake themselves'],
    pho: ['Pho boils faster', 'Noodles go soggy slower', 'Pots stir themselves'],
    curry: ['Curry cooks faster', 'Curry takes longer to burn', 'Pots stir themselves'],
    fishchips: ['Fish fries faster', 'Fish takes longer to burn', 'Fish flips itself'],
    bbq: ['Ribs smoke faster', 'Ribs take longer to burn', 'Ribs baste themselves'],
    paella: ['Paella cooks faster', 'Paella takes longer to burn', 'Pans stir themselves'],
    icecream: ['Makes ice cream faster', 'Ice cream melts slower', 'Ice cream swirls itself'],
  };
  const POTS = {
    // what the buttons on the pots say: to start, to keep it moving, when that worked, when it came too late, and when it is ruined
    dumpling: { startLabel: 'STEAM', stirLabel: 'SHAKE!', stirred: 'SHAKEN!', overLabel: 'STUCK!', burntLabel: 'SOGGY' },
    pho: { startLabel: 'BOIL', burntLabel: 'SOGGY', wet: true },
    curry: { startLabel: 'COOK', burntLabel: 'BURNT' },
    paella: { startLabel: 'COOK', overLabel: 'STUCK!', burntLabel: 'BURNT' },
  };
  T.forEach(
    (
      [id, name, tagline, cost, difficulty, food, value, base, twist, label, toppings, cookTime, burnTime, win, color, theme, special, ups],
      i,
    ) => {
      const flipLabel = { kebab: 'TURN!', waffle: 'FLIP!', bbq: 'BASTE!', icecream: 'SWIRL!', fishchips: 'FLIP!', crepe: 'FLIP!' }[id];
      CONFIG.SHOPS[id] = {
        layout: { ...layouts[i % 4], theme },
        name,
        tagline,
        cost,
        difficulty,
        color,
        icon: id,
        tint: null,
        main: id,
        food: { name: food, value },
        toppings,
        cook: {
          id: id + 'cook',
          base,
          label,
          color,
          produces: id,
          cookTime,
          burnTime,
          twist,
          ...(twist === 'flip' ? { flipWindow: win, flipLabel } : { r: 42, stirAt: 0.4, stirWindow: win, ...POTS[id] }),
          ...(id === 'icecream' ? { burntLabel: 'MELTED' } : id === 'bbq' ? { smoke: true, startLabel: 'SMOKE' } : {}),
        }, // smoke: cooks under a closed lid
        bar: { label: 'TOPPINGS', color },
      };
      CONFIG.SHOP_UPGRADES[id] = {
        special:
          twist === 'flip'
            ? { key: 'autoflip', name: '★ ' + special, desc: OWN[id][2], costs: [Math.round(cost / 6 / 10) * 10] }
            : { key: 'autostir', name: '★ ' + special, desc: OWN[id][2], costs: [Math.round(cost / 6 / 10) * 10] },
        costMult: 3 + (i + 1) * 0.3,
        names: Object.fromEntries(KEYS.map((k, j) => [k, [ups[j], k === 'speed' ? OWN[id][0] : k === 'nonstick' ? OWN[id][1] : DESC[k]]])),
      };
    },
  );
})();

/* The town map (img/town_*.webp, made by art3d/town.py). Plots sit on a diagonal street grid;
   each shop's [column, row] must match SHOPS in town.py, which paints the plot and its shadow. */
CONFIG.MAP = {
  ZOOM: 0.8,
  W: 2200,
  H: 1520,
  TW: 550,
  TH: 350, // H reaches past the last shops, so the down arrow never covers them
  plots: {
    hotdog: [2, 0],
    donut: [4, 0],
    pizza: [6, 0],
    beach: [5, 1],
    taco: [1, 1],
    ramen: [0, 2],
    sushi: [2, 2],
    crepe: [6, 2],
    waffle: [5, 3],
    kebab: [3, 3],
    dumpling: [0, 4],
    pho: [4, 4],
    curry: [6, 4],
    fishchips: [7, 5],
    bbq: [3, 5],
    paella: [2, 6],
    icecream: [4, 6],
  },
};
for (const [id, [i, j]] of Object.entries(CONFIG.MAP.plots))
  CONFIG.SHOPS[id].map = { x: (330 + 240 * i) * CONFIG.MAP.ZOOM, y: (300 + 154 * j) * CONFIG.MAP.ZOOM };
for (const k of ['W', 'H', 'TW', 'TH']) CONFIG.MAP[k] *= CONFIG.MAP.ZOOM; // from here on, map sizes are in screen units
