/* =====================================================================
   SECRETS – hidden actions and secret codes. Each works once per save
   and gives a huge boost. Codes are typed in SETTINGS > SECRET CODE.
   Used ones are kept in Save.data.secrets[id].
   Every code is also hidden somewhere in the game (clue). A code that was
   found is kept in Save.data.notes[id] and stands in the CODE BOOK.
   give: shells, or a boost and how many (js/boosts.js).
   ===================================================================== */
const Secrets = {
  LIST: [
    // codes. from: where the note with this code was found; hint: where to look for it
    {
      id: 'NEONBITES',
      code: true,
      name: 'NEON BITES',
      shells: 500,
      item: '',
      n: 0,
      say: '500 shells!',
      from: 'On the receipt',
      hint: 'Cook a perfect shift and win all 3 stars.',
    },
    {
      id: 'JACKPOT',
      code: true,
      name: 'JACKPOT',
      shells: 0,
      item: 'mega',
      n: 1,
      say: '10x MONEY in your next shift!',
      from: 'Sky-high combo',
      hint: 'Serve quickly, again and again, and keep your combo going.',
    },
    {
      id: 'BEACHPARTY',
      code: true,
      name: 'BEACH PARTY',
      shells: 0,
      item: 'double',
      n: 5,
      say: '5 DOUBLE MONEY boosts!',
      from: 'Message in a bottle',
      hint: 'Something floats on the sea while you cook. Tap it!',
    },
    {
      id: 'GOLDRUSH',
      code: true,
      name: 'GOLD RUSH',
      shells: 0,
      item: 'gold',
      n: 5,
      say: '5 GOLD RUSH boosts!',
      from: 'In the fountain',
      hint: 'What shines in the fountain in town? Keep tapping it.',
    },
    {
      id: 'CHILLOUT',
      code: true,
      name: 'CHILL OUT',
      shells: 0,
      item: 'calm',
      n: 5,
      say: '5 CALM CROWD boosts!',
      from: 'A friend whispers',
      hint: 'Friends share their secrets. Win a heart from a regular.',
    },
    {
      id: 'BIRDBRAIN',
      code: true,
      name: 'BIRD BRAIN',
      shells: 0,
      item: 'time',
      n: 5,
      say: '5 EXTRA TIME boosts!',
      from: 'From the seagulls',
      hint: 'Seagulls steal more than food. Keep chasing them away.',
    },
    {
      id: 'RECYCLE',
      code: true,
      name: 'RECYCLE',
      shells: 400,
      item: '',
      n: 0,
      say: '400 shells!',
      from: 'Found in the trash',
      hint: 'Someone threw a note away. Dig in the trash can.',
    },
    {
      id: 'LOSTWALLET',
      code: true,
      name: 'LOST WALLET',
      shells: 800,
      item: '',
      n: 0,
      say: '800 shells!',
      from: 'Dropped at the door',
      hint: 'Rude customers drop things when you kick them out.',
    },
    {
      id: 'FIVESTAR',
      code: true,
      name: 'FIVE STAR',
      shells: 1000,
      item: '',
      n: 0,
      say: '1,000 shells!',
      from: 'From the food critic',
      hint: 'Impress the one with the notebook.',
    },
    {
      id: 'NIGHTOWL',
      code: true,
      name: 'NIGHT OWL',
      shells: 500,
      item: 'mega',
      n: 1,
      say: '500 shells and 10x MONEY!',
      from: 'A falling star',
      hint: 'Catch a falling star during Neon Rush.',
    },
    // actions
    {
      id: 'logo',
      code: false,
      name: 'KNOCK KNOCK',
      shells: 300,
      item: '',
      n: 0,
      say: '300 shells!',
      from: '',
      hint: 'Knock on the big NEON BITES sign again and again.',
    },
    {
      id: 'drink',
      code: false,
      name: 'SO THIRSTY',
      shells: 0,
      item: 'time',
      n: 5,
      say: '5 EXTRA TIME boosts!',
      from: '',
      hint: 'The drink on the start screen looks very tasty.',
    },
    {
      id: 'wheel',
      code: false,
      name: 'FREE RIDE',
      shells: 0,
      item: 'double',
      n: 3,
      say: '3 DOUBLE MONEY boosts!',
      from: '',
      hint: 'Somebody should give the big wheel on the map a push.',
    },
    {
      id: 'steps',
      code: false,
      name: 'OLD SCHOOL',
      shells: 1000,
      item: 'mega',
      n: 1,
      say: '1,000 shells and 10x MONEY!',
      from: '',
      hint: 'On the map: up, up, down, down, left, right, left, right.',
    },
    {
      id: 'cheats',
      code: false,
      name: 'CHEAT MENU',
      shells: 0,
      item: '',
      n: 0,
      say: '',
      from: '',
      hint: 'The food and the cola on the start screen hide a menu. Tap them in the right order.',
    },
  ],
  TAPS: 7, // quick taps in a row on a secret spot
  MOVES: ['up', 'up', 'down', 'down', 'left', 'right', 'left', 'right'],
  has(id) {
    return !!(Save.data.secrets || {})[id];
  },
  found() {
    return this.LIST.filter(s => this.has(s.id)).length;
  },

  /* ---------- the prize ---------- */
  party: null, // { name, say, t, on }: the banner that is showing, only on the screen it belongs to
  win(s) {
    const all = (Save.data.secrets = Save.data.secrets || {});
    all[s.id] = 1;
    if (s.shells) Save.data.coins += s.shells;
    if (s.item) {
      Boosts.set(s.item, Boosts.have(s.item) + s.n);
      if (Boosts.prize(s.item) && !Save.data.armed) Save.data.armed = s.item;
    }
    Save.write();
    Sfx.play('award');
    this.party = { name: s.name, say: s.say, t: performance.now(), on: App.screen };
    UI.build(App);
  },

  /* ---------- actions ---------- */
  spot: '',
  taps: 0,
  tapT: 0,
  step: 0,
  /* one more quick tap on a secret spot; true if there is still something to find there */
  knock(id) {
    const s = this.LIST.find(q => q.id === id),
      now = performance.now();
    if (!s || this.has(id)) return false;
    this.taps = this.spot === id && now - this.tapT < 900 ? this.taps + 1 : 1;
    this.spot = id;
    this.tapT = now;
    if (this.taps >= this.TAPS) {
      this.taps = 0;
      this.win(s);
    } else if (this.taps > 1) Sfx.play('ding', 0.8 + 0.1 * this.taps); // rising notes: you are on to something
    return true;
  },
  title(x, y) {
    if (x > 160 && x < 440 && y > 40 && y < 258) this.knock('logo');
    else if (x > 352 && x < 424 && y > 380 && y < 486) {
      if (!this.menu('cola')) this.knock('drink');
    } else if (x > 180 && x < 322 && y > 374 && y < 490) {
      this.spot = '';
      this.menu('dog');
    }
  },
  /* the food and the cola on the start screen, tapped in this order, open the cheat menu */
  ORDER: ['dog', 'dog', 'cola', 'dog', 'cola', 'cola'],
  bite: 0,
  biteT: 0,
  menu(what) {
    const now = performance.now();
    if (now - this.biteT > 2000) this.bite = 0;
    this.biteT = now;
    this.bite = what === this.ORDER[this.bite] ? this.bite + 1 : what === 'dog' ? (this.bite === 2 ? 2 : 1) : 0;
    if (this.bite > 1) Sfx.play('ding', 0.8 + 0.1 * this.bite);
    if (this.bite < this.ORDER.length) return false;
    this.bite = 0;
    const all = (Save.data.secrets = Save.data.secrets || {});
    all.cheats = 1;
    Save.write();
    Sfx.play('award');
    this.said = '';
    this.page = 0;
    App.go('cheats');
    return true;
  },
  /* the big wheel stands on the first corner of the town, the fountain is a little further */
  map(x, y) {
    const mx = UI.mapX + x / UI.mapZ,
      my = UI.mapY + y / UI.mapZ;
    return (
      (Math.abs(mx - 264) < 90 && my > 70 && my < 270 && this.knock('wheel')) ||
      (Math.abs(mx - 840) < 85 && Math.abs(my - 345) < 85 && this.dig('GOLDRUSH'))
    );
  },
  /* the arrows on the map, on the screen or on a keyboard, also the greyed-out ones */
  move(dx, dy) {
    const m = dy < 0 ? 'up' : dy > 0 ? 'down' : dx < 0 ? 'left' : 'right',
      s = this.LIST.find(q => q.id === 'steps');
    this.step = m === this.MOVES[this.step] ? this.step + 1 : m === 'up' ? (this.step === 2 ? 2 : 1) : 0;
    if (this.step < this.MOVES.length) return;
    this.step = 0;
    if (s && !this.has('steps')) this.win(s);
  },

  /* ---------- codes hidden in the game ---------- */
  paper: null, // { from, code, t }: the note you just found
  thing: null, // what drifts past in this shift: { kind: 'bottle' | 'star', x, y, t }
  bottleT: 0,
  starT: 0, // they come when this much time is left (0 = not in this shift)
  COMBO: 5,
  GULLS: 3,
  DIG: 5,
  noted(id) {
    return !!(Save.data.notes || {})[id];
  },
  hidden(id) {
    return !Save.locked && !this.has(id) && !this.noted(id);
  },
  /* a found code nobody has typed in yet */
  news() {
    return this.LIST.some(s => s.code && this.noted(s.id) && !this.has(s.id));
  },
  clue(id) {
    if (!this.hidden(id)) return false;
    const s = this.LIST.find(q => q.id === id),
      all = (Save.data.notes = Save.data.notes || {});
    all[id] = 1;
    Save.write();
    Sfx.play('critic');
    this.paper = { from: s.from, code: s.id, t: performance.now() };
    return true;
  },
  /* quick taps on something that hides a code */
  dig(id) {
    if (!this.hidden(id)) return false;
    const now = performance.now();
    this.taps = this.spot === id && now - this.tapT < 1200 ? this.taps + 1 : 1;
    this.spot = id;
    this.tapT = now;
    if (this.taps >= this.DIG) {
      this.taps = 0;
      this.clue(id);
    } else Sfx.play('ding', 0.8 + 0.1 * this.taps);
    return true;
  },
  begin(game) {
    this.thing = null;
    this.bottleT = game.level >= 2 && this.hidden('BEACHPARTY') ? game.time * (0.45 + Math.random() * 0.35) : 0;
    this.starT = this.hidden('NIGHTOWL') ? 14 + Math.random() * 8 : 0;
  },
  update(dt, game) {
    if (Save.locked) return;
    const ex = CONFIG.VIEW.x,
      q = this.thing;
    if (q) {
      q.t += dt;
      q.x += (q.kind === 'star' ? 210 : 62) * dt;
      if (q.kind === 'star') q.y += 14 * dt;
      if (q.x > CONFIG.W + 60 + ex) this.thing = null;
      return;
    }
    if (this.bottleT > 0 && game.time <= this.bottleT) {
      this.bottleT = 0;
      if (this.hidden('BEACHPARTY')) this.thing = { kind: 'bottle', x: -50 - ex, y: 176, t: 0 };
    } else if (this.starT > 0 && game.rush && game.time <= this.starT) {
      this.starT = 0;
      if (this.hidden('NIGHTOWL')) {
        this.thing = { kind: 'star', x: -50 - ex, y: 84, t: 0 };
        Sfx.play('star');
      }
    }
  },
  /* a tap during a shift */
  tapThing(game, x, y) {
    if (Save.locked) return false;
    const q = this.thing;
    if (q && Math.hypot(x - q.x, y - q.y) < 48) {
      const bottle = q.kind === 'bottle';
      FX.puff(q.x, q.y, bottle ? '#ffffff' : '#ffe14d', 10, 8, 50);
      this.thing = null;
      this.clue(bottle ? 'BEACHPARTY' : 'NIGHTOWL');
      return true;
    }
    const T = game.stations.find(s => s.def.kind === 'trash').def;
    if (x > T.x && x < T.x + T.w && y > T.y && y < T.y + T.h && this.hidden('RECYCLE')) {
      game.trashFly(T.x + T.w / 2, T.y + 40);
      this.dig('RECYCLE');
      return true;
    }
    return false;
  },
  /* the bottle bobs on the water, behind the customers; the star flies in front of everything */
  drawThing(ctx, kind) {
    const q = this.thing;
    if (!q || q.kind !== kind || Save.locked) return;
    CONFIG.at(ctx, q.x, q.y, () => this.paintThing(ctx, kind, q));
  },
  paintThing(ctx, kind, q) {
    ctx.save();
    ctx.lineJoin = 'round';
    ctx.lineCap = 'round';
    if (kind === 'star') {
      ctx.translate(q.x, q.y);
      for (let i = 1; i < 9; i++) {
        ctx.globalAlpha = 0.5 - i * 0.055;
        ctx.beginPath();
        ctx.arc(-i * 14, -i * 2.4, 11 - i, 0, 7);
        ctx.fillStyle = i % 2 ? '#ffe14d' : '#ffffff';
        ctx.fill();
      }
      ctx.globalAlpha = 1;
      ctx.rotate(q.t * 5);
      GUI.icon(ctx, 'star', 0, 0, 21);
    } else {
      ctx.translate(q.x, q.y + Math.sin(q.t * 2.6) * 4);
      ctx.save();
      ctx.rotate(-0.95 + Math.sin(q.t * 1.9) * 0.14);
      ctx.beginPath();
      ctx.moveTo(-9, 20);
      ctx.lineTo(-9, -6);
      ctx.quadraticCurveTo(-9, -13, -4.5, -16);
      ctx.lineTo(-4.5, -26);
      ctx.lineTo(4.5, -26);
      ctx.lineTo(4.5, -16);
      ctx.quadraticCurveTo(9, -13, 9, -6);
      ctx.lineTo(9, 20);
      ctx.quadraticCurveTo(0, 25, -9, 20);
      ctx.closePath();
      ctx.fillStyle = '#8fe8b0';
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      Art.rr(ctx, -4.5, -9, 9, 26, 3);
      ctx.fillStyle = '#fff3d0';
      ctx.fill();
      ctx.lineWidth = 1.5;
      ctx.strokeStyle = '#c98a4a';
      ctx.stroke();
      ctx.fillStyle = '#e8402a';
      ctx.fillRect(-4.5, 1, 9, 4);
      Art.rr(ctx, -4, -33, 8, 9, 2);
      ctx.fillStyle = '#c98a4a';
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      ctx.beginPath();
      ctx.moveTo(-5.5, 12);
      ctx.lineTo(-5.5, -4);
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = 'rgba(255,255,255,.8)';
      ctx.stroke();
      ctx.restore();
      for (const [r, a] of [
        [25, 0.9],
        [36, 0.5],
      ]) {
        ctx.beginPath();
        ctx.ellipse(0, 14, r, 5, 0, 0.1, Math.PI - 0.1);
        ctx.lineWidth = 3;
        ctx.strokeStyle = `rgba(255,255,255,${a})`;
        ctx.stroke();
      }
    }
    ctx.restore();
  },
  /* the note with the code; during a shift it only covers the HEAT bar */
  drawPaper(ctx) {
    const p = this.paper;
    if (!p) return;
    const age = (performance.now() - p.t) / 1000;
    if (age > 5 || age < 0 || ['code', 'book'].includes(App.screen)) {
      this.paper = null;
      return;
    }
    if (this.party) return;
    const play = App.screen === 'playing',
      k = Math.min(1, age / 0.25),
      x = play ? 672 : 480,
      y = play ? CONFIG.lift(31) : 60,
      s = (play ? 0.92 : 1.25) * (0.6 + 0.4 * k) * (1 + 0.12 * Math.sin(k * Math.PI));
    ctx.save();
    ctx.globalAlpha = Math.max(0, Math.min(1, age / 0.1, (5 - age) / 0.4));
    ctx.translate(x, y);
    ctx.rotate(play ? 0 : -0.015);
    ctx.scale(s, s);
    GUI.shade(ctx, 9, 4, () => {
      Art.rr(ctx, -222, -29, 444, 58, 9);
      ctx.fillStyle = '#c98a4a';
      ctx.fill();
    });
    Art.rr(ctx, -222, -29, 444, 58, 9);
    ctx.fillStyle = '#fff6d8';
    ctx.fill();
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    GUI.icon(ctx, 'lock', -194, 0, 17);
    GUI.fit(ctx, p.from, -166, -13, 15, 190, '#8a2ac8', 'left', 0, 900);
    GUI.fit(ctx, 'Use it in SETTINGS > SECRET CODE', -166, 11, 13, 190, '#5a2e12', 'left', 0, 600);
    Art.rr(ctx, 32, -21, 180, 42, 8);
    ctx.fillStyle = '#ffe07a';
    ctx.fill();
    ctx.lineWidth = 2;
    ctx.strokeStyle = '#c98a4a';
    ctx.stroke();
    GUI.fit(ctx, p.code, 122, 1, 25, 166, '#d8560e', 'center');
    ctx.restore();
  },

  /* ---------- the code book: every code you found, and hints for the others ---------- */
  use(id) {
    this.text = id;
    this.enter();
    UI.build(App);
  },
  bookSpot: i => [42 + (i % 2) * 443, 74 + Math.floor(i / 2) * 72],
  codes() {
    return this.LIST.filter(s => s.code);
  },
  bookPage: 0, // 0: the codes, 1: the surprises (js/eggs.js)
  buildBook(ui, app) {
    if (this.bookPage) Eggs.build(ui, app);
    else
      this.codes().forEach((s, i) => {
        const [x, y] = this.bookSpot(i);
        if (this.noted(s.id) && !this.has(s.id))
          ui.btn(x + 344, y + 15, 80, 38, 'USE', () => this.use(s.id), '#39ff88', { size: 20, pulse: true });
      });
    ui.btn(250, 478, 220, 52, 'BACK', () => app.go('code'), '#ffffff', { size: 23, icon: 'back' });
    ui.btn(
      490,
      478,
      220,
      52,
      this.bookPage ? 'CODES' : 'SURPRISES',
      () => {
        this.bookPage = 1 - this.bookPage;
        ui.build(app);
      },
      '#ff8a1a',
      { size: 21, icon: this.bookPage ? 'lock' : 'star' },
    );
  },
  drawBook(ctx, t, TX) {
    if (this.bookPage) {
      Eggs.draw(ctx, TX);
      return;
    }
    GUI.box(ctx, 24, 40, 912, 428, 'CODE BOOK', '#a050e8');
    this.codes().forEach((s, i) => {
      const [x, y] = this.bookSpot(i),
        used = this.has(s.id),
        got = used || this.noted(s.id),
        ready = got && !used;
      GUI.card(ctx, x, y, 433, 68, ready);
      GUI.icon(ctx, got ? 'star' : 'lock', x + 30, y + 34, 15);
      GUI.fit(ctx, got ? s.id : '? ? ? ? ?', x + 58, y + 20, 20, 270, got ? '#d8560e' : '#a08a68', 'left');
      GUI.fit(ctx, got ? `${s.from}: ${s.say}` : s.hint, x + 58, y + 47, 14.5, ready ? 278 : got ? 300 : 364, TX, 'left', 0, 600);
      if (used) {
        GUI.icon(ctx, 'check', x + 384, y + 26, 12);
        Art.text(ctx, 'USED', x + 384, y + 50, 13, '#2a8a1a', 'center', 0, 900);
      }
    });
    const n = this.codes().filter(s => this.has(s.id) || this.noted(s.id)).length;
    GUI.fit(
      ctx,
      n < 10
        ? `${n} of 10 codes found. Just play, and keep your eyes open!`
        : 'All found! Last secret, on the start screen: tap food, food, cola, food, cola, cola.',
      480,
      446,
      17,
      760,
      TX,
      'center',
      0,
      600,
    );
  },

  /* ---------- the cheat menu, two pages: most stay on until you switch them off, the others (once) work at once. ---------- */
  CHEATS: [
    { key: 'burn', name: 'NEVER BURN', icon: 'pan', desc: 'Food never gets ruined', once: false },
    { key: 'cook', name: 'INSTANT COOK', icon: 'bolt', desc: 'Everything is ready in a blink', once: false },
    { key: 'calm', name: 'ENDLESS PATIENCE', icon: 'heart', desc: 'Customers wait forever', once: false },
    { key: 'money', name: '10x MONEY', icon: 'trophy', desc: 'Every order pays ten times as much', once: false },
    { key: 'fever', name: 'ALWAYS FEVER', icon: 'flame', desc: 'Double tips all shift long', once: false },
    { key: 'time', name: '+60 SECONDS', icon: 'clock', desc: 'Every shift lasts a minute longer', once: false },
    { key: 'polite', name: 'NO RUDE GUESTS', icon: 'happy', desc: 'Everybody pays', once: false },
    { key: 'shells', name: '+10,000 SHELLS', icon: 'coin', desc: 'As often as you like', once: true },
    { key: 'shops', name: 'ALL RESTAURANTS', icon: 'map', desc: 'The whole town is yours', once: true },
    { key: 'upgrades', name: 'MAX UPGRADES', icon: 'upgrade', desc: 'For the restaurant you are in', once: true },
    { key: 'stars', name: '5 STAR NAME', icon: 'star', desc: 'For the restaurant you are in', once: true },
    { key: 'boosts', name: 'FULL BOOSTS', icon: 'gift', desc: '9 of every boost', once: true },
    { key: 'server', name: 'AUTO SERVER', icon: 'main', desc: 'Dresses and serves, super fast', once: false },
    { key: 'chef', name: 'AUTO COOK', icon: 'pan', desc: 'Cooks every order, super fast', once: false },
    // the second page
    { key: 'combo', name: 'ENDLESS COMBO', icon: 'bolt', desc: 'Your combo never runs out', once: false },
    { key: 'tips', name: 'TRIPLE TIPS', icon: 'coin', desc: 'Tips are three times bigger', once: false },
    { key: 'self', name: 'SELF COOKING', icon: 'pan', desc: 'Food flips and stirs itself', once: false },
    { key: 'warm', name: 'MAGIC WARMER', icon: 'flame', desc: 'Food in it never goes off', once: false },
    { key: 'nogull', name: 'NO SEAGULLS', icon: 'trash', desc: 'Your food is safe from birds', once: false },
    { key: 'crowd', name: 'BUSY BEACH', icon: 'happy', desc: 'The queue is always full', once: false },
    { key: 'small', name: 'SMALL ORDERS', icon: 'plate', desc: 'Everyone wants just one thing', once: false },
    { key: 'night', name: 'NEON ALL DAY', icon: 'star', desc: 'Neon Rush lasts the whole shift', once: false },
    { key: 'reviews', name: 'HAPPY REVIEWS', icon: 'heart', desc: 'Served customers give 5 stars', once: false },
    { key: 'dance', name: 'DANCE PARTY', icon: 'music', desc: 'Customers cannot stand still', once: false },
    { key: 'friends', name: 'BEST FRIENDS', icon: 'gift', desc: 'With all regulars of this place', once: true },
    { key: 'levels', name: '+5 LEVELS', icon: 'levels', desc: 'For the restaurant you are in', once: true },
  ],
  /* the warmer is a freezer or a fridge in some restaurants */
  cheatName(c) {
    return c.key === 'warm' ? `MAGIC ${CONFIG.keeper()}` : c.name;
  },
  said: '', // what the last buff did
  on(key) {
    return !!(Save.data.cheats || {})[key];
  },
  /* is there anything left for this buff to do? */
  spent(key) {
    if (key === 'shops') return Object.keys(CONFIG.SHOPS).every(id => Save.owns(id));
    if (key === 'upgrades') return CONFIG.shopUpgrades().every(([k, u]) => Save.upg(k) >= u.costs.length || (u.not && !Save.upg(k)));
    if (key === 'stars') return Reviews.rep() >= 5;
    if (key === 'friends') return Regulars.here().every(i => Regulars.hearts(i) >= 3);
    if (key === 'boosts') return Boosts.ITEMS.concat(Boosts.PRIZES).every(b => Boosts.have(b.key) >= Boosts.MAX);
    return false;
  },
  cheat(c) {
    const d = Save.data;
    if (!c.once) {
      const all = (d.cheats = d.cheats || {});
      all[c.key] = !all[c.key];
      this.said = `${this.cheatName(c)} is ${all[c.key] ? 'ON' : 'OFF'}`;
    } else {
      if (c.key === 'shells') d.coins += 10000;
      if (c.key === 'shops') for (const id of Object.keys(CONFIG.SHOPS)) if (!Save.owns(id)) d.owned.push(id);
      if (c.key === 'upgrades') for (const [k, u] of CONFIG.shopUpgrades()) if (!u.not || Save.upg(k)) Save.setUpg(k, u.costs.length); // which helper you get stays your choice
      if (c.key === 'stars') {
        const rep = (d.rep = d.rep || {});
        rep[d.shop] = 5;
      }
      if (c.key === 'boosts')
        for (const b of Boosts.ITEMS.concat(Boosts.PRIZES)) Boosts.set(b.key, Math.max(Boosts.MAX, Boosts.have(b.key)));
      if (c.key === 'friends') {
        const f = Regulars.book();
        for (const i of Regulars.here()) f[i] = Math.max(Regulars.visits(i), 15);
      }
      if (c.key === 'levels') d.unlocked += 5;
      this.said = c.key === 'levels' ? `Level ${d.unlocked} is open!` : c.key === 'shells' ? '10,000 shells for you!' : `${c.name}: done!`;
      Sfx.play('cash');
    }
    Save.write();
    UI.build(App);
  },
  /* page 1 has 14 cheats: five lower rows, the last two in the middle */
  spotOf(i) {
    return this.page
      ? [42 + (i % 3) * 296, 76 + Math.floor(i / 3) * 89]
      : [i > 11 ? 190 + (i - 12) * 296 : 42 + (i % 3) * 296, 73 + Math.floor(i / 3) * 71];
  },
  page: 0,
  shown() {
    return this.page ? this.CHEATS.slice(14) : this.CHEATS.slice(0, 14);
  },
  anyOn() {
    return this.CHEATS.some(c => !c.once && this.on(c.key));
  },
  allOff() {
    Save.data.cheats = {};
    this.said = 'All cheats are OFF';
    Save.write();
    UI.build(App);
  },
  buildCheats(ui, app) {
    this.shown().forEach((c, i) => {
      const [x, y] = this.spotOf(i),
        on = !c.once && this.on(c.key),
        spent = c.once && this.spent(c.key);
      ui.btn(
        x + 194,
        y + (this.page ? 38 : 28),
        82,
        this.page ? 36 : 33,
        c.once ? (spent ? 'DONE' : 'GET') : on ? 'ON' : 'OFF',
        () => this.cheat(c),
        c.once ? '#ffe14d' : on ? '#39ff88' : '#ffffff',
        { size: 19, disabled: spent },
      );
    });
    ui.btn(138, 478, 220, 52, 'ALL OFF', () => this.allOff(), '#ff2e88', { size: 23, disabled: !this.anyOn() });
    ui.btn(
      370,
      478,
      220,
      52,
      'BACK',
      () => {
        this.page = 0;
        app.go('title');
      },
      '#ffffff',
      { size: 23, icon: 'back' },
    );
    ui.btn(
      602,
      478,
      220,
      52,
      this.page ? 'FIRST PAGE' : 'MORE CHEATS',
      () => {
        this.page = 1 - this.page;
        this.said = '';
        ui.build(app);
      },
      '#a86af0',
      { size: 21 },
    );
  },
  drawCheats(ctx, t, TX) {
    GUI.box(ctx, 24, 40, 912, 428, 'CHEAT MENU', '#7a2ac0');
    this.shown().forEach((c, i) => {
      const [x, y] = this.spotOf(i);
      GUI.card(ctx, x, y, 286, this.page ? 82 : 66, !c.once && this.on(c.key));
      UI.badge(ctx, x + 36, y + (this.page ? 41 : 33), c.icon);
      GUI.fit(ctx, this.cheatName(c), x + 72, y + (this.page ? 20 : 15), 18, 204, '#8a2ac8', 'left');
      GUI.wrap(ctx, c.desc, x + 72, y + (this.page ? 54 : 43), 14, 118, 16, TX);
    });
    GUI.fit(
      ctx,
      this.said || `Page ${this.page + 1} of 2. Cheats stay on until you switch them off.`,
      480,
      446,
      17,
      700,
      this.said ? '#2a8a1a' : TX,
      'center',
      0,
      600,
    );
  },

  /* ---------- the window where codes are typed ---------- */
  KEYS: ['QWERTYUIOP', 'ASDFGHJKL', 'ZXCVBNM'],
  MAX: 12,
  text: '',
  note: '',
  good: false,
  open(app) {
    this.bookPage = 0;
    this.text = '';
    this.note = '';
    this.good = false;
    app.go('code');
  },
  /* a letter, 'Backspace' or 'Enter', tapped here or typed on a real keyboard. True if it was used. */
  key(k) {
    if (App.screen !== 'code') return false;
    const up = k.toUpperCase();
    if (k === 'Backspace') this.text = this.text.slice(0, Math.max(0, this.text.length - 1));
    else if (k === 'Enter') this.enter();
    else if (up.length === 1 && 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.includes(up)) {
      if (this.text.length < this.MAX) this.text += up;
      this.note = '';
    } else return false;
    UI.build(App);
    return true;
  },
  enter() {
    if (!this.text) return;
    const s = this.LIST.find(q => q.code && q.id === this.text);
    this.good = false;
    if (!s) {
      this.note = 'That is not a secret code.';
      Sfx.play('nope');
    } else if (this.has(s.id)) {
      this.note = 'You already used this code.';
      Sfx.play('nope');
    } else {
      this.good = true;
      this.note = `${s.name}: ${s.say}`;
      this.win(s);
    }
    this.text = '';
  },
  build(ui, app) {
    this.KEYS.forEach((row, r) =>
      row.split('').forEach((c, i) =>
        ui.btn(
          480 - row.length * 29 + i * 58 + 3 - (r === 2 ? 29 : 0),
          152 + r * 54,
          52,
          48,
          c,
          () => {
            this.key(c);
          },
          '#ffffff',
          { size: 24 },
        ),
      ),
    );
    ui.btn(
      657,
      260,
      106,
      48,
      'DELETE',
      () => {
        this.key('Backspace');
      },
      '#ff8a1a',
      { size: 18, disabled: !this.text },
    );
    ui.btn(370, 478, 220, 52, 'CODE BOOK', () => app.go('book'), '#a86af0', { size: 21, icon: 'star', alert: this.news() });
    ui.btn(140, 478, 220, 52, 'BACK', () => app.go('settings'), '#ffffff', { size: 23, icon: 'back' });
    ui.btn(
      600,
      478,
      220,
      52,
      'USE CODE',
      () => {
        this.key('Enter');
      },
      '#39ff88',
      { size: 23, icon: 'check', disabled: !this.text },
    );
  },
  draw(ctx, t, TX) {
    GUI.box(ctx, 150, 40, 660, 428, 'SECRET CODE', '#a050e8');
    Art.rr(ctx, 250, 84, 460, 54, 16);
    ctx.fillStyle = '#fffaf0';
    ctx.fill();
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = '#c98a4a';
    ctx.stroke();
    if (this.text) {
      const w = Math.min(420, GUI.width(ctx, this.text, 32));
      GUI.fit(ctx, this.text, 480, 112, 32, 420, '#d8560e', 'center');
      if (t % 1 < 0.55) {
        ctx.fillStyle = '#d8560e';
        ctx.fillRect(480 + w / 2 + 5, 96, 3, 30);
      }
    } else Art.text(ctx, 'Type a code', 480, 112, 22, '#c0a880', 'center', 0, 600);
    if (this.note) GUI.fit(ctx, this.note, 480, 334, 21, 600, this.good ? '#2a8a1a' : '#c0301c', 'center');
    const n = this.LIST.length,
      left = this.LIST.filter(s => !this.has(s.id));
    GUI.card(ctx, 180, 354, 600, 96, false);
    Art.text(ctx, `SECRETS FOUND  ${this.found()} / ${n}`, 200, 379, 19, '#d8560e', 'left', 0, 900);
    this.LIST.forEach((s, i) => GUI.icon(ctx, 'star', 482 + i * 20, 378, 9, !this.has(s.id)));
    const hint = left.length ? left[Math.floor(t / 5) % left.length].hint : 'You found every secret. Amazing!';
    GUI.fit(ctx, hint, 480, 422, 17, 570, TX, 'center', 0, 600);
  },
  /* the banner over everything when a secret is found */
  drawParty(ctx) {
    const p = this.party;
    if (!p) return;
    const age = (performance.now() - p.t) / 1000;
    if (age > 3.6 || age < 0 || p.on !== App.screen) {
      this.party = null;
      return;
    }
    const k = Math.min(1, age / 0.25),
      s = (0.6 + 0.4 * k) * (1 + 0.1 * Math.sin(k * Math.PI));
    ctx.save();
    ctx.globalAlpha = Math.max(0, Math.min(1, age / 0.1, (3.6 - age) / 0.4));
    ctx.translate(480, 230);
    ctx.scale(s, s);
    ctx.translate(-480, -230);
    for (let i = 0; i < 16; i++) {
      const a = i * 0.3927 + age * 0.5,
        r = 150 + 70 * Math.min(1, age * 2) + (i % 2) * 34;
      GUI.icon(ctx, i % 2 ? 'star' : 'coin', 480 + Math.cos(a) * r * 1.6, 230 + Math.sin(a) * r * 0.72, 15);
    }
    GUI.shade(ctx, 14, 6, () => {
      Art.rr(ctx, 250, 156, 460, 148, 26);
      ctx.fillStyle = '#7a2ac0';
      ctx.fill();
    });
    Art.rr(ctx, 250, 156, 460, 148, 26);
    ctx.fillStyle = Art.lin(ctx, 0, 156, 0, 304, [
      [0, '#c07aff'],
      [1, '#7a2ac0'],
    ]);
    ctx.fill();
    ctx.lineWidth = 5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    Art.text(ctx, 'SECRET FOUND!', 480, 186, 24, '#ffe14d', 'center', 6, 900);
    GUI.fit(ctx, p.name, 480, 226, 38, 420, '#ffffff', 'center', 8);
    GUI.fit(ctx, p.say, 480, 272, 24, 420, '#ffffff', 'center', 5);
    ctx.restore();
  },
};
