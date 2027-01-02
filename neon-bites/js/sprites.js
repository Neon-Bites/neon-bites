/* =====================================================================
   SPRITES – the glossy cartoon art. Every picture in /img was modelled in
   3D and painted over (see README). This file is loaded after the entity
   classes and swaps their drawing for the pictures. If a picture has not
   loaded yet, the older hand-drawn shapes are used, so nothing is blank.
   Positions, tap areas, timings and rules are NOT changed here.
   ===================================================================== */
(() => {
  const SHOP_ORDER = [
    'hotdog',
    'donut',
    'pizza',
    'beach',
    'taco',
    'ramen',
    'sushi',
    'crepe',
    'waffle',
    'kebab',
    'dumpling',
    'pho',
    'curry',
    'fishchips',
    'bbq',
    'paella',
    'icecream',
  ];
  // toppings shown when an order doesn't list any (Easy / Normal), as bits of the shop's 3 toppings
  const USUAL = {
    hotdog: 3,
    donut: 6,
    pizza: 1,
    beach: 7,
    taco: 3,
    ramen: 3,
    sushi: 3,
    crepe: 5,
    waffle: 3,
    kebab: 3,
    dumpling: 5,
    pho: 3,
    curry: 3,
    fishchips: 3,
    bbq: 5,
    paella: 5,
    icecream: 5,
  };
  const TOPS = Object.values(CONFIG.SHOPS)
    .flatMap(s => s.toppings)
    .filter((t, i, a) => a.indexOf(t) === i)
    .sort();
  const SHOP_OF = Object.fromEntries(Object.entries(CONFIG.SHOPS).map(([id, s]) => [s.main, id]));
  SHOP_OF.patty = SHOP_OF.bun = 'beach';
  // how far each cooker lifts the food above the worktop, in game pixels
  const LIFT = { beach: 8, kebab: 7, hotdog: -1, taco: 5, crepe: 6, pizza: 4, waffle: 8, bbq: 9, donut: 3, fishchips: 3, icecream: 3 };

  /* ---------- loading (only what the current shop needs) ---------- */
  const imgs = {};
  const img = name => {
    let i = imgs[name];
    if (!i) {
      i = imgs[name] = new Image();
      i.src = `img/${name}.webp`;
    }
    return i.complete && i.naturalWidth ? i : null;
  };
  Art.img = img;
  /* 0..1: how many of the pictures asked for so far have arrived (a missing one counts too, so loading never gets stuck) */
  Art.loaded = town => {
    const l = Object.entries(imgs)
      .filter(([n]) => town || !/^(house|town)_/.test(n))
      .map(([, i]) => i); // town: count the map's pictures too
    return l.filter(i => i.complete).length / Math.max(1, l.length);
  };
  Art.needTown = () => {
    const M = CONFIG.MAP;
    Object.keys(M.plots).forEach(id => img('house_' + id));
    for (let r = 0; r * M.TH < M.H; r++) for (let c = 0; c * M.TW < M.W; c++) img(`town_${c}_${r}`);
  };
  ['menu', 'beach', 'icons', 'tops', 'cups', 'plate', 'guide'].forEach(img);
  // the trays and the drinks machine have a picture for each number of toppings / flavours
  const barName = () => {
    const n = CONFIG.diff().toppings,
      s = Save.data.shop;
    return n === 3 ? 'bar_' + s : n === 2 ? `bar_${s}_2` : s === 'beach' ? 'bar_buns' : null;
  };
  const styled = (piece, plain) => Styles.worn(piece) || plain; // js/styles.js: the bought look, else the theme of the shop
  const cookName = n => `cook_${Save.data.shop}_${n}${Styles.worn('stove') ? '_' + Styles.worn('stove') : ''}`;
  const drinksName = () => `drinks_${styled('drinks', CONFIG.THEME)}_${['2', '2', '2m', '3'][CONFIG.diff().flavors]}`;
  const boxName = look => (CONFIG.coldBox() ? `warmer_${Save.data.shop}${look ? '_' + look : ''}` : `warmer_${look || CONFIG.THEME}`);
  const keeperName = () => boxName(Styles.worn('box')),
    floorName = () => 'floor_' + styled('counter', CONFIG.THEME),
    trashName = open => `trash_${styled('bin', CONFIG.THEME)}_${open}`;
  /* every picture the kitchen of this shop needs right now, and the people who come here (90 and 91 are the rude ones, 92 the food critic, 93 the boss) */
  Art.kitchen = () =>
    [
      'food_' + Save.data.shop,
      cookName(CONFIG.STATIONS[0].slots.length),
      barName(),
      floorName(),
      drinksName(),
      'rack_' + styled('drinks', CONFIG.THEME),
      keeperName(),
      trashName(0),
      trashName(1),
    ]
      .filter(n => !!n)
      .concat(
        Regulars.here()
          .concat([90, 91, 92, 93])
          .flatMap(i => ['person' + i, 'acts' + i]),
      );
  const useShop = CONFIG.useShop;
  CONFIG.useShop = id => {
    useShop(id);
    for (const n of Art.kitchen()) img(n);
  };
  for (const f of ['Lilita One', 'Fredoka']) if (document.fonts) document.fonts.load(`20px "${f}"`);

  /* Food, plates and machines have their real shadow in the picture (art3d/lib.py). This soft one is for people and for where a machine touches the floor. */
  const shadow = (ctx, x, y, rx, ry, a = 0.28) => {
    const g = ctx.createRadialGradient(0, 0, 0, 0, 0, 1);
    g.addColorStop(0, `rgba(60,25,5,${a})`);
    g.addColorStop(0.65, `rgba(60,25,5,${a * 0.75})`);
    g.addColorStop(1, 'rgba(60,25,5,0)');
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(rx, ry);
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.arc(0, 0, 1, 0, 7);
    ctx.fill();
    ctx.restore();
  };
  Art.shadow = shadow;
  /* one 130-wide cell of a shop's food sheet, standing on the point (x, y) */
  const burntCache = {};
  const cell = (ctx, shop, n, x, y, s, burnt) => {
    let im = img('food_' + shop);
    if (!im) return false;
    const h = shop === 'icecream' ? 300 : 260,
      a = shop === 'icecream' ? 0.72 : 0.64;
    let sx = (n % 5) * 260,
      sy = Math.floor(n / 5) * h;
    if (burnt) {
      // charred copy, made once
      const k = shop + n;
      if (!burntCache[k]) {
        const c = (burntCache[k] = document.createElement('canvas'));
        c.width = 260;
        c.height = h;
        const b = c.getContext('2d');
        b.drawImage(im, sx, sy, 260, h, 0, 0, 260, h);
        b.globalCompositeOperation = 'source-atop';
        b.fillStyle = shop === 'icecream' ? 'rgba(205,140,120,.45)' : 'rgba(24,14,10,.74)';
        b.fillRect(0, 0, 260, h);
      }
      im = burntCache[k];
      sx = sy = 0;
    }
    const q = burnt && shop === 'icecream' ? 0.62 : 1; // melted ice cream sinks instead of charring
    ctx.drawImage(im, sx, sy, 260, h, x - 65 * s, y - (h / 2) * a * s * q, 130 * s, (h / 2) * s * q);
    return true;
  };
  const maskOf = (shop, tops) => (tops ? tops.reduce((m, t) => m | (1 << CONFIG.SHOPS[shop].toppings.indexOf(t)), 0) : USUAL[shop]);

  /* ---------- food ---------- */
  const oldFood = Art.food;
  Art.food = function (ctx, id, x, y, s = 1, o = {}) {
    if (CONFIG.tall > 1) {
      CONFIG.keep(ctx, x, y + 20 * s, () => Art.food(ctx, id, x, y, s, o));
      return;
    }
    if (id === 'soda') {
      const im = img('cups');
      if (!im) return oldFood.call(this, ctx, id, x, y, s, o);
      const k = s * 1.12,
        f = o.fill ?? 1,
        gy = y + 32 * s,
        col = { cola: 1, orange: 2, lemon: 3 }[o.flavor || 'cola'],
        top = gy - 92.4 * k;
      const cup = (c, from) =>
        ctx.drawImage(im, c * 160, 220 * from, 160, 220 * (1 - from), x - 40 * k, top + 110 * k * from, 80 * k, 110 * k * (1 - from));
      if (f >= 1) return cup(col, 0);
      cup(0, 0);
      if (f > 0.02) cup(col, 0.9 - 0.5 * f);
      return;
    }
    const shop = SHOP_OF[id];
    if (!shop) return oldFood.call(this, ctx, id, x, y, s, o);
    const n =
      id === 'patty'
        ? 9
        : id === 'bun'
          ? 10
          : id === 'burger' && o.patty === false
            ? 10 + maskOf('beach', o.tops || [])
            : maskOf(shop, o.tops);
    if (!img('food_' + shop)) {
      // another shop's dish (map, menus): use the small icon sheet
      const ic = img('icons'),
        i = SHOP_ORDER.indexOf(shop);
      if (!ic) return oldFood.call(this, ctx, id, x, y, s, o);
      ctx.drawImage(ic, (i % 5) * 170, Math.floor(i / 5) * 170, 170, 170, x - 65 * s, y - 62 * s, 130 * s, 130 * s);
      return;
    }
    cell(ctx, shop, n, x, y + 20 * s, s * 1.06, o.burnt);
  };
  const oldTopping = Art.topping;
  Art.topping = function (ctx, id, x, y, s = 1) {
    const im = img('tops'),
      i = TOPS.indexOf(id);
    if (!im || i < 0) return oldTopping.call(this, ctx, id, x, y, s);
    const w = 50 * s;
    ctx.drawImage(im, (i % 8) * 96, Math.floor(i / 8) * 96, 96, 96, x - w / 2, y - w * 0.56, w, w);
  };
  const oldPlate = Art.plate;
  Art.plate = function (ctx, x, y, hi) {
    const im = img('plate');
    if (!im) return oldPlate.call(this, ctx, x, y, hi);
    ctx.drawImage(im, x - 65, y - 60.5, 130, 110);
    if (hi) {
      ctx.beginPath();
      ctx.ellipse(x, y - 3, 56, 38, 0, 0, 7);
      ctx.lineWidth = 5;
      ctx.strokeStyle = hi;
      ctx.stroke();
    }
  };

  /* ---------- kitchen pieces ---------- */
  const piece = (ctx, name, d, dx = 0) => {
    const im = img(name);
    if (!im) return false;
    const pt = d.h > 120 ? 14 : 38;
    shadow(ctx, d.x + dx + d.w / 2, d.y + d.h, d.w * 0.54, 11, 0.24);
    ctx.drawImage(im, d.x + dx - 14, d.y - pt, d.w + 28, d.h + 14 + pt);
    return true;
  };
  const tag = (ctx, label, x, y, color, centre) => {
    if (CONFIG.tall > 1) {
      CONFIG.keep(ctx, centre ? x : x + 20, y + 20, () => tag(ctx, label, x, y, color, centre));
      return;
    }
    ctx.font = '15px "Lilita One", "Trebuchet MS", sans-serif';
    const w = ctx.measureText(label).width + 20;
    if (centre) x -= w / 2;
    Art.rr(ctx, x, y, w, 20, 10);
    ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + 20, [
      [0, Art.lerpColor(color, '#ffffff', 0.35)],
      [0.5, color],
      [1, Art.lerpColor(color, '#000000', 0.18)],
    ]);
    ctx.fill();
    ctx.lineWidth = 2;
    ctx.strokeStyle = '#4a2408';
    ctx.stroke();
    Art.rr(ctx, x + 5, y + 3, w - 10, 5, 2.5);
    ctx.fillStyle = 'rgba(255,255,255,.35)';
    ctx.fill();
    Art.text(ctx, label, x + w / 2, y + 11, 13, '#ffffff', 'center', 0, 900);
  };
  Art.tag = tag;
  /* a piece of the kitchen in one of its looks, for the STYLES screen, centred on (x, y) */
  Art.stylePic = (ctx, piece, look, x, y) => {
    const n = CONFIG.STATIONS[0].slots.length,
      th = look || CONFIG.THEME;
    const im = img(
      piece === 'stove'
        ? `cook_${Save.data.shop}_${n}${look ? '_' + look : ''}`
        : piece === 'box'
          ? boxName(look)
          : piece === 'drinks'
            ? `drinks_${th}_2`
            : piece === 'counter'
              ? 'floor_' + th
              : `trash_${th}_0`,
    );
    if (!im) return;
    if (piece === 'stove')
      ctx.drawImage(im, 0, 0, im.width * 0.46, im.height, x - 91, y - 66, 183, (183 * im.height) / (im.width * 0.46)); // two cookers are enough to see
    else if (piece === 'counter') ctx.drawImage(im, 0, 0, im.width * 0.3, im.height * 0.95, x - 76, y - 75, 152, 150);
    else {
      const w = piece === 'drinks' ? 150 : 140;
      ctx.drawImage(im, x - w / 2, y - (w * im.height) / im.width / 2 + 2, w, (w * im.height) / im.width);
    }
  };
  const wrap = (cls, fn) => {
    const old = cls.prototype.draw;
    cls.prototype.draw = function (ctx, t, game) {
      if (fn.call(this, ctx, t, game) === false) old.call(this, ctx, t, game);
    };
  };

  wrap(CookStation, function (ctx, t) {
    const d = this.def,
      drinks = d.id === 'drinks';
    const name = drinks ? drinksName() : cookName(this.slots.length);
    if (!img(name) || (!drinks && !img('food_' + Save.data.shop))) return false;
    piece(ctx, name, d);
    tag(ctx, d.label, d.x + d.w / 2, d.y + d.h - 21, d.color, true);
    this.slots.forEach(s => {
      if (CONFIG.tall > 1 && !d.smoke) CONFIG.keep(ctx, s.x, s.y + 20, () => s.drawArt(ctx, t));
      else s.drawArt(ctx, t); // (the lid of the smoker has to fit the smoker)
    });
  });

  /* The smoker works like a real one: the lid comes down over the ribs, wood smoke rolls out, and it opens to baste and when they are ready.
     The lid is cut from the picture of the smoker, so it fits every style: its upper part gets longer, the part with the handle slides down. */
  const smoker = (ctx, s, t, c) => {
    const d = s.def,
      shut = s.state === 'cooking' && !(s.flipAnim > 0),
      x = s.x,
      top = d.y - 8;
    if (s.lid <= 0) return;
    const im = img(cookName(s.st.slots.length));
    if (!im) return;
    const k = s.lid * s.lid * (3 - 2 * s.lid),
      q = im.width / (d.w + 28),
      sx = (x - 57 - d.x + 14) * q,
      low = 65 * k;
    ctx.drawImage(im, sx, 6 * q, 114 * q, 24 * q, x - 57, top, 114, 24 + low);
    ctx.drawImage(im, sx, 30 * q, 114 * q, 36 * q, x - 57, top + 24 + low, 114, 36);
    if (k > 0.4) {
      // a window: watch the meat turn dark in the glow of the coals
      const wy = top + 15,
        wh = 8 + 45 * k,
        g = 0.55 + 0.12 * Math.sin(t * 5 + x);
      ctx.save();
      Art.rr(ctx, x - 43, wy, 86, wh, 12);
      ctx.fillStyle = '#2a1410';
      ctx.fill();
      ctx.clip();
      ctx.fillStyle = Art.lin(ctx, 0, wy, 0, wy + wh, [
        [0, 'rgba(255,120,30,0)'],
        [1, `rgba(255,130,30,${g})`],
      ]);
      ctx.fillRect(x - 43, wy, 86, wh);
      cell(ctx, 'bbq', 8, x, wy + wh / 2 + 7, 0.88, false);
      ctx.save();
      ctx.globalAlpha *= c;
      cell(ctx, 'bbq', 9, x, wy + wh / 2 + 7, 0.88, false);
      ctx.restore();
      ctx.globalAlpha *= 0.4;
      for (let i = 0; i < 3; i++)
        Art.puff(ctx, x - 50 + ((t * 16 + i * 36) % 104), wy + 14 + i * 11 + 4 * Math.sin(t * 2 + i * 2), 15, '#ece4de'); // smoke behind the glass
      ctx.restore();
      Art.rr(ctx, x - 43, wy, 86, wh, 12);
      ctx.lineWidth = 3.5;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      ctx.beginPath();
      ctx.moveTo(x - 33, wy + 17);
      ctx.lineTo(x - 24, wy + 7);
      ctx.lineWidth = 4;
      ctx.lineCap = 'round';
      ctx.strokeStyle = 'rgba(255,255,255,.6)';
      ctx.stroke();
      ctx.lineCap = 'butt';
    }
    if (shut && s.lid >= 1 && Math.random() < 24 * FX.live) FX.puff(x, top + 2, Math.random() < 0.5 ? '#d8d2ce' : '#b8b0ac', 1, 12, 36); // wood smoke
  };
  /* the sauce brush goes over the ribs once, p: 0..1 */
  const brush = (ctx, x, y, p) => {
    ctx.save();
    ctx.translate(x - 38 + 76 * p, y - 6 + 7 * Math.sin(p * 19));
    ctx.rotate(0.5);
    Art.rr(ctx, -4, -50, 8, 36, 4);
    ctx.lineWidth = 5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.fillStyle = '#e0a050';
    ctx.fill();
    Art.rr(ctx, -10, -18, 20, 18, 5);
    ctx.stroke();
    ctx.fillStyle = '#7a1a0a';
    ctx.fill();
    Art.rr(ctx, -10, -18, 20, 7, 3);
    ctx.fillStyle = '#f4f0e6';
    ctx.fill();
    ctx.restore();
  };

  /* What is on one cooker: heat glow, food, steam, then the timers and prompts. */
  CookSlot.prototype.drawArt = function (ctx, t) {
    const C = CONFIG.COLORS,
      d = this.def,
      shop = Save.data.shop,
      base = d.base || d.id,
      drinks = d.id === 'drinks';
    const sx = this.shakeT > 0 ? Math.sin(t * 80) * 5 : 0;
    const x = this.x + sx,
      y = this.y,
      burnt = this.state === 'burnt',
      cooking = this.state === 'cooking' || this.state === 'flip',
      hot = ['grill', 'oven', 'pot'].includes(base) || !!d.stirWindow;
    const word = (s, yy, size, col) => Art.text(ctx, s, this.x, yy, size, col, 'center', 6, 900);
    if (this.state === 'empty') {
      this.lid = 0;
      ctx.globalAlpha = 0.6 + 0.25 * Math.sin(t * 3 + this.x);
      word(drinks ? 'POUR' : d.startLabel || 'TAP', y + (drinks ? -4 : 4), drinks ? 14 : 19, '#ffffff');
      ctx.globalAlpha = 1;
      return;
    }
    if (this.grab) return; // it is in the player's hand
    if (drinks) Art.food(ctx, 'soda', x, y - 18, 0.72, { fill: this.state === 'cooking' ? this.progress : 1, flavor: this.flavor });
    else {
      const c = this.state === 'done' || burnt ? 1 : Math.min(1, this.progress),
        gy = y + 4 - (LIFT[shop] ?? 15);
      if (hot && cooking && base !== 'pot') {
        // fire glow under the food
        const g = 0.32 + 0.12 * Math.sin(t * 9 + this.x),
          r = Art.rad(ctx, 0, 0, 1, [
            [0, `rgba(255,190,60,${g})`],
            [0.6, `rgba(255,110,20,${g * 0.7})`],
            [1, 'rgba(255,80,0,0)'],
          ]);
        ctx.save();
        ctx.globalCompositeOperation = 'lighter';
        ctx.translate(this.x, gy);
        ctx.scale(58, 40);
        ctx.fillStyle = r;
        ctx.beginPath();
        ctx.arc(0, 0, 1, 0, 7);
        ctx.fill();
        ctx.restore();
      }
      const bubble = cooking ? Math.sin(t * 10 + this.x) * 0.8 : 0;
      const hop = this.flipAnim > 0 && !d.smoke ? Math.sin((1 - this.flipAnim / 0.35) * Math.PI) * 22 : 0;
      cell(ctx, shop, 8, x, gy + bubble - hop, 1, burnt); // raw…
      if (c > 0) {
        ctx.save();
        ctx.globalAlpha *= c;
        cell(ctx, shop, 9, x, gy + bubble - hop, 1, burnt);
        ctx.restore();
      } // …turning cooked
      if (d.smoke) {
        if (this.flipAnim > 0) brush(ctx, this.x, gy, 1 - this.flipAnim / 0.6);
        smoker(ctx, this, t, c);
      }
      if (shop !== 'icecream' && !(d.smoke && cooking) && Math.random() < (cooking ? 8 : burnt ? 12 : 2.4) * FX.live)
        FX.puff(this.x, gy - 14, burnt && CONFIG.ruinKind() === 'burn' ? '#4a4038' : '#ffffff', 1, burnt ? 9 : 6, 34);
    }
    const ring = (p, col, r = this.r) => CONFIG.keep(ctx, this.x, y, () => Art.ring(ctx, this.x, y - (drinks ? 8 : 6), r, p, col));
    const prompt = (s, col) => {
      CONFIG.keep(ctx, this.x, y, () => {
        const k = 1 + Math.sin(t * 14) * 0.08;
        ctx.save();
        ctx.translate(this.x, y - 58);
        ctx.scale(k, k);
        Art.button(ctx, -46, -18, 92, 36, s, 21, col);
        ctx.restore();
      });
    };
    if (this.state === 'cooking') ring(this.progress, C.green);
    if (this.state === 'flip') {
      ring(this.flipT / d.flipWindow, C.cyan);
      prompt(d.flipLabel || 'FLIP!', '#22b8ff');
    }
    if (this.stirShown) {
      ring(this.stirT / (d.stirWindow * CONFIG.diff().burn), C.pink, this.r + 6);
      prompt(d.stirLabel || 'STIR!', '#ff4f9a');
    }
    if (this.state === 'done') {
      if (d.burnTime !== Infinity) ring(1 - this.held / this.burnTime, this.warn ? C.red : C.yellow);
      const bx = this.x + this.r * 0.75,
        by = y - this.r * 0.8;
      Art.circle(ctx, bx, by, 12, '#3ac53a', '#ffffff', 2.5);
      Art.text(ctx, '✓', bx, by + 1, 16, '#ffffff');
    }
    if (burnt) word(d.burntLabel || 'BURNT', y + this.r - 20, 18, '#ff5a4a');
  };
  const oldTap = CookSlot.prototype.tap; // a little hop when the food is flipped
  CookSlot.prototype.tap = function (...a) {
    if (this.state === 'flip') this.flipAnim = this.def.smoke ? 0.6 : 0.35;
    return oldTap.apply(this, a);
  };

  const NAMES = {
    sourcream: 'SOUR CREAM',
    pinkglaze: 'PINK GLAZE',
    chocsauce: 'CHOC SAUCE',
    chillioil: 'CHILLI OIL',
    bbqsauce: 'BBQ SAUCE',
  };
  wrap(SourceStation, function (ctx) {
    const d = this.def;
    if (!piece(ctx, barName(), d)) return false;
    tag(ctx, d.label, d.x + 8, d.y + 1, d.color);
    const label = (s, x) => Art.text(ctx, s, x, d.y + 147.5, 11, '#ffffff', 'center', 0, 900);
    if (d.gives) label('BUNS', this.custom ? d.x + 75 : d.x + d.w / 2);
    this.bins.forEach(b => label(NAMES[b.id] || b.id.toUpperCase(), b.x + b.w / 2));
  });
  wrap(TrashStation, function (ctx, t, game) {
    const d = this.def;
    if (!piece(ctx, trashName(this.lid > 0 ? 1 : 0), d)) return false;
    tag(ctx, d.label, d.x + d.w / 2, d.y + d.h - 21, '#2f9a45', true);
  });
  wrap(Rack, function (ctx, t, game) {
    const ox = Math.sin(t * 60) * 5 * this.wiggle;
    if (!piece(ctx, 'rack_' + styled('drinks', CONFIG.THEME), this, ox)) return false;
    this.spots.forEach((s, i) => {
      if (this.cups[i] && !this.cups[i].grab) Art.food(ctx, this.item, s.x + ox, this.y + 60, 0.72, { flavor: this.cups[i].flavor });
    });
    tag(ctx, this.label, this.x + this.w / 2 + ox, this.y + this.h - 21, this.color, true);
  });
  wrap(Warmer, function (ctx, t, game) {
    const ox = Math.sin(t * 60) * 5 * this.wiggle;
    if (!piece(ctx, keeperName(), this, ox)) return false;
    const x = this.x + ox,
      y = this.y,
      cold = CONFIG.coldBox() !== '';
    this.spots.forEach((s, i) => {
      const e = this.items[i];
      if (e && !e.grab)
        Art.food(ctx, e.item, s.x + ox, y + 70, e.item === 'hotdog' ? 0.46 : 0.52, {
          tops: CONFIG.customOrders() ? [] : undefined,
          ...this.look(e),
        });
    });
    const g = 0.4 + 0.08 * Math.sin(t * 4); // warm light falling from the lamps; in a freezer or fridge cold mist drifts down
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 3; i++) {
      const lx = x + 24 + i * 46;
      ctx.fillStyle = Art.lin(ctx, 0, y + 2, 0, y + 92, [
        [0, cold ? `rgba(190,235,255,${g * 0.7})` : `rgba(255,190,80,${g})`],
        [1, cold ? 'rgba(160,220,255,0)' : 'rgba(255,150,40,0)'],
      ]);
      ctx.beginPath();
      ctx.moveTo(lx - 8, y + 2);
      ctx.lineTo(lx + 8, y + 2);
      ctx.lineTo(lx + 24, y + 92);
      ctx.lineTo(lx - 24, y + 92);
      ctx.fill();
    }
    ctx.restore();
    this.drawMarks(ctx, t, ox);
    tag(ctx, CONFIG.keeper(), x + this.w / 2, y + this.h - 21, cold ? '#2a9cf0' : '#ff7a1a', true);
  });
  const oldCounter = Art.counter,
    oldFloor = Art.floor;
  Art.counter = function (ctx, y, h) {
    const im = img(floorName());
    if (!im) return oldCounter.call(this, ctx, y, h);
    floorPic(ctx, im, y - 10, CONFIG.H - y + 10);
  };
  /* the kitchen top, mirrored into the extra room at the sides and below */
  const floorPic = (ctx, im, y, h) => {
    const V = CONFIG.VIEW,
      W = CONFIG.W,
      px = im.width / W,
      ph = im.height / h,
      m = Math.ceil(V.x),
      n = Math.ceil(V.y);
    ctx.drawImage(im, 0, y, W, h);
    if (m)
      for (const [sx, x] of [
        [0, 0],
        [W - m, 2 * W],
      ]) {
        ctx.save();
        ctx.translate(x, 0);
        ctx.scale(-1, 1);
        ctx.drawImage(im, sx * px, 0, m * px, im.height, x ? W - m : 0, y, m + 0.5, h);
        ctx.restore();
      }
    if (n) {
      ctx.save();
      ctx.translate(0, 2 * (y + h));
      ctx.scale(1, -1);
      ctx.drawImage(im, 0, (h - n) * ph, im.width, n * ph, -m, y + h - n, W + 2 * m, n + 0.5);
      ctx.restore();
    }
  };
  Art.floor = function (ctx, y) {
    if (!img(floorName())) oldFloor.call(this, ctx, y);
  };

  /* ---------- customers: 64 different people, 4 moods each ---------- */
  const oldPerson = Art.person;
  const ACTS = ['hold', 'cheer', 'wave', 'shrug', 'fist', 'cross'];
  Art.person = function (ctx, x, y, look, mood, t, act = '') {
    const im = img('person' + look.who),
      am = act ? img('acts' + look.who) : null;
    if (!im) return oldPerson.call(this, ctx, x, y, look, mood, t);
    const k = 1 + Math.sin(t * 2.2 + look.who) * 0.006; // breathing
    shadow(ctx, x + 44, y + 96, 74, 20, 0.34); // on the sand, away from the sun
    ctx.save();
    ctx.translate(x, y + 114);
    ctx.scale(1, k);
    if (mood === 'angry') ctx.rotate(Math.sin(t * 22) * (am ? 0.035 : 0.012));
    if (am)
      ctx.drawImage(am, ACTS.indexOf(act) * 357, 0, 357, 360, -105, -211.7, 210, 211.7); // same scale, more room for the arms
    else ctx.drawImage(im, { ok: 0, happy: 1, worried: 2, angry: 3 }[mood] * 255, 0, 255, 350, -75, -206, 150, 206);
    ctx.restore();
    if (mood === 'angry') {
      // the cartoon anger mark: four red corners, throbbing
      const q = 1 + 0.18 * Math.sin(t * 12);
      ctx.save();
      ctx.translate(x + 50, y - 62);
      ctx.scale(q, q);
      ctx.lineCap = 'round';
      for (const [w, c] of [
        [9, '#ffffff'],
        [5, '#f0302a'],
      ])
        for (const [sx, sy] of [
          [1, 1],
          [-1, 1],
          [1, -1],
          [-1, -1],
        ]) {
          ctx.beginPath();
          ctx.moveTo(sx * 13, sy * 4.5);
          ctx.quadraticCurveTo(sx * 4.5, sy * 4.5, sx * 4.5, sy * 13);
          ctx.lineWidth = w;
          ctx.strokeStyle = c;
          ctx.stroke();
        }
      ctx.restore();
    }
  };

  /* ---------- beach ---------- */
  const oldBeach = Art.beach;
  Art.beach = function (ctx, t, bottom, fever) {
    const play = bottom < 300,
      im = img(play ? 'beach' : 'menu');
    if (!im) return oldBeach.call(this, ctx, t, bottom, fever);
    const W = CONFIG.W,
      hz = bottom * 0.44,
      sh = play ? bottom * 0.64 : bottom * 0.535;
    ctx.drawImage(im, 0, 0, W, bottom);
    ctx.fillStyle = '#ffffff'; // twinkles on the water
    for (let i = 0; i < 34; i++) {
      const a = Math.sin(t * 2.4 + i * 1.7);
      if (a <= 0.2) continue;
      ctx.globalAlpha = a * 0.75;
      ctx.fillRect((i * 173.3 + Math.sin(t * 0.3 + i) * 8) % W, hz + 3 + (((i * 37) % 100) / 100) * (sh - hz - 6), 5 + (i % 4) * 2, 1.6);
    }
    ctx.globalAlpha = 1;
    if (fever) {
      ctx.fillStyle = Art.lin(ctx, 0, 0, 0, bottom, [
        [0, 'rgba(255,60,170,.42)'],
        [1, 'rgba(255,170,60,.25)'],
      ]);
      ctx.fillRect(0, 0, W, bottom);
    }
  };
  const flatBeach = Art.beach;
  Art.beach = function (ctx, t, bottom, fever) {
    CONFIG.cover(ctx, bottom < 300 ? 150 : bottom / 2, () => flatBeach.call(this, ctx, t, bottom, fever));
  };
  const oldLight = Art.lighting;
  Art.lighting = function (ctx, fever) {
    if (!img('beach')) oldLight.call(this, ctx, fever);
  };

  /* ---------- map ---------- */
  const greyHouses = {};
  Art.town = (ctx, mx, my, z = 1) => {
    // the ground is cut into tiles, so only the part on screen is loaded and drawn
    const M = CONFIG.MAP,
      tw = M.TW * z,
      th = M.TH * z;
    ctx.fillStyle = '#4fc4ec';
    CONFIG.fill(ctx);
    for (let r = 0; r * M.TH < M.H; r++)
      for (let c = 0; c * M.TW < M.W; c++) {
        const x = c * tw - mx * z,
          y = r * th - my * z,
          im =
            x < CONFIG.W + 200 + CONFIG.VIEW.x &&
            x > -tw - 200 - CONFIG.VIEW.x &&
            y < CONFIG.H + 200 + CONFIG.VIEW.y &&
            y > -th - 200 - CONFIG.VIEW.y &&
            img(`town_${c}_${r}`);
        if (im) ctx.drawImage(im, x, y, tw + 1.5 * z, th + 1.5 * z); // a little extra, so no gaps show; it grows with the zoom, so the ground stays locked to the houses
      }
  };
  const greyHouse = id => {
    const im = img('house_' + id);
    if (im && !greyHouses[id]) {
      const c = (greyHouses[id] = document.createElement('canvas'));
      c.width = im.width;
      c.height = im.height;
      const g = c.getContext('2d');
      g.drawImage(im, 0, 0);
      g.globalCompositeOperation = 'saturation';
      g.fillStyle = '#808080';
      g.fillRect(0, 0, c.width, c.height);
      g.globalCompositeOperation = 'destination-in';
      g.drawImage(im, 0, 0);
    }
    return greyHouses[id];
  };
  /* While the map is open, get one more picture ready per frame, so scrolling to a new part of town never stutters. */
  let warm = null;
  const speck = document.createElement('canvas').getContext('2d');
  Art.warmMap = () => {
    const M = CONFIG.MAP;
    if (!warm) {
      warm = Object.keys(M.plots).map(id => 'house_' + id);
      for (let r = 0; r * M.TH < M.H; r++) for (let c = 0; c * M.TW < M.W; c++) warm.push(`town_${c}_${r}`);
    }
    if (!warm.length) return;
    const n = warm.shift(),
      im = img(n);
    if (!im) {
      warm.push(n);
      return;
    } // still loading: come back to it
    speck.drawImage(im, 0, 0, 1, 1);
    if (n.startsWith('house_') && !Save.owns(n.slice(6))) greyHouse(n.slice(6));
  };
  Art.shopHouse = (ctx, id, x, y, own, zoom = 1) => {
    // shops you don't own yet are grey, like in the picture
    const im = own ? img('house_' + id) : greyHouse(id);
    if (!im) return false;
    const z = CONFIG.MAP.ZOOM * zoom;
    ctx.drawImage(im, x - 140 * z, y - 225 * z, 280 * z, 310 * z);
    return true;
  };

  /* ---------- lettering in the same style (buttons and windows are in gui.js) ---------- */
  Art.text = function (ctx, str, x, y, size, color, align = 'center', glow = 0, weight = 800) {
    if (CONFIG.tall > 1) {
      CONFIG.keep(ctx, x, y, () => Art.text(ctx, str, x, y, size, color, align, glow, weight));
      return;
    }
    if (`${str}`.includes(CONFIG.CURRENCY)) {
      // prices: a small seashell in the middle of the text
      let at = x - GUI.width(ctx, str, size, weight) * (align === 'center' ? 0.5 : align === 'right' ? 1 : 0);
      `${str}`.split(CONFIG.CURRENCY).forEach((part, i) => {
        if (i) {
          GUI.icon(ctx, 'coin', at + size * 0.53, y - size * 0.03, size * 0.56);
          at += size * 1.2;
        }
        if (part) {
          Art.text(ctx, part, at, y, size, color, 'left', glow, weight);
          at += GUI.width(ctx, part, size, weight);
        }
      });
      return;
    }
    ctx.save();
    ctx.font = weight >= 700 ? `${size}px "Lilita One", "Trebuchet MS", sans-serif` : `600 ${size}px "Fredoka", "Trebuchet MS", sans-serif`;
    ctx.textAlign = align;
    ctx.textBaseline = 'middle';
    if (glow || (size >= 20 && /^#f{3,}/i.test(color))) {
      // chunky brown outline instead of a neon glow
      ctx.lineJoin = 'round';
      ctx.lineWidth = Math.max(3, size * 0.17);
      ctx.strokeStyle = '#4a2408';
      ctx.strokeText(str, x, y + size * 0.05);
      ctx.strokeText(str, x, y);
    }
    ctx.fillStyle = color;
    ctx.fillText(str, x, y);
    ctx.restore();
  };
  const soft = {}; // soft round puffs for steam and smoke, one picture per colour
  Art.puff = (ctx, x, y, r, color) => {
    const c = color.slice(0, 7);
    if (!soft[c]) {
      const n = (soft[c] = document.createElement('canvas'));
      n.width = n.height = 64;
      const g = n.getContext('2d'),
        q = g.createRadialGradient(32, 32, 0, 32, 32, 32);
      const v = c.length === 4 ? '#' + c.slice(1).replace(/./g, '$&$&') : c;
      q.addColorStop(0, v + 'cc');
      q.addColorStop(0.5, v + '77');
      q.addColorStop(1, v + '00');
      g.fillStyle = q;
      g.fillRect(0, 0, 64, 64);
    }
    ctx.drawImage(soft[c], x - r * 1.5, y - r * 1.5, r * 3, r * 3);
  };
})();
