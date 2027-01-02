/* =====================================================================
   GAME – one level: timer, customers, plates, economy, combo, heat/fever.
   Screens and buttons live in ui.js; this file is pure gameplay.
   ===================================================================== */
class Game {
  constructor(level) {
    this.level = level;
    CONFIG.useShop(Save.data.shop); // rebuild the kitchen (it depends on difficulty)
    this.diff = CONFIG.diff();
    this.time = this.diff.time;
    this.target = Math.round((CONFIG.targetFor(level) * this.diff.target * this.time) / 60); // longer shifts, bigger goal
    this.ratings = []; // one 1–5 star review per customer
    this.reviews = []; // what they said (js/reviews.js)
    this.rep0 = Reviews.rep();
    this.told = [Reviews.tier().name]; // the restaurant's reputation before this shift
    this.challenge = null;
    this.criticT = 0;
    this.fevers = 0;
    this.bestMult = 1; // js/shift.js
    this.twist = '';
    this.twistName = '';
    this.twistPrize = 0;
    this.twistWon = false; // today's special (js/daily.js)
    this.goldT = 0; // seconds of 3x money left
    this.perks = [];
    this.perksUsed = false; // boosts from the SHOP (js/boosts.js)
    this.earned = 0;
    this.boost = 0; // how much of that came from the difficulty's money boost
    this.combo = 0;
    this.comboT = 0;
    this.heat = 0;
    this.fever = 0;
    this.rudeT = -1;
    this.kicked = 0;
    this.dodged = 0; // rude customers (js/talk.js)
    this.hands = []; // what the player is dragging: one per finger
    this.trips = []; // what the auto server is carrying: { load: hand, aim: target, t: 0..1 }
    this.serverT = 0; // seconds until its next trip
    this.chefT = 0; // seconds until the auto cook puts the next thing on
    this.crumbs = 0;
    this.served = 0;
    this.lost = 0;
    this.burnt = 0;
    this.wasted = 0; // wasted = ruined in the warmer
    this.menu = CONFIG.menuFor(level);
    this.stations = CONFIG.STATIONS.map(makeStation);
    // A station only works once its food is on this level's menu (bun crate follows burgers).
    for (const s of this.stations) {
      const food = s.def.kind === 'cook' ? s.def.produces : s.def.gives === 'bun' ? 'burger' : null;
      s.active = !food || this.menu.includes(food === 'patty' ? 'burger' : food);
    }
    const n = CONFIG.BASE_PLATES + Save.upg('plates');
    const pw = (CONFIG.PLATE_AREA_W - 8) / n;
    this.plates = Array.from({ length: n }, (_, i) => new Plate(CONFIG.PLATE_X + 8 + pw * (i + 0.5), CONFIG.PLATE_Y, Math.min(58, pw / 2)));
    this.racks = Object.values(CONFIG.RACKS).map(def => new Rack(def));
    this.warmer = new Warmer(CONFIG.PLATE_X + 306);
    this.customers = [];
    this.spawnT = 0.6;
    this.introT = CONFIG.INTRO; // "Level N" banner before the clock starts
    this.over = false;
    this.rush = false;
    this.night = 0; // Neon Rush (js/neon.js)
    this.gull = null;
    this.stolen = 0;
    const [ga, gb] = CONFIG.GULL.first;
    this.gullT = ga + Math.random() * (gb - ga);
    this.slotX = CONFIG.CUSTOMER_X[this.diff.customers];
    FX.reset();
  }

  /* ---------------- main update ---------------- */
  update(dt) {
    FX.update(dt);
    if (this.introT <= 0 && !this.over) {
      Secrets.update(dt, this);
      Eggs.update(dt, this);
    }
    this.stations.forEach(s => s.update(this.twist === 'turbo' ? dt * 1.7 : dt, this));
    this.plates.forEach(p => p.update(dt));
    this.racks.forEach(r => r.update(dt));
    this.warmer.update(dt, this);
    this.tickHands(dt);
    this.tickServer(dt);
    this.tickChef(dt);
    if (this.introT > 0) {
      this.introT -= dt;
      return;
    }
    if (this.over) return;

    if (this.time <= 6 && Math.ceil(this.time) !== Math.ceil(this.time - dt) && this.time > dt) Sfx.play('tick', this.time < 3 ? 1.25 : 1); // the last seconds tick away
    this.time -= dt;
    this.goldT = Math.max(0, this.goldT - dt);
    if (!Secrets.on('combo')) this.comboT = Math.max(0, this.comboT - dt);
    if (this.comboT === 0) this.combo = 0;
    if (Secrets.on('fever')) this.fever = this.feverTime;
    if (this.fever > 0) {
      this.fever -= dt;
      this.heat = 100 * Math.max(0, this.fever / this.feverTime);
      if (Math.random() < dt * 10) FX.puff(Math.random() * CONFIG.W, CONFIG.H, CONFIG.COLORS.pink + '88', 1, 6, 220);
    }

    if (!this.rush && (this.time <= CONFIG.RUSH.time || this.twist === 'night' || Secrets.on('night'))) {
      this.rush = true;
      Sfx.play('whoosh');
      FX.flash = 0.45;
      FX.flashColor = Neon.B;
      FX.float('NEON RUSH!', CONFIG.W / 2, 215, Neon.P, 56, 2);
      FX.float(`EVERYONE PAYS ${Math.round((CONFIG.RUSH.pay - 1) * 100)}% MORE`, CONFIG.W / 2, 262, '#ffffff', 24, 2);
    }
    if (this.rush) this.night = Math.min(1, this.night + dt / 1.2);
    // the seagull comes when there is something to steal (and no sailor about)
    if (this.gull) {
      this.gull.update(dt, this);
      if (this.gull.gone) this.gull = null;
    } else if (!Secrets.on('nogull') && (this.level >= CONFIG.GULL.fromLevel || this.twist === 'gulls') && (this.gullT -= dt) <= 0) {
      const party = this.twist === 'gulls',
        p = pick(party ? this.plates : this.plates.filter(Gull.food)); // at the party they even land on empty plates
      if (!p || this.time < 6 || (!party && this.customers.some(c => c.reg.gull && c.state !== 'leaving'))) this.gullT = 2;
      else {
        this.gull = new Gull(p);
        Sfx.play('gull');
        const [a, b] = CONFIG.GULL.every;
        this.gullT = (a + Math.random() * (b - a)) * (party ? 0.15 : 1);
      }
    }

    // spawn customers into free counter slots
    this.spawnT -= dt;
    const used = new Set(this.customers.filter(c => c.state !== 'leaving').map(c => c.slot));
    if (this.spawnT <= 0 && used.size < this.slotX.length && this.time > 4) {
      const free = this.slotX.map((_, i) => i).filter(i => !used.has(i) && !this.customers.some(c => c.slot === i));
      if (free.length) {
        const slot = free[Math.floor(Math.random() * free.length)];
        this.customers.push(
          new Customer(
            slot,
            this.slotX[slot],
            this.makeOrder(),
            CONFIG.patienceFor(this.level) *
              Daily.patience(this) *
              this.diff.patience *
              CONFIG.UPGRADES.patience.mult[Save.upg('patience')] *
              (this.perks.includes('calm') ? Boosts.item('calm').patience : 1),
          ),
        );
        Sfx.play('door', 0.94 + Math.random() * 0.12);
        Shift.arrive(this, this.customers[this.customers.length - 1]);
        Talk.arrive(this, this.customers[this.customers.length - 1]);
        const [a, b] = CONFIG.SPAWN_DELAY;
        this.spawnT = (a + Math.random() * (b - a)) * Reviews.tier().spawn * (Secrets.on('crowd') ? 0.2 : 1); // a good name brings people in faster
      }
    }
    Shift.check(this);
    Missions.check(this);
    this.customers.forEach(c => c.update(dt, this));
    this.customers = this.customers.filter(c => !c.gone);

    if (this.time <= 0) {
      this.time = 0;
      this.over = true;
    }
  }

  makeOrder() {
    const menu = this.menu;
    const n = Secrets.on('small') ? 1 : this.twist === 'feast' ? 3 : 1 + Math.floor(Math.random() * CONFIG.maxItemsFor(this.level));
    const custom = CONFIG.customOrders(),
      pick = a => a[Math.floor(Math.random() * a.length)];
    return Array.from({ length: n }, () => {
      const id = Math.random() < (this.twist === 'dry' ? 1 : (CONFIG.shop().foodShare ?? 0.66)) ? menu[0] : 'soda';
      if (!custom) return id;
      // Normal and Hard: food lists its toppings, drinks a flavour
      if (id === CONFIG.shop().main && CONFIG.TOPPINGS.length) {
        let tops = CONFIG.TOPPINGS.filter(() => Math.random() < 0.5);
        if (!tops.length) tops = [pick(CONFIG.TOPPINGS)];
        return { id, tops };
      }
      if (id === 'soda') return { id, flavor: pick(CONFIG.flavorList()) };
      return id;
    });
  }

  /* ---------------- player actions ----------------
     Tap: start cooking, flip, stir, pour, reheat, clear burnt food, shoo the seagull.
     Drag and drop: everything that has to go somewhere. A "hand" is one thing being dragged:
     { id: finger, from: 'slot' | 'plate' | 'rack' | 'warmer' | 'bin', box, i: where it lies, item, opts,
       x, y: the finger, hx, hy: its home, sx, sy: where it was picked up, far: how far it was dragged, back: 0..1 while it flies home }
     The food stays where it was (marked grab, so it is not drawn there) until it is dropped somewhere good. */
  tap(x, y, id = 0) {
    if (this.gull && this.gull.hit(x, y)) {
      this.gull.shoo(this);
      return;
    }
    if (Talk.tap(this, x, y) || Secrets.tapThing(this, x, y) || Eggs.tap(this, x, y)) return;
    for (const o of this.hands) if (o.id === id) o.back = o.back || 0.01; // this finger's last thing can't still be in it
    for (const o of this.hands) if (o.back && o.from !== 'bin' && !this.gone(o)) this.held(o).grab = false; // still flying home: it can be picked up again at once
    this.hands = this.hands.filter(o => !o.back);
    const h = this.grabAt(x, y);
    if (h) {
      h.id = id;
      h.sx = h.x = x;
      h.sy = h.y = y;
      if (h.from !== 'bin') this.held(h).grab = true;
      this.hands.push(h);
      Sfx.play('tap');
      return;
    }
    for (const s of this.stations) {
      const d = s.def;
      if (!s.active && x > d.x && x < d.x + d.w && y > d.y && y < d.y + d.h) {
        this.nope(s);
        return;
      }
      if (s.active && s.tap(x, y, this)) return;
    }
  }
  hand(from, box, i, item, opts, hx, hy) {
    return { id: 0, from, box, i, item, opts, hx, hy, sx: hx, sy: hy, x: hx, y: hy, far: 0, back: 0 };
  }
  /* What can be picked up at this point? */
  grabAt(x, y) {
    for (const r of this.racks) {
      const i = r.spotAt(x, y);
      if (i >= 0 && !r.cups[i].grab) return this.hand('rack', r, i, r.item, r.cups[i], r.spots[i].x, r.spots[i].y);
    }
    const W = this.warmer,
      k = W.spotAt(x, y);
    if (k >= 0 && !W.items[k].grab && W.items[k].state !== 'reheating')
      return this.hand('warmer', W, k, W.items[k].item, W.items[k].opts, W.spots[k].x, W.spots[k].y);
    for (const p of this.plates) if (p.dish && !p.dish.grab && p.hit(x, y)) return this.hand('plate', p, 0, p.dish.id, p.dish, p.x, p.y);
    for (const s of this.stations) {
      if (!s.active) continue;
      if (s.def.kind === 'cook') {
        const q = s.nearest(x, y);
        if (q && q.state === 'done' && !q.grab)
          return this.hand('slot', q, 0, s.def.produces, { flavor: q.flavor, crispy: q.crispy }, q.x, q.y);
      }
      if (s.def.kind === 'source') {
        const b = s.binAt(x, y);
        if (b) return this.hand('bin', s, 0, b.id, {}, b.x + b.w / 2, b.y + b.h / 2);
      }
    }
    return null;
  }
  /* The thing itself, where it still lies. null = gone (a seagull, the auto-bin). */
  held(h) {
    if (h.from === 'plate') return h.box.dish;
    if (h.from === 'rack') return h.box.cups[h.i];
    if (h.from === 'warmer') return h.box.items[h.i];
    return h.box;
  }
  gone(h) {
    if (h.from === 'bin') return false;
    const q = this.held(h);
    return !q || !q.grab || (h.from === 'slot' && q.state !== 'done');
  }
  /* How the customer sees it: toppings, flavour, from the warmer or fresh. */
  spec(h) {
    if (h.from === 'plate' || h.from === 'rack') return h.opts;
    const tops = CONFIG.customOrders() && h.item === CONFIG.shop().main ? [] : undefined;
    if (h.from === 'warmer') return { ...h.opts, tops, age: 0, kept: true, again: !!h.box.items[h.i].reheated };
    return { ...h.opts, tops, age: 0, kept: false, again: false };
  }
  /* Every place where this may be dropped right now: { kind, at, r: [x, y, w, h] } */
  targets(h) {
    const out = [],
      top = CONFIG.TOPPINGS.includes(h.item),
      part = top || h.item === 'bun',
      state = h.from === 'warmer' ? h.box.items[h.i].state : 'hot',
      add = (kind, at, r) => {
        out.push({ kind, at, r });
      };
    if (state === 'hot') {
      if (!part && h.item !== 'patty' && !(h.from === 'plate' && !h.box.ready)) {
        const spec = this.spec(h);
        for (const c of this.customers) if (c.wants(h.item, spec)) add('customer', c, this.custRect(c));
      }
      if (h.from !== 'plate' && h.item !== 'soda')
        for (const p of this.plates) if (p.takes(h.item)) add('plate', p, [p.x - p.halfW + 3, p.y - 44, p.halfW * 2 - 6, 88]);
    }
    if (h.from === 'slot') {
      const rack = this.racks.find(r => r.item === h.item);
      if (rack) {
        if (rack.cups.includes(null)) add('rack', rack, [rack.x, rack.y, rack.w, rack.h]);
      } else if (this.warmer.items.includes(null))
        add('warmer', this.warmer, [this.warmer.x, this.warmer.y - 20, this.warmer.w, this.warmer.h + 20]);
    }
    if (!part) {
      const T = this.stations.find(s => s.def.kind === 'trash');
      add('trash', T, [T.def.x, T.def.y, T.def.w, T.def.h]);
    }
    return out;
  }
  custRect(c) {
    const w = 128 * CONFIG.folkZoom();
    return [c.x - w / 2, 58, w, 194];
  }
  /* The target under this point, with some room for thick fingers. */
  targetAt(h, x, y) {
    let best = null,
      near = 1e9;
    for (const q of this.targets(h)) {
      const [a, b, w, k] = q.r,
        m = 16;
      if (x < a - m || x > a + w + m || y < b - m || y > b + k + m) continue;
      const d = Math.hypot(x - a - w / 2, y - b - k / 2) / (w + k);
      if (d < near) {
        near = d;
        best = q;
      }
    }
    return best;
  }
  moveHand(x, y, id = 0) {
    const h = this.hands.find(q => q.id === id && !q.back);
    if (!h) return;
    h.x = x;
    h.y = y;
    h.far = Math.max(h.far, Math.hypot(x - h.sx, y - h.sy));
  }
  /* The finger lets go. x = null: the touch was taken away, everything stays as it was. */
  letGo(x, y, id = 0) {
    const h = this.hands.find(q => q.id === id && !q.back);
    if (!h) return;
    if (x === null || this.gone(h)) {
      h.back = 0.01;
      return;
    }
    this.moveHand(x, y, id);
    const tapped = h.far < 16,
      q = tapped ? null : this.targetAt(h, x, y);
    if (q) {
      this.hands = this.hands.filter(o => o !== h);
      this.drop(h, q);
      return;
    }
    h.back = 0.01;
    if (h.from === 'warmer' && tapped && h.box.items[h.i].state === 'cold') {
      h.box.reheat(h.i);
      Sfx.play(CONFIG.coldBox() ? 'cold' : 'sizzle');
      return;
    }
    Sfx.play('nope');
    const word = this.whyNot(h, x, y);
    if (word) FX.float(word, Math.max(110, Math.min(CONFIG.W - 110, x)), y < 262 ? 212 : y - 40, '#ff5a4a', 20);
  }
  whyNot(h, x, y) {
    if (h.far < 16) return 'DRAG IT!';
    const c = this.customers.find(q => q.state === 'waiting' && Math.abs(x - q.x) < 80 && y < 262),
      state = h.from === 'warmer' ? h.box.items[h.i].state : 'hot';
    if (state === 'ruined') return 'THROW IT AWAY!';
    if (state === 'cold') return `${CONFIG.reheatWord()} IT FIRST!`;
    if (h.item === 'patty') return 'NEEDS A BUN!';
    if (!c) return '';
    c.no = 0.7;
    c.wordT = 0; // they shake their head
    if (CONFIG.TOPPINGS.includes(h.item) || h.item === 'bun') return 'PUT IT ON A PLATE!';
    if (h.item === 'soda' && c.order.some(o => !o.done && o.id === 'soda')) return 'WRONG DRINK!';
    return c.order.some(o => !o.done && o.id === h.item && o.tops) ? 'CHECK THE TOPPINGS!' : 'NOT MY ORDER!';
  }
  /* Dropped on a good place: move it there. */
  drop(h, q) {
    const spec = this.spec(h);
    if (q.kind === 'plate') {
      q.at.accept(h.item, spec);
      Sfx.play(CONFIG.TOPPINGS.includes(h.item) ? 'squish' : 'place');
    }
    if (q.kind === 'rack') {
      q.at.accept(h.opts);
      Sfx.play('place');
    }
    if (q.kind === 'warmer') {
      q.at.add(h.item, h.opts);
      Sfx.play('place');
    }
    if (q.kind === 'trash') this.trashFly(q.at.def.x + q.at.def.w / 2, q.at.def.y + 40);
    if (h.from === 'slot') h.box.empty();
    if (h.from === 'plate') h.box.dish = null;
    if (h.from === 'rack') h.box.cups[h.i] = null;
    if (h.from === 'warmer') h.box.items[h.i] = null;
    if (q.kind === 'customer') {
      q.at.give(h.item, spec);
      Sfx.play('place');
      if (q.at.complete) this.pay(q.at, !!h.opts.crispy);
    }
  }
  tickHands(dt) {
    const T = this.stations.find(s => s.def.kind === 'trash');
    for (const h of this.hands) {
      if (h.back) h.back += dt * 6;
      else if (h.from !== 'bin' && h.x > T.def.x && h.x < T.def.x + T.def.w && h.y > T.def.y && h.y < T.def.y + T.def.h) T.lid = 1; // the bin opens
      if (h.back >= 1 && !this.gone(h) && h.from !== 'bin') this.held(h).grab = false;
    }
    this.hands = this.hands.filter(h => h.back < 1 && !this.gone(h));
  }
  /* Pause, end of the shift: everything goes back at once. */
  dropAll() {
    for (const h of this.hands) if (h.from !== 'bin' && !this.gone(h)) this.held(h).grab = false;
    this.hands = [];
    this.trips = [];
  }

  /* ---------------- the auto cook ----------------
     The upgrade puts something on now and then, turns or stirs what it put on, and saves it before it is ruined.
     The cheat does that for everything at once, cooks fast and puts the food on the plates. It only cooks what is wanted. */
  tickChef(dt) {
    const fast = Secrets.on('chef'),
      lvl = Save.upg('chef');
    if (Save.locked || this.over || this.introT > 0 || (!fast && !lvl)) return;
    const every = fast ? 0.1 : CONFIG.UPGRADES.chef.every[lvl];
    this.chefT = Math.min(this.chefT, every) - dt;
    let empty = null,
      food = false; // food goes before drinks
    for (const s of this.stations) {
      if (!s.active || s.def.kind !== 'cook') continue;
      for (const q of s.slots) {
        if (q.grab) continue;
        if (fast || q.byChef) {
          if (q.stirShown || q.shakeShown) q.tap(this);
          else if (q.state === 'flip' && (fast || q.flipT < s.def.flipWindow - 1)) q.tap(this);
          else if (fast && q.state === 'burnt') q.tap(this);
          else if (q.state === 'done' && s.def.id !== 'drinks' && (fast || q.warn)) {
            if (this.deliverToPlate(s.def.produces, { flavor: q.flavor, crispy: q.crispy })) q.empty();
          }
        }
        const eats = s.def.id !== 'drinks';
        if (q.state === 'empty' && (!empty || (eats && !food)) && this.wanted(s.def.produces, q.flavor) > 0) {
          empty = q;
          food = eats;
        }
      }
    }
    if (this.chefT > 0 || !empty) return;
    this.chefT = every;
    empty.start(true);
  }
  /* How many more of this the waiting customers need than there are ready or cooking. */
  wanted(item, flavor) {
    const id = item === 'patty' ? 'burger' : item,
      alike = o => !flavor || !o || !o.flavor || o.flavor === flavor;
    let n = 0;
    for (const c of this.customers)
      if (c.state === 'waiting' || c.state === 'walkin') for (const o of c.order) if (o.id === id && !o.done && alike(o)) n++;
    for (const s of this.stations)
      if (s.active && s.def.kind === 'cook' && s.def.produces === item)
        for (const q of s.slots) if (q.state !== 'empty' && q.state !== 'burnt' && (!flavor || q.flavor === flavor)) n--;
    for (const p of this.plates) if (p.ready && p.dish.id === id) n--;
    for (const r of this.racks) if (r.item === item) for (const c of r.cups) if (c && alike(c)) n--;
    for (const e of this.warmer.items) if (e && e.item === item && e.state !== 'ruined') n--;
    return n;
  }

  /* ---------------- the auto server ----------------
     The upgrade carries finished food to a customer now and then. The cheat is very fast, does several things at once,
     and also puts the food on plates and adds the toppings. It uses the same hands and targets as the player. */
  tickServer(dt) {
    const fast = Secrets.on('server'),
      lvl = Save.upg('server');
    for (const s of this.trips) {
      if (!this.hands.includes(s.load) || s.load.back) {
        s.t = 9;
        continue;
      } // the food is gone, or the player was quicker
      s.t += dt / (fast ? 0.16 : 1.1);
      const [x, y, w, k] = s.aim.r,
        e = Math.min(1, s.t),
        p = e * e * (3 - 2 * e);
      s.load.x = s.load.hx + (x + w / 2 - s.load.hx) * p;
      s.load.y = s.load.hy + (y + k / 2 - s.load.hy) * p;
      if (s.t < 1) continue;
      s.t = 9;
      const q = this.targets(s.load).find(o => o.kind === s.aim.kind && o.at === s.aim.at);
      if (q) {
        this.hands = this.hands.filter(o => o !== s.load);
        this.drop(s.load, q);
      } else s.load.back = 0.01; // not wanted any more: back home
    }
    this.trips = this.trips.filter(s => s.t < 9);
    if (Save.locked || this.over || this.introT > 0 || (!fast && !lvl)) return;
    this.serverT = Math.min(this.serverT, fast ? 0.05 : CONFIG.UPGRADES.server.every[lvl]) - dt;
    if (this.serverT > 0 || this.trips.length >= (fast ? 6 : 1)) return;
    const job = this.serverJob(fast);
    if (!job) return; // nothing to do: it looks again next moment
    this.serverT = fast ? 0.05 : CONFIG.UPGRADES.server.every[lvl];
    job.load.id = -1;
    if (job.load.from !== 'bin') this.held(job.load).grab = true;
    this.hands.push(job.load);
    this.trips.push({ load: job.load, aim: job.aim, t: 0 });
  }
  /* everything that is ready to be carried */
  serverFood() {
    const out = [];
    for (const p of this.plates) if (p.ready && !p.dish.grab) out.push(this.hand('plate', p, 0, p.dish.id, p.dish, p.x, p.y));
    for (const r of this.racks)
      r.cups.forEach((c, i) => {
        if (c && !c.grab) out.push(this.hand('rack', r, i, r.item, c, r.spots[i].x, r.spots[i].y));
      });
    const W = this.warmer;
    W.items.forEach((e, i) => {
      if (e && !e.grab && e.state === 'hot') out.push(this.hand('warmer', W, i, e.item, e.opts, W.spots[i].x, W.spots[i].y));
    });
    for (const s of this.stations)
      if (s.active && s.def.kind === 'cook')
        for (const q of s.slots)
          if (q.state === 'done' && !q.grab)
            out.push(this.hand('slot', q, 0, s.def.produces, { flavor: q.flavor, crispy: q.crispy }, q.x, q.y));
    return out;
  }
  serverJob(fast) {
    const food = this.serverFood(),
      busy = at => this.trips.some(s => s.aim.at === at),
      people = this.customers.filter(c => c.state === 'waiting').sort((a, b) => a.frac - b.frac); // whoever has waited longest goes first
    for (const c of people) {
      if (busy(c)) continue;
      for (const h of food) {
        const q = this.targets(h).find(o => o.kind === 'customer' && o.at === c);
        if (q) return { load: h, aim: q };
      }
    }
    if (!fast) return null;
    const main = CONFIG.shop().main,
      onto = (h, p) => {
        const q = h && this.targets(h).find(o => o.kind === 'plate' && o.at === p);
        return q ? { load: h, aim: q } : null;
      },
      orders = [];
    for (const c of people) for (const o of c.order) if (!o.done && o.id === main) orders.push(o);
    // finish what is on the plates; each plate works on its own order
    for (const p of this.plates) {
      const d = p.dish;
      if (!d || d.id !== main) continue;
      const i = orders.findIndex(o => !d.tops || (o.tops && d.tops.every(k => o.tops.includes(k))));
      if (i < 0) continue;
      const o = orders[i];
      orders.splice(i, 1);
      if (d.grab || busy(p)) continue;
      let h = null;
      if (!p.ready) h = food.find(f => f.item === 'patty');
      else if (d.tops) h = this.serverBin(o.tops.find(k => !d.tops.includes(k)));
      const job = onto(h, p);
      if (job) return job;
    }
    // somebody still wants one: start it on an empty plate
    const empty = this.plates.find(p => !p.dish && !busy(p));
    if (!empty || this.plates.filter(p => !p.dish && busy(p)).length >= orders.length) return null;
    if (main !== 'burger')
      return onto(
        food.find(f => f.item === main && f.from !== 'plate'),
        empty,
      );
    return food.some(f => f.item === 'patty') ? onto(this.serverBin('bun'), empty) : null;
  }
  /* a hand with something from the topping bar or the bun crate */
  serverBin(id) {
    if (!id) return null;
    for (const s of this.stations) {
      if (!s.active || s.def.kind !== 'source') continue;
      const d = s.def,
        b = s.bins.find(k => k.id === id) || (d.gives === id ? s.binAt(d.x + 20, d.y + 40) : null);
      if (b) return this.hand('bin', s, 0, b.id, {}, b.x + b.w / 2, b.y + b.h / 2);
    }
    return null;
  }
  drawHands(ctx, t, plain = false) {
    if (!plain)
      for (const h of this.hands) {
        if (h.back || h.far < 6 || this.gone(h)) continue;
        const on = this.targetAt(h, h.x, h.y);
        for (const q of this.targets(h)) {
          // everywhere it fits lights up
          const hit = on && on.at === q.at,
            p = hit ? 4 : 1.5 * Math.sin(t * 7),
            [x, y, w, k] = CONFIG.liftRect(q.r),
            col = q.kind === 'trash' ? '#ff6a5a' : '#5dff6a';
          ctx.save();
          Art.rr(ctx, x - p, y - p, w + p * 2, k + p * 2, 16);
          ctx.globalAlpha = hit ? 0.24 : 0.12;
          ctx.fillStyle = col;
          ctx.fill();
          ctx.globalAlpha = hit ? 1 : 0.75;
          ctx.lineWidth = hit ? 8 : 5;
          ctx.strokeStyle = 'rgba(60,25,5,.55)';
          ctx.stroke();
          ctx.lineWidth = hit ? 5 : 3;
          ctx.strokeStyle = col;
          ctx.stroke();
          ctx.restore();
        }
      }
    for (const h of this.hands) {
      if (this.gone(h)) continue;
      const k = h.back ? h.back * h.back : 0,
        x = h.x + (h.hx - h.x) * k,
        y = h.y - 18 * (1 - k) + (h.hy - h.y) * k; // a little above the finger, so you can see it
      CONFIG.at(ctx, x, y, () => {
        if (CONFIG.TOPPINGS.includes(h.item)) Art.topping(ctx, h.item, x, y, 1.7);
        else if (h.item === 'soda') Art.food(ctx, 'soda', x, y - 12, 0.8, { flavor: h.opts.flavor });
        else if (h.from === 'plate')
          Art.food(ctx, h.item, x, y, 0.9, {
            patty: h.item === 'burger' ? h.opts.patty : undefined,
            crispy: h.opts.crispy,
            tops: h.opts.tops,
          });
        else
          Art.food(ctx, h.item, x, y, 0.9, {
            tops: CONFIG.customOrders() ? [] : undefined,
            cook: 1,
            burnt: h.from === 'warmer' && h.box.items[h.i].state === 'ruined',
          });
      });
    }
  }

  /* The pizza peel upgrade puts cooked food on the first free plate (or under the warmer) by itself. */
  deliverToPlate(item, opts) {
    for (const p of this.plates)
      if (p.accept(item, opts)) {
        Sfx.play('place');
        return true;
      }
    if (this.warmer.items.includes(null)) {
      this.warmer.add(item, opts);
      Sfx.play('place');
      FX.float(
        CONFIG.coldBox() ? 'KEPT COLD' : 'KEPT WARM',
        this.warmer.x + 70,
        this.warmer.y + 20,
        CONFIG.coldBox() ? '#2aa8f0' : '#ff9a1a',
        18,
      );
      return true;
    } // plates full
    return false;
  }

  pay(c, crispy) {
    if (c.rude && !c.gone_) {
      Talk.refuse(this, c);
      return;
    }
    const C = CONFIG.COLORS,
      valueUp = Save.upg('value');
    let base = c.order.reduce((s, o) => s + CONFIG.FOODS[o.id].value + valueUp + (o.tops ? o.tops.length : 0), 0); // +1 per topping
    if (crispy) base += 1;
    const r = c.reg,
      quick = c.frac > 0.6;
    let tip = Math.round(c.frac * 4) + (c.frac > 0.3 ? Save.upg('tips') : 0) + c.hearts; // 1 more per heart
    tip *= (r.tip || 1) * ((quick && r.fast) || 1);
    if (this.twist === 'rich') tip *= 4;
    tip = c.rude ? Talk.FEE : Math.round(tip * Reviews.tier().tips); // rude ones pay for the trouble; the restaurant's reputation
    if (!c.rude) {
      const said = Secrets.on('reviews')
        ? Reviews.judge(1, c.food === null ? null : 0.5, true, false)
        : Reviews.judge(
            c.frac,
            c.food,
            this.combo > 0,
            this.stations.some(s => s.slots && s.slots.some(k => k.state === 'burnt')),
          );
      Reviews.add(this, c, c.critic ? Shift.judge(c, said.kind) : said);
    }
    if (this.fever > 0) tip *= 2; // Fever = Double Tips
    if (Secrets.on('tips')) tip *= 3;
    if (this.comboT > 0) this.combo++;
    else this.combo = 0;
    if (r.combo) this.combo += r.combo;
    this.comboT = CONFIG.COMBO_WINDOW;
    if (this.combo >= Secrets.COMBO) Secrets.clue('JACKPOT');
    Boosts.use(this);
    const mult = Math.min(this.comboMax, 1 + this.combo * this.comboStep);
    this.bestMult = Math.max(this.bestMult, mult);
    const plain =
      (base + tip) *
      mult *
      (r.pay || 1) *
      (this.rush ? CONFIG.RUSH.pay * (r.night || 1) : 1) *
      Boosts.pay(this) *
      Missions.pay() *
      CONFIG.EARN *
      CONFIG.UPGRADES.pay.mult[Save.upg('pay')] *
      Styles.pay();
    const exact = plain * CONFIG.diff().pay + this.crumbs,
      total = Math.round(exact);
    this.crumbs = exact - total; // Medium and Hard pay a bit more; what is rounded off counts for the next order
    this.boost += total - Math.round(plain);
    const gift = c.critic || c.rude ? 0 : Regulars.visit(c.who);
    if (gift) {
      Save.data.coins += gift;
      Secrets.clue('CHILLOUT');
    }
    this.earned += total;
    Save.data.coins += total;
    Save.write();
    this.served++;
    Awards.add('served');
    Awards.add('earned', total);
    Missions.served(c);
    Awards.check(this);
    c.leave(true);
    Sfx.play('serve', 1 + 0.05 * Math.min(8, this.combo));
    setTimeout(() => Sfx.play('coin'), 150);
    FX.float(`+${CONFIG.CURRENCY}${GUI.num(total)}`, c.x, 312, C.yellow, 38);
    if (tip > 0)
      FX.float(
        `${c.rude ? 'extra' : 'tip'} ${CONFIG.CURRENCY}${GUI.num(Math.max(1, Math.round(tip * CONFIG.EARN)))}${this.fever > 0 ? ' x2' : ''}`,
        c.x,
        341,
        C.green,
        22,
      );
    if (this.combo > 0) FX.float(`COMBO x${mult.toFixed(2).replace(/0$/, '')}`, CONFIG.W / 2, 372, C.pink, 32);
    FX.coins(c.x, 200, 80, 27, Boosts.pay(this) >= 2 ? 14 : 6);
    if (gift) {
      // a new heart
      Sfx.play('win');
      FX.float(`${r.name} gives you ${CONFIG.CURRENCY}${gift}!`, CONFIG.W / 2, 300, '#ffd23f', 30, 2.2);
      FX.float(
        Regulars.hearts(c.who) === 3
          ? `Best friends with ${r.name}!`
          : c.food === null
            ? `${r.name} likes it here!`
            : `${r.name} likes your food!`,
        CONFIG.W / 2,
        334,
        '#ff8ac0',
        24,
        2.2,
      );
    }
    // heat gauge
    if (this.fever <= 0) {
      this.heat += (CONFIG.HEAT_PER_SERVE + (c.frac > 0.5 ? CONFIG.HEAT_FAST_BONUS : 0)) * (r.heat || 1);
      if (this.heat >= 100) {
        this.heat = 100;
        this.fever = this.feverTime;
        this.fevers++;
        Awards.add('fevers');
        Sfx.play('fever');
        FX.float('FEVER! DOUBLE TIPS', CONFIG.W / 2, 200, C.pink, 38);
        FX.flash = 0.4;
        FX.flashColor = C.pink;
      }
    }
  }

  /* the sun sinks through the second half of the day: 0 = daylight, 1 = sunset */
  get dusk() {
    return Math.max(0, Math.min(1, (1 - this.time / this.diff.time - 0.4) / Math.max(0.1, 0.55 - CONFIG.RUSH.time / this.diff.time)));
  }
  get comboStep() {
    return CONFIG.COMBO_STEP * (1 + 0.5 * Save.upg('combo'));
  } // Taco special: Fiesta combo
  get comboMax() {
    return CONFIG.COMBO_MAX + 0.3 * Save.upg('combo');
  }
  get feverTime() {
    return CONFIG.FEVER_TIME + 4 * Save.upg('fever');
  }
  /* Average customer review, 0 if nobody came. */
  get rating() {
    return this.ratings.length ? this.ratings.reduce((a, b) => a + b, 0) / this.ratings.length : 0;
  }

  onBurn() {
    this.burnt++;
    this.combo = 0;
    this.comboT = 0;
    if (this.fever <= 0) this.heat = Math.max(0, this.heat - CONFIG.HEAT_BURN_PENALTY);
  }
  onBoilOver() {
    if (this.fever <= 0) this.heat = Math.max(0, this.heat - 10);
  }
  onCustomerLeft(c) {
    this.lost++;
    Reviews.add(this, c, { stars: 1, kind: 'left' });
    this.combo = 0;
    this.comboT = 0;
    Sfx.play('angry');
    if (this.fever <= 0) this.heat = Math.max(0, this.heat - CONFIG.HEAT_LEAVE_PENALTY);
  }
  nope(thing) {
    Sfx.play('nope');
    if (thing instanceof Plate) thing.wiggle = 1;
  }
  trashFly(x, y) {
    const tr = this.stations.find(s => s.def.kind === 'trash');
    FX.puff(x, y, '#555', 4, 10, 30);
    tr.lid = 1;
    Sfx.play('trash');
  }

  /* ---------------- drawing ---------------- */
  draw(ctx, t) {
    const C = CONFIG.COLORS,
      W = CONFIG.W,
      H = CONFIG.H;
    Art.beach(ctx, t, 258, this.fever > 0);
    const tint = CONFIG.shop().tint;
    if (tint && !(Art.img && Art.img('beach'))) {
      ctx.fillStyle = tint;
      ctx.fillRect(0, 0, W, 258);
    }
    const night = this.night,
      dusk = this.dusk;
    Neon.sky(ctx, t, dusk, night);
    Eggs.drawBack(ctx, t, this);
    Secrets.drawThing(ctx, 'bottle');
    Boosts.drawRain(ctx, t, this);
    const hang = CONFIG.barEnd() - CONFIG.BAR + CONFIG.VIEW.y * 0.09; // what hangs from the bar moves along with it
    ctx.save();
    ctx.translate(0, hang);
    Shift.decor(ctx, t, night);
    ctx.restore();
    this.customers.forEach(c => CONFIG.at(ctx, c.x, CONFIG.DESK, () => c.draw(ctx, t)));
    CONFIG.desk(ctx, () => this.drawKitchen(ctx, t));
    this.customers.forEach(c => CONFIG.at(ctx, c.x, CONFIG.DESK, () => c.drawName(ctx)));
    CONFIG.desk(ctx, () => {
      Shift.flies(ctx, t);
      Art.lighting(ctx, this.fever > 0);
      Neon.sunset(ctx, dusk * (1 - night));
      Neon.glow(ctx, t, night);
    });
    ctx.save();
    ctx.translate(0, hang);
    Neon.bulbs(ctx, t, night);
    ctx.restore();
    Secrets.drawThing(ctx, 'star');
    Eggs.drawFront(ctx, t);
    if (this.gull) CONFIG.at(ctx, this.gull.x, this.gull.y, () => this.gull.draw(ctx, t));
    this.drawHands(ctx, t);
    FX.draw(ctx);
    this.customers.forEach(c => CONFIG.at(ctx, c.x, CONFIG.DESK, () => c.drawSays(ctx)));
    if (this.fever > 0) {
      // pulsing neon frame during Fever
      ctx.save();
      ctx.lineWidth = 4;
      ctx.strokeStyle = C.pink;
      ctx.shadowColor = C.pink;
      ctx.shadowBlur = 14 + Math.sin(t * 10) * 6; // thin: the topping names sit right at the bottom edge
      ctx.strokeRect(2 - CONFIG.VIEW.x, 2 - CONFIG.VIEW.y, W - 4 + 2 * CONFIG.VIEW.x, H - 4 + 2 * CONFIG.VIEW.y);
      ctx.restore();
    }
  }
  drawKitchen(ctx, t) {
    // kitchen: wooden counter for plates, tiled floor under the stations
    Art.counter(ctx, 258, 120);
    Art.floor(ctx, 378);
    this.customers.forEach(c => Art.shadow(ctx, c.x + 16, 262, 50, 9, 0.3)); // people leaning over the counter
    this.plates.forEach(p => p.draw(ctx, t, this));
    this.racks.forEach(r => r.draw(ctx, t, this));
    this.warmer.draw(ctx, t, this);
    this.stations.forEach(s => {
      s.draw(ctx, t, this);
      if (!s.active) {
        // locked until a later level
        const d = s.def;
        Art.panel(ctx, d.x, d.y, d.w, d.h, 18, 'rgba(40,50,70,.72)', null);
        let unlock = 2;
        while (unlock < 20 && !CONFIG.menuFor(unlock).includes(d.produces === 'patty' ? 'burger' : d.produces)) unlock++;
        Art.text(ctx, `LEVEL ${unlock}`, d.x + d.w / 2, d.y + d.h / 2, 20, '#ffffff70');
      }
    });
    Art.tag(
      ctx,
      CONFIG.keeper(),
      this.warmer.x + this.warmer.w / 2,
      this.warmer.y + this.warmer.h - 21,
      CONFIG.coldBox() ? '#2a9cf0' : '#ff7a1a',
      true,
    ); // tall cookers must not hide the sign
  }
}
