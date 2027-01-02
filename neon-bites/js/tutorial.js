/* =====================================================================
   TUTORIAL – led by Chef Pip (img/guide.webp), always at Top Dog.
   Part 1, the lesson: one customer, time stands still, the player does
     every step on the highlighted thing.
   Part 2, the trial game: a real little shift with a clock, four
     customers and a coin goal. Pip cheers, and points when you are stuck.
   Nothing in it touches the player's real save.
   A lesson step: { text, pose, at: () => [x, y, w, h] to highlight,
             tap: true   = the player must tap it,
             to: () => rect = the player must drag it there,
             until: () => true when the step is over (for tap and run steps),
             run: true   = the kitchen keeps cooking while we wait }
   Steps with none of these go on with a tap anywhere.
   ===================================================================== */
const Tutorial = {
  GIFT: 80, // coins for finishing it the first time: exactly one first upgrade
  TRIAL: {
    time: 90,
    target: 30,
    patience: 45,
    together: 2, // at most this many customers at once
    orders: [
      // [who (see Regulars.LIST), what they want]
      [1, [{ id: 'hotdog', tops: ['mustard'] }]],
      [
        2,
        [
          { id: 'soda', flavor: 'orange' },
          { id: 'hotdog', tops: ['ketchup'] },
        ],
      ],
      [5, [{ id: 'hotdog', tops: ['ketchup', 'mustard'] }]],
      [
        10,
        [
          { id: 'hotdog', tops: ['ketchup'] },
          { id: 'soda', flavor: 'cola' },
        ],
      ],
    ],
  },
  /* Pip's moves: columns in the picture, and how fast Pip goes back and forth. Each has five steps. */
  MOVES: [
    ['talk', 2.2],
    ['wave', 7],
    ['point', 3.2],
    ['tap', 6.5],
    ['drag', 3.4],
    ['wait', 3],
    ['cheer', 8],
    ['worry', 5],
  ],
  real: null,
  phase: 'lesson',
  i: 0,
  t: 0,
  nudge: 0,

  isNew() {
    const d = Save.data;
    return !d.tut && d.unlocked === 1 && d.owned.length === 1 && !d.coins && !Object.keys(d.stars).length;
  },

  /* onlyTrial: skip the lesson and go straight to the trial game */
  start(onlyTrial) {
    const own = Save.data,
      practice = {
        coins: 0,
        unlocked: 1,
        stars: {},
        upg: {},
        shopUpg: {},
        difficulty: 'normal',
        shop: 'hotdog',
        owned: ['hotdog'],
        prog: {},
        pals: {},
      };
    const use = d => {
      Save.data = d;
      CONFIG.useShop(d.shop);
    };
    use(practice);
    use(own); // asks for the practice kitchen's pictures
    App.soon(() => {
      this.real = own;
      Save.locked = true;
      Save.data = practice;
      if (onlyTrial) this.beginTrial();
      else this.begin();
    });
  },
  customer(g, who, slot, order, patience) {
    const c = new Customer(slot, g.slotX[slot], order, patience);
    c.who = c.look.who = who;
    c.reg = Regulars.LIST[who];
    c.hearts = 0;
    c.maxPatience = c.patience = patience;
    g.customers.push(c);
    return c;
  },
  begin() {
    const g = (this.g = App.game = new Game(1));
    g.introT = 0;
    this.c = this.customer(
      g,
      0,
      0,
      [
        { id: 'hotdog', tops: ['ketchup'] },
        { id: 'soda', flavor: 'cola' },
      ],
      30,
    );
    this.phase = 'lesson';
    this.i = 0;
    this.t = 0;
    this.steps = this.script(g, this.c);
    App.go('tutorial');
  },
  parts(g) {
    const drinks = g.stations.find(s => s.def.id === 'drinks');
    return {
      grill: g.stations[0].slots,
      pour: drinks.slots,
      rack: g.racks[0],
      bins: g.stations.find(s => s.bins).bins,
      trash: g.stations.find(s => s.def.kind === 'trash').def,
      w: g.warmer,
    };
  },
  onSlot: s => [s.x - s.r - 4, s.y - s.r - 2, s.r * 2 + 8, s.r * 2 + 4],
  onRoll: s => [s.x - s.r - 8, s.y - s.r - 26, s.r * 2 + 16, s.r * 2 + 28],
  onPlate: p => [p.x - 60, p.y - 46, 120, 92],
  onBin: b => [b.x, b.y - 6, b.w, b.h],
  onWho: c => [c.x - 62, 60, 124, 188],
  onTrash: d => [d.x, d.y, d.w, d.h],
  onCup: (r, i) => [r.spots[i].x - 27, r.y + 22, 54, 82],

  script(g, c) {
    const P = this.parts(g),
      slot = P.grill[1],
      cup = P.pour.find(s => !s.flavor || s.flavor === 'cola') || P.pour[0],
      rack = P.rack,
      plate = g.plates[0],
      w = P.w,
      bin = P.bins.find(b => b.id === 'ketchup');
    const T = this,
      grill = () => T.onSlot(slot),
      pour = () => T.onSlot(cup);
    return [
      { pose: 'wave', text: "Hi, I'm Chef Pip! I'll help you cook your first order. Then you can try it by yourself!" },
      { text: 'Here is Rosie. The bubble shows the order: a hot dog with ketchup, and a cola.', at: () => [c.x - 62, 62, 124, 68] },
      {
        pose: 'worry',
        text: "This bar is Rosie's patience. If it runs out, Rosie leaves without paying!",
        at: () => [c.x - 48, 128, 96, 26],
      },
      { text: 'Tap the grill to start cooking a hot dog.', at: grill, tap: true, until: () => slot.state !== 'empty' },
      { pose: 'wait', text: 'Sizzling! Wait for it...', at: grill, run: true, until: () => slot.state === 'flip' },
      {
        text: 'Now tap ROLL! If you wait too long, the food burns.',
        at: () => T.onRoll(slot),
        tap: true,
        until: () => slot.state !== 'flip',
      },
      { pose: 'wait', text: 'Nearly done...', at: grill, run: true, until: () => slot.state === 'done' },
      { text: 'It is ready! Drag it onto a plate.', at: grill, to: () => T.onPlate(plate), until: () => !!plate.dish },
      {
        text: 'Rosie wants ketchup. Drag the ketchup onto the hot dog.',
        at: () => T.onBin(bin),
        to: () => T.onPlate(plate),
        until: () => plate.dish && plate.dish.tops.includes('ketchup'),
      },
      { text: 'Perfect! Now drag the hot dog to Rosie.', at: () => T.onPlate(plate), to: () => T.onWho(c), until: () => !plate.dish },
      { text: 'Now the cola. Tap the machine to pour one.', at: pour, tap: true, until: () => cup.state !== 'empty' },
      { pose: 'wait', text: 'Pouring...', at: pour, run: true, until: () => cup.state === 'done' },
      {
        text: 'Drag the full cup onto the drinks rack. Drinks can wait there.',
        at: pour,
        to: () => [rack.x, rack.y, rack.w, rack.h],
        until: () => rack.cups.some(Boolean),
      },
      { text: 'Now drag the cup to Rosie.', at: () => T.onCup(rack, 0), to: () => T.onWho(c), until: () => !rack.cups.some(Boolean) },
      {
        pose: 'cheer',
        text: 'Rosie paid! Fill the shell bar before the clock runs out. More shells means more stars.',
        at: () => [58, 6, 386, 44],
      },
      {
        pose: 'talk',
        text: 'Customers tell you what they think. Fast, hot food gets good reviews. A good name brings more customers and bigger tips!',
      },
      { text: 'Serve fast to fill the HEAT bar. When it is full, all tips are doubled for a while!', at: () => [446, 6, 440, 44] },
      {
        pose: 'drag',
        text: 'Plates full? Drag food into the warmer. If it goes cold, tap REHEAT. That only works once!',
        at: () => [w.x, w.y - 22, w.w, w.h + 24],
      },
      { pose: 'drag', text: 'Made a mistake? Drag the food into the trash.', at: () => [P.trash.x, P.trash.y, P.trash.w, P.trash.h] },
    ];
  },
  get step() {
    return this.steps[this.i];
  },

  /* ---------- the trial game ---------- */
  beginTrial() {
    const R = this.TRIAL,
      g = (this.g = App.game = new Game(1)),
      T = this;
    Object.assign(g, { introT: 0, time: R.time, target: R.target, spawnT: 1e9, gullT: 1e9 });
    this.phase = 'ready';
    this.t = 0;
    this.count = 3;
    this.queue = R.orders.slice();
    this.next_ = 0.3;
    this.idle = 0;
    this.tip = null;
    this.say_ = null;
    // Pip reacts to what happens
    const on = (fn, then) => {
      const old = g[fn];
      g[fn] = function (...a) {
        const r = old.apply(this, a);
        then(...a);
        return r;
      };
    };
    on('pay', c => T.say(pick([`${c.reg.name} loved it!`, 'Great job!', 'Yum! You are fast!']), 'cheer'));
    on('onBurn', () => T.say('Oh no, it burned! Tap it to clear it away.', 'worry', 3));
    on('onCustomerLeft', () => T.say('That customer left. Never mind, keep going!', 'worry', 3));
    App.go('tutorial');
  },
  say(text, pose = 'talk', secs = 2.2) {
    this.say_ = { text, pose, secs };
  },
  updateTrial(dt) {
    const g = this.g,
      R = this.TRIAL;
    this.t += dt;
    this.nudge = 0;
    if (this.phase === 'ready') return;
    if (this.phase === 'count') {
      const was = Math.ceil(this.count);
      this.count -= dt * 1.25;
      if (Math.ceil(this.count) < was) Sfx.play(this.count <= 0 ? 'win' : 'ding');
      if (this.count <= 0) {
        this.phase = 'trial';
        FX.float('GO!', CONFIG.W / 2, 230, '#ffe14d', 70, 1.2);
        this.say('Your turn! Look at the order and cook it.', 'point', 3.5);
      }
      return;
    }
    const rushed = g.rush;
    g.update(dt);
    if (g.rush && !rushed) this.say('', 'cheer', 2.2); // the big NEON RUSH! text does the talking
    if (this.say_ && (this.say_.secs -= dt) <= 0) this.say_ = null;
    // the first customer comes alone, then up to two at a time
    const here = g.customers.filter(c => c.state !== 'leaving'),
      room = g.served + g.lost ? R.together : 1;
    if (this.queue.length && here.length < room && (this.next_ -= dt) <= 0) {
      const slot = [0, 1].find(s => !g.customers.some(c => c.slot === s));
      if (slot !== undefined) {
        const [who, order] = this.queue.shift();
        this.customer(g, who, slot, order, R.patience);
        this.next_ = 1.4;
      }
    }
    // stuck? show what to do next
    this.idle += dt;
    const h = this.hint();
    this.tip = h && !g.hands.length && this.idle > (h.now ? 0.6 : 1.6) ? h : null;
    if (g.over || (!this.queue.length && !g.customers.length)) this.end(true, true);
  },
  /* The most useful thing to tap right now, or null. */
  hint() {
    const g = this.g,
      P = this.parts(g),
      T = this,
      all = g.customers
        .filter(c => c.state === 'waiting')
        .sort((a, b) => a.patience - b.patience)
        .flatMap(c => c.order.filter(o => !o.done));
    const dogs = all.filter(o => o.id === 'hotdog'),
      sodas = all.filter(o => o.id === 'soda'),
      fits = q => dogs.some(o => Customer.fits(o, 'hotdog', { tops: q.dish.tops }));
    const h = (text, at, to, now) => ({ text, at, to, now }),
      who = (id, spec) => T.onWho(g.customers.find(c => c.wants(id, spec)));
    let s;
    if ((s = P.grill.find(k => k.state === 'flip'))) return h('Quick, tap ROLL!', T.onRoll(s), null, true);
    if ((s = P.grill.find(k => k.state === 'burnt'))) return h('That one is burnt. Tap it to clear the grill.', T.onSlot(s));
    for (const q of g.plates)
      if (q.dish && fits(q)) return h('This one is ready. Drag it to the customer!', T.onPlate(q), who('hotdog', q.dish));
    for (let i = 0; i < P.rack.cups.length; i++)
      if (P.rack.cups[i] && sodas.some(o => o.flavor === P.rack.cups[i].flavor))
        return h('Drag the drink to the customer.', T.onCup(P.rack, i), who('soda', P.rack.cups[i]));
    for (const q of g.plates)
      if (q.dish) {
        const o = dogs.find(o => q.dish.tops.every(z => o.tops.includes(z))),
          m = o && o.tops.find(z => !q.dish.tops.includes(z));
        if (m) return h(`This order needs ${m}. Drag it onto the hot dog!`, T.onBin(P.bins.find(b => b.id === m)), T.onPlate(q));
      }
    if ((s = P.grill.find(k => k.state === 'done')) && g.plates.some(p => !p.dish))
      return h('Cooked! Drag the hot dog onto a plate.', T.onSlot(s), T.onPlate(g.plates.find(p => !p.dish)));
    if (dogs.length && g.plates.every(p => p.dish))
      return h('Those toppings are wrong. Drag it into the trash.', T.onPlate(g.plates[0]), T.onTrash(P.trash));
    if ((s = P.pour.find(k => k.state === 'done' && sodas.some(o => o.flavor === k.flavor))))
      return h('The drink is ready. Drag it to the customer!', T.onSlot(s), who('soda', { flavor: s.flavor }));
    const made =
      P.grill.filter(k => k.state !== 'empty').length +
      g.plates.filter(p => p.dish && dogs.some(o => p.dish.tops.every(z => o.tops.includes(z)))).length;
    if (dogs.length > made && (s = P.grill.find(k => k.state === 'empty')))
      return h('Someone wants a hot dog. Tap the grill!', T.onSlot(s));
    if ((s = P.pour.find(k => k.state === 'empty' && sodas.some(o => o.flavor === k.flavor))))
      return h(`Someone wants ${s.flavor === 'cola' ? 'a cola' : 'an orange drink'}. Tap the machine!`, T.onSlot(s));
    return null;
  },

  /* ---------- running ---------- */
  update(dt) {
    if (this.phase !== 'lesson') return this.updateTrial(dt);
    const g = this.g,
      s = this.step;
    this.t += dt;
    this.nudge = Math.max(0, this.nudge - dt * 3);
    g.tickHands(dt);
    FX.update(dt);
    if (s.run) g.stations.forEach(x => x.update(dt, g));
    g.plates.forEach(p => {
      p.update(dt);
      if (p.dish) p.dish.age = 0;
    });
    g.racks.forEach(r => r.update(dt));
    for (const c of g.customers)
      if (c.state === 'waiting') {
        c.t += dt;
        c.tick(dt);
      } else c.update(dt, g);
    g.customers = g.customers.filter(c => !c.gone);
    if (s.until && s.until()) this.next();
  },
  next() {
    this.t = 0;
    if (++this.i >= this.steps.length) {
      this.i--;
      this.beginTrial();
    }
  },
  tap(x, y, id = 0) {
    if (this.phase === 'ready') {
      if (this.t > 0.35) {
        Sfx.play('ding');
        this.phase = 'count';
      }
      return;
    }
    if (this.phase === 'count') return;
    if (this.phase === 'trial') {
      this.idle = 0;
      this.tip = null;
      this.g.tap(x, y, id);
      return;
    }
    const s = this.step;
    if (s.run) return;
    if (!s.tap && !s.to) {
      if (this.t > 0.35) {
        Sfx.play('tap');
        this.next();
      }
      return;
    }
    const [bx, by, w, h] = s.at();
    if (x >= bx && x <= bx + w && y >= by && y <= by + h) {
      this.g.tap(bx + w / 2, by + h / 2, id);
      if (s.until()) this.next();
    } else {
      this.nudge = 1;
      Sfx.play('nope');
    }
  },
  up(x, y, id = 0) {
    if (this.phase === 'trial') {
      this.idle = 0;
      this.g.letGo(x, y, id);
      return;
    }
    const s = this.phase === 'lesson' && this.step;
    if (!s || !s.to || !this.g.hands.some(h => h.id === id && !h.back)) return;
    const [bx, by, w, h] = s.to(),
      on = x !== null && x >= bx - 20 && x <= bx + w + 20 && y >= by - 20 && y <= by + h + 20;
    if (on) this.g.letGo(bx + w / 2, by + h / 2, id);
    else {
      this.g.letGo(null, null, id);
      this.nudge = 1;
    }
    if (s.until()) this.next();
  },
  /* Give the real save back. */
  end(finished) {
    const g = this.g;
    this.result = finished
      ? { earned: g.earned, served: g.served, won: g.earned >= g.target, stars: CONFIG.starsFor(g.earned, g.target) }
      : null;
    Save.data = this.real;
    Save.locked = false;
    this.real = null;
    App.game = null;
    FX.reset();
    CONFIG.useShop(Save.data.shop);
    this.gift = finished && !Save.data.tutGift ? this.GIFT : 0;
    if (this.gift) {
      Save.data.coins += this.gift;
      Save.data.tutGift = true;
    }
    Save.data.tut = true;
    Save.write();
    if (finished) Sfx.play('win');
    App.go(finished ? 'tutdone' : 'title');
  },
  skip() {
    if (this.real) this.end(false);
    else {
      Save.data.tut = true;
      Save.write();
      App.go('title');
    }
  },

  /* ---------- drawing ---------- */
  /* Chef Pip with the waist at y, acting out a move with the whole upper body; flip = to the left. */
  guide(ctx, x, y, s, pose, t, flip) {
    const im = Art.img('guide');
    if (!im) return;
    const col = Math.max(
        0,
        this.MOVES.findIndex(m => m[0] === pose),
      ),
      swing = 0.5 - 0.5 * Math.cos(t * this.MOVES[col][1]),
      row = Math.min(4, Math.floor(swing * 5)),
      hop = pose === 'cheer' ? swing * 9 : 0,
      breathe = 1 + 0.012 * Math.sin(t * 2.6);
    ctx.save();
    ctx.beginPath();
    ctx.rect(x - 260, y - 400, 520, 400);
    ctx.clip(); // hopping never shows the cut edge
    ctx.translate(x, y + 12 - hop);
    ctx.scale(flip ? -s : s, s * breathe);
    ctx.drawImage(im, col * 480, row * 378, 480, 378, -150, -236, 300, 236);
    ctx.restore();
  },
  /* A speech bubble with its tail towards Pip. side: -1 = Pip is on the left, 1 = on the right */
  bubble(ctx, x, y, w, h, side, text, o = {}) {
    const ex = side < 0 ? x : x + w,
      my = y + h * 0.55,
      path = () => {
        ctx.beginPath();
        ctx.moveTo(ex - side * 6, my - 15);
        ctx.lineTo(ex + side * 24, my + 4);
        ctx.lineTo(ex - side * 6, my + 15);
      };
    ctx.save();
    ctx.lineJoin = 'round';
    ctx.strokeStyle = GUI.INK;
    ctx.lineWidth = 7;
    Art.rr(ctx, x, y, w, h, 18);
    ctx.stroke();
    path();
    ctx.closePath();
    ctx.stroke();
    ctx.fillStyle = '#fffaf0';
    Art.rr(ctx, x, y, w, h, 18);
    ctx.fill();
    path();
    ctx.fill();
    ctx.restore();
    if (o.head) {
      Art.rr(ctx, x + 14, y - 13, GUI.width(ctx, o.head, 16) + 24, 26, 13);
      ctx.fillStyle = '#ff4f86';
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      Art.text(ctx, o.head, x + 26, y + 1, 16, '#ffffff', 'left', 4, 900);
    }
    if (o.count) Art.text(ctx, o.count, x + w - 16, y + 17, 13, '#b08a5a', 'right', 0, 900);
    GUI.wrap(ctx, text, x + 20, y + h / 2 + (o.more ? -4 : 3), o.size || 20, w - 40, 24, '#5a2e12');
    if (o.more) Art.text(ctx, o.more, x + w - 16, y + h - 15 + Math.sin(this.t * 5) * 1.5, 14, '#2a8ad8', 'right', 0, 900);
  },
  hand(ctx, x, y, up, t) {
    const d = 6 + 6 * Math.sin(t * 7);
    ctx.save();
    ctx.translate(x, y);
    if (!up) ctx.scale(1, -1);
    ctx.translate(0, d);
    ctx.rotate(-0.18);
    const parts = [
      [-6, 0, 13, 36, 6.5],
      [-13, 22, 34, 30, 11],
      [-20, 24, 14, 20, 7],
    ];
    ctx.lineWidth = 7;
    ctx.strokeStyle = GUI.INK;
    for (const p of parts) {
      Art.rr(ctx, ...p);
      ctx.stroke();
    }
    ctx.fillStyle = '#ffffff';
    for (const p of parts) {
      Art.rr(ctx, ...p);
      ctx.fill();
    }
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#c9b7a4';
    ctx.beginPath();
    ctx.moveTo(8, 28);
    ctx.lineTo(8, 38);
    ctx.moveTo(15, 29);
    ctx.lineTo(15, 38);
    ctx.stroke();
    Art.rr(ctx, -12, 50, 32, 10, 4);
    ctx.fillStyle = '#ff4f86';
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.restore();
  },
  /* a place in the game -> where it is on the screen; the customers and the bar also get wider on a tablet */
  seen(r) {
    const q = CONFIG.liftRect(r);
    if (r[1] >= 200 || r[1] < 50) {
      const z = r[1] < 50 ? CONFIG.barZoom() : 1;
      return [q[0] * z, q[1], q[2] * z, q[3]];
    }
    const z = CONFIG.folkZoom();
    return [q[0] - (q[2] * (z - 1)) / 2, q[1], q[2] * z, q[3]];
  },
  spot(ctx, r, t) {
    const p = 3 + 2 * Math.sin(t * 6),
      [x, y, w, h] = r;
    Art.rr(ctx, x - p, y - p, w + p * 2, h + p * 2, 12);
    ctx.lineWidth = 8;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.lineWidth = 4.5;
    ctx.strokeStyle = '#ffe14d';
    ctx.stroke();
  },
  pointAt(ctx, r, t) {
    const [x, y, w, h] = r,
      low = y + h / 2 > 400;
    this.hand(ctx, x + w * 0.62 + Math.sin(t * 50) * 6 * this.nudge, low ? y + 18 : y + h - 22, !low, t);
  },

  /* The hand shows the way: from one place to the other, again and again. */
  pointTo(ctx, a, b, t) {
    const k = (t * 0.6) % 1,
      e = Math.min(1, k * 1.35),
      q = e * e * (3 - 2 * e),
      x0 = a[0] + a[2] / 2,
      y0 = a[1] + a[3] / 2,
      x1 = b[0] + b[2] / 2,
      y1 = b[1] + b[3] / 2;
    const n = Math.max(3, Math.round(Math.hypot(x1 - x0, y1 - y0) / 17));
    for (let i = 1; i < n; i++) {
      ctx.beginPath();
      ctx.arc(x0 + ((x1 - x0) * i) / n, y0 + ((y1 - y0) * i) / n, 4, 0, 7);
      ctx.lineWidth = 4;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      ctx.fillStyle = '#ffe14d';
      ctx.fill();
    }
    this.hand(ctx, x0 + (x1 - x0) * q + Math.sin(t * 50) * 6 * this.nudge, y0 + (y1 - y0) * q - 6, true, 0);
  },

  draw(ctx, t) {
    if (this.phase !== 'lesson') return this.drawTrial(ctx, t);
    const s = this.step,
      W = CONFIG.W,
      H = CONFIG.H,
      V = CONFIG.VIEW,
      z = CONFIG.folkZoom(),
      holes = [];
    let r = s.at && s.at(),
      to = s.to && s.to();
    const low = r && r[1] + r[3] / 2 > 180,
      far = to && to[1] > 200,
      wide = r && r[0] + r[2] > 760,
      roof = r ? r[1] - 5 : 0;
    if (r) r = this.seen(r);
    if (to) to = this.seen(to);
    if (r) holes.push(r);
    if (far) holes.push(to);
    if (this.i > 2 && this.c.state === 'waiting') holes.push(this.seen([this.c.x - 66, 58, 132, 190])); // keep the order in view
    ctx.save();
    ctx.beginPath();
    ctx.rect(-V.x, -V.y, W + 2 * V.x, H + 2 * V.y);
    for (const [x, y, w, h] of holes) {
      ctx.moveTo(x + 10, y);
      ctx.lineTo(x, y);
      ctx.lineTo(x, y + h);
      ctx.lineTo(x + w, y + h);
      ctx.lineTo(x + w, y);
      ctx.closePath();
    }
    ctx.fillStyle = 'rgba(45,18,2,.55)';
    ctx.fill('evenodd');
    ctx.restore();
    const o = { head: 'CHEF PIP', count: `${this.i + 1} / ${this.steps.length}`, more: !s.tap && !s.run && !s.to && 'Tap to continue' },
      pose = s.pose || (s.to ? 'drag' : s.tap ? 'tap' : 'point'); // Pip shows the move the player has to make
    if (low) {
      // about the kitchen: Pip stands behind the counter
      const y = Math.min(250, wide ? roof : 250),
        k = y < 250 ? 0.84 : 0.94,
        flip = r[0] < 760;
      CONFIG.at(ctx, 848, y, () => this.guide(ctx, 848, y, k, pose, t, flip));
      const left = Math.max(262, 848 - 620 / z); // everything is bigger on a tablet: a narrower bubble keeps the order in view
      CONFIG.at(ctx, 848, 250, () => this.bubble(ctx, left, left > 300 ? 66 : 82, 728 - left, left > 300 ? 128 : 112, 1, s.text, o));
    } else {
      // about the top half: Pip stands in front, below it
      this.guide(ctx, 176, H + V.y, 1.22 * z, pose, t, false);
      ctx.save();
      ctx.translate(322, H + V.y);
      ctx.scale(CONFIG.barZoom(), CONFIG.barZoom());
      ctx.translate(-322, -H);
      this.bubble(ctx, 322, 330, 520, 124, -1, s.text, o);
      ctx.restore();
    }
    if (r) {
      this.spot(ctx, r, t);
      if (s.tap) this.pointAt(ctx, r, t);
      if (to) {
        this.spot(ctx, to, t);
        if (!this.g.hands.length) this.pointTo(ctx, r, to, t);
        else this.g.drawHands(ctx, t, true);
      }
    }
  },
  drawTrial(ctx, t) {
    const W = CONFIG.W,
      H = CONFIG.H,
      R = this.TRIAL;
    if (this.phase === 'trial') {
      const say =
          this.tip && (this.tip.now || !this.say_ || (this.say_.pose !== 'worry' && this.say_.text))
            ? { text: this.tip.text, pose: this.tip.to ? 'drag' : 'tap' }
            : this.say_,
        near = this.tip && this.tip.at[0] > 700;
      CONFIG.at(ctx, 862, 226, () => {
        this.guide(ctx, 862, 226, 0.8, say ? say.pose : 'talk', t, !near);
        if (say && say.text) this.bubble(ctx, 480, 78, 282, 92, 1, say.text, { head: 'CHEF PIP', size: 18 });
      });
      if (this.tip) {
        const from = this.seen(this.tip.at);
        this.spot(ctx, from, t);
        if (this.tip.to) {
          const to = this.seen(this.tip.to);
          this.spot(ctx, to, t);
          this.pointTo(ctx, from, to, t);
        } else this.pointAt(ctx, from, t);
      }
      return;
    }
    ctx.fillStyle = 'rgba(45,18,2,.55)';
    CONFIG.fill(ctx);
    if (this.phase === 'count') {
      const n = Math.max(1, Math.ceil(this.count)),
        f = 1 - (n - this.count),
        k = 1 + 0.5 * f * f;
      ctx.save();
      ctx.translate(W / 2, 250);
      ctx.scale(k, k);
      Art.text(ctx, `${n}`, 0, 0, 130, '#ffe14d', 'center', 16, 900);
      ctx.restore();
      this.guide(ctx, 176, H + CONFIG.VIEW.y, 1.22, 'cheer', t);
      return;
    }
    GUI.box(ctx, 316, 130, 520, 290, 'TRIAL GAME', '#2a9cf0');
    this.guide(ctx, 176, H + CONFIG.VIEW.y, 1.22, 'cheer', t);
    GUI.wrap(ctx, "Now it's your turn! I'll point if you get stuck.", 576, 206, 21, 440, 26, '#6a3410', 'center');
    [
      ['happy', R.orders.length, 'Customers'],
      ['coin', R.target, 'Goal'],
      ['clock', UI.clock(R.time), 'Time'],
    ].forEach(([ic, v, l], i) => {
      const x = 350 + i * 154;
      GUI.card(ctx, x, 252, 144, 84);
      GUI.icon(ctx, ic, x + 34, 284, 20);
      GUI.fit(ctx, `${v}`, x + 62, 285, 28, 76, '#d8560e', 'left');
      Art.text(ctx, l, x + 72, 319, 15, '#6a3410', 'center', 0, 600);
    });
    Art.text(ctx, 'Tap to start!', 576, 378 + Math.sin(t * 5) * 2, 26, '#ffffff', 'center', 6, 900);
  },
  drawWelcome(ctx, t, TX) {
    GUI.box(ctx, 210, 130, 560, 300, 'WELCOME!', '#ff4f86');
    this.guide(ctx, 318, 428, 1.12, 'wave', t);
    Art.text(ctx, 'First time here?', 440, 204, 26, '#d8560e', 'left', 0, 900);
    GUI.wrap(ctx, "I'm Chef Pip! I'll show you how to cook, then you can play a trial game and win a gift.", 440, 268, 19, 300, 24, TX);
  },
  drawDone(ctx, t, TX) {
    const r = this.result || {},
      x = 590;
    GUI.box(ctx, 190, 96, 600, 366, r.won ? "YOU'RE READY!" : 'NICE TRY!', r.won ? '#3cb828' : '#2a9cf0');
    this.guide(ctx, 306, 460, 1.2, r.won ? 'cheer' : 'talk', t);
    for (let i = 0; i < 3; i++) GUI.icon(ctx, 'star', x + (i - 1) * 62, 170, i === 1 ? 29 : 25, i >= r.stars);
    Art.text(
      ctx,
      `You served ${r.served} of ${this.TRIAL.orders.length} and earned ${CONFIG.CURRENCY}${r.earned}`,
      x,
      216,
      19,
      '#d8560e',
      'center',
      0,
      900,
    );
    GUI.wrap(
      ctx,
      r.won
        ? 'Great cooking! From level 2 a seagull may steal your food. Tap it to scare it off!'
        : `The goal was ${CONFIG.CURRENCY}${this.TRIAL.target}. Try again, or start with level 1. You'll get faster!`,
      x,
      258,
      17.5,
      340,
      22,
      TX,
      'center',
    );
    if (this.gift) {
      GUI.icon(ctx, 'coin', 474, 306, 18);
      Art.text(ctx, `+${this.gift}`, 500, 307, 29, '#ffffff', 'left', 6, 900);
      Art.text(ctx, 'for your first upgrade', 566, 309, 15, '#8a5a2a', 'left', 0, 600);
    }
  },
};
