/* =====================================================================
   EGGS – surprises that live in the world of the game: visitors on the
   beach, a treasure on the map and more. Finding one gives shells, and
   some unlock a fun switch (SETTINGS > SECRET CODE > CODE BOOK > page 2).
   Found ones: Save.data.eggs[id]. Switches that are on: Save.data.fun[id].
   To add one: a line in LIST, and something that calls Eggs.win(id).
   ===================================================================== */
const Eggs = {
  LIST: [
    { id: 'crab', name: 'CRAB DANCE', fun: 'DISCO LIGHTS', shells: 200, hint: 'Did you know? Crabs dance! Tap one on the sand.' },
    {
      id: 'ufo',
      name: 'WE COME IN PEACE',
      fun: 'MOON GRAVITY',
      shells: 500,
      hint: 'Who flies over the beach at night? Tap it three times.',
    },
    { id: 'cold', name: 'BRRR!', fun: 'SNOW DAY', shells: 200, hint: 'Ice cream shop: knock on the sign of the FREEZER.' },
    {
      id: 'year',
      name: 'HAPPY NEW YEAR!',
      fun: 'FIREWORKS',
      shells: 500,
      hint: 'Cook during Neon Rush on the last or first day of a year.',
    },
    { id: 'duck', name: 'QUACK!', fun: '', shells: 250, hint: 'Somebody lost a bath toy. It floats on the sea.' },
    { id: 'dolphin', name: 'HIGH FIVE!', fun: '', shells: 300, hint: 'Something jumps out of the water. Be quick!' },
    { id: 'chest', name: 'BURIED TREASURE', fun: '', shells: 750, hint: 'X marks the spot, on an empty beach of the map. Dig!' },
    { id: 'ball', name: 'KEEP IT UP!', fun: '', shells: 150, hint: 'There is a beach ball on the start screen. Bounce it!' },
  ],
  has(id) {
    return !!(Save.data.eggs || {})[id];
  },
  found() {
    return this.LIST.filter(e => this.has(e.id)).length;
  },
  on(id) {
    return !!(Save.data.fun || {})[id];
  },
  flip(id) {
    const f = (Save.data.fun = Save.data.fun || {});
    f[id] = !f[id];
    Save.write();
    UI.build(App);
  },

  /* ---------- found! ---------- */
  note: null, // { id, t }: the small sign during a shift
  win(id) {
    if (Save.locked || this.has(id)) return false;
    const e = this.LIST.find(q => q.id === id),
      all = (Save.data.eggs = Save.data.eggs || {});
    all[id] = 1;
    Save.data.coins += e.shells;
    Save.write();
    Sfx.play('award');
    if (App.screen === 'playing') this.note = { id, t: performance.now() };
    else {
      Secrets.party = { name: e.name, say: this.prize(e), t: performance.now(), on: App.screen };
      UI.build(App);
    }
    return true;
  },
  prize(e) {
    return `${GUI.num(e.shells)} shells${e.fun ? ` and ${e.fun}` : ''}!`;
  },
  /* quick taps in a row on the same thing: true when it is enough */
  spot: '',
  taps: 0,
  tapT: 0,
  knock(id, need) {
    const now = performance.now();
    this.taps = this.spot === id && now - this.tapT < 1200 ? this.taps + 1 : 1;
    this.spot = id;
    this.tapT = now;
    if (this.taps >= need) {
      this.taps = 0;
      return true;
    }
    Sfx.play('ding', 0.8 + 0.1 * this.taps);
    return false;
  },

  /* ---------- visitors during a shift ---------- */
  guest: null, // { kind, x, y, t, hit, dance }: who is passing by right now. dance: seconds left of their little show
  next: '',
  nextT: 0,
  ufoT: 0, // who comes, and when this much time is left (0 = nobody)
  begin(game) {
    this.guest = null;
    this.note = null;
    const all = ['crab', 'duck', 'dolphin'],
      fresh = all.filter(k => !this.has(k)),
      l = fresh.length ? fresh : all;
    this.next = l[Math.floor(Math.random() * l.length)];
    this.nextT = Math.random() < (fresh.length ? 0.75 : 0.4) ? game.time * (0.45 + Math.random() * 0.35) : 0;
    this.ufoT = Math.random() < (this.has('ufo') ? 0.15 : 0.45) ? 25 : 0;
  },
  /* the last and the first day of the year. Daily.day() counts days since 1970; here a year starts in March, so leap days don't matter */
  newYear(day) {
    const z = day + 719468,
      e = z - Math.floor(z / 146097) * 146097,
      y = Math.floor((e - Math.floor(e / 1460) + Math.floor(e / 36524) - Math.floor(e / 146096)) / 365),
      d = e - (365 * y + Math.floor(y / 4) - Math.floor(y / 100));
    return d === 305 || d === 306;
  },
  party(game) {
    return this.on('year') || (game.rush && this.newYear(Daily.day()));
  },
  send(kind) {
    const ex = CONFIG.VIEW.x,
      at = { crab: [-40 - ex, 229], duck: [CONFIG.W + 50 + ex, 180], dolphin: [150 + Math.random() * 300, 186], ufo: [-80 - ex, 104] }[
        kind
      ];
    this.guest = { kind, x: at[0], y: at[1], t: 0, hit: 0, dance: 0 };
    if (kind === 'ufo') Sfx.play('whoosh', 0.6);
  },
  update(dt, game) {
    if (Save.locked) return;
    if (game.rush && game.night >= 1 && !this.has('year') && this.newYear(Daily.day())) this.win('year');
    const q = this.guest;
    if (q) {
      q.t += dt;
      q.dance = Math.max(0, q.dance - dt);
      const ex = CONFIG.VIEW.x;
      if (q.kind === 'crab') {
        if (q.dance <= 0) q.x += 62 * dt;
      }
      if (q.kind === 'duck') q.x -= 48 * dt;
      if (q.kind === 'dolphin') q.x += 105 * dt;
      if (q.kind === 'ufo') {
        if (q.hit >= 3) {
          if (q.dance <= 0) q.y -= 260 * dt;
        } else q.x += (q.dance > 0 ? 25 : 80) * dt;
      }
      if (q.x > CONFIG.W + 100 + ex || q.x < -100 - ex || q.y < -90 - CONFIG.VIEW.y || (q.kind === 'dolphin' && q.t > 9)) this.guest = null;
      return;
    }
    if (this.nextT > 0 && game.time <= this.nextT) {
      this.nextT = 0;
      this.send(this.next);
    } else if (this.ufoT > 0 && game.rush && game.time <= this.ufoT) {
      this.ufoT = 0;
      this.send('ufo');
    }
  },
  /* how high the dolphin is above the water: it jumps every 1.8 seconds. Below 0 it is under water. */
  leap(q) {
    const k = (q.t % 1.8) / 1.1;
    return k < 1 ? Math.sin(k * Math.PI) * 78 : -40;
  },
  /* a tap during a shift. True: it was for somebody here. */
  tap(game, x, y) {
    if (Save.locked) return false;
    const q = this.guest;
    if (q) {
      const up = q.kind === 'dolphin' ? this.leap(q) : 0;
      if (up >= 0 && Math.hypot(x - q.x, y - (q.y - up)) < 46) {
        this.greet(game, q, up);
        return true;
      }
    }
    const W = game.warmer;
    if (CONFIG.coldBox() === 'FREEZER' && !this.has('cold') && Math.abs(x - W.x - W.w / 2) < 60 && Math.abs(y - W.y - W.h + 11) < 15) {
      FX.puff(x, y, '#ffffff', 3, 5, 30);
      if (this.knock('cold', 5)) {
        FX.puff(x, y - 20, '#d8f4ff', 14, 12, 60);
        this.win('cold');
      }
      return true;
    }
    return false;
  },
  greet(game, q, up) {
    if (q.kind === 'crab') {
      if (q.dance <= 0) {
        q.dance = 3;
        Sfx.play('fever', 1.3);
        this.win('crab');
      }
    } else if (q.kind === 'duck') {
      q.dance = 0.7;
      Sfx.play('squish', 1.7);
      FX.float('QUACK!', q.x, q.y - 34, '#ffe14d', 26, 1);
      this.win('duck');
    } else if (q.kind === 'dolphin') {
      Sfx.play('pour', 1.4);
      FX.puff(q.x, q.y - up, '#bff0ff', 9, 7, 50);
      FX.float('HIGH FIVE!', q.x, q.y - up - 20, '#ffffff', 26, 1);
      this.win('dolphin');
    } else if (q.kind === 'ufo' && q.hit < 3) {
      q.hit++;
      q.dance = 0.5;
      Sfx.play('whoosh', 1 + 0.25 * q.hit);
      if (q.hit === 3) {
        q.dance = 1.6;
        FX.coins(q.x, q.y + 50, 80, 27, 10);
        this.win('ufo');
      }
    }
  },

  /* ---------- on the start screen and the map ---------- */
  BALL: [525, 325],
  hopT: -9,
  title(x, y) {
    if (Math.hypot(x - this.BALL[0], y - this.BALL[1]) > 34) return false;
    this.hopT = performance.now();
    if (this.has('ball')) Sfx.play('tap', 1.4);
    else if (this.knock('ball', 8)) this.win('ball');
    return true;
  },
  X: [140, 1072], // where the treasure lies on the map
  map(x, y) {
    if (this.has('chest') || Math.hypot(UI.mapX + x / UI.mapZ - this.X[0], UI.mapY + y / UI.mapZ - this.X[1]) > 40) return false;
    if (this.knock('chest', 5)) this.win('chest');
    return true;
  },
  /* z: the zoom, (x, y): the spot on the screen */
  drawX(ctx, x, y, z) {
    ctx.save();
    ctx.translate(x, y);
    ctx.scale(z, z);
    ctx.lineCap = 'round';
    ctx.lineJoin = 'round';
    if (!this.has('chest')) {
      const n = this.spot === 'chest' && performance.now() - this.tapT < 1200 ? this.taps : 0;
      if (n) {
        ctx.beginPath();
        ctx.ellipse(0, 2, 13 + n * 3, 7 + n * 1.6, 0, 0, 7);
        ctx.fillStyle = '#b98a4e';
        ctx.fill();
      }
      for (const [w, c] of [
        [8, '#fff3d0'],
        [4.5, '#d8281e'],
      ]) {
        ctx.beginPath();
        ctx.moveTo(-10, -7);
        ctx.lineTo(10, 7);
        ctx.moveTo(10, -7);
        ctx.lineTo(-10, 7);
        ctx.lineWidth = w;
        ctx.strokeStyle = c;
        ctx.stroke();
      }
    } else {
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = GUI.INK;
      Art.rr(ctx, -17, -20, 34, 18, 7);
      ctx.fillStyle = '#a8602a';
      ctx.fill();
      ctx.stroke();
      ctx.beginPath();
      ctx.ellipse(0, -3, 14, 6, 0, 0, 7);
      ctx.fillStyle = '#ffd23f';
      ctx.fill();
      ctx.stroke();
      Art.rr(ctx, -17, -2, 34, 17, 3);
      ctx.fillStyle = '#c87a38';
      ctx.fill();
      ctx.stroke();
      Art.rr(ctx, -4, -4, 8, 9, 2);
      ctx.fillStyle = '#ffd23f';
      ctx.fill();
      ctx.stroke();
    }
    ctx.restore();
  },

  /* ---------- drawing ---------- */
  ink(ctx, fill, w = 3) {
    ctx.lineWidth = w;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.fillStyle = fill;
    ctx.fill();
  },
  dot(ctx, x, y, r, color) {
    ctx.beginPath();
    ctx.arc(x, y, r, 0, 7);
    ctx.fillStyle = color;
    ctx.fill();
  },
  /* the beach ball of the start screen, while it is in the air */
  drawBall(ctx) {
    const age = (performance.now() - this.hopT) / 1000;
    if (age < 0 || age > 0.75) return;
    const [x, y] = this.BALL,
      h = Math.sin((age / 0.75) * Math.PI) * 95;
    ctx.save();
    ctx.beginPath();
    ctx.ellipse(x, y, 17, 16, 0, 0, 7);
    ctx.fillStyle = '#dcd5c6';
    ctx.fill();
    ctx.beginPath();
    ctx.ellipse(x, y + 11, 13 - h * 0.05, 4, 0, 0, 7);
    ctx.fillStyle = 'rgba(90,60,20,.25)';
    ctx.fill();
    ctx.translate(x, y - h);
    ctx.rotate(age * 9);
    ctx.lineJoin = 'round';
    for (let i = 0; i < 6; i++) {
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.arc(0, 0, 14, (i * Math.PI) / 3, ((i + 1) * Math.PI) / 3);
      ctx.closePath();
      ctx.fillStyle = ['#ff4a4a', '#ffffff', '#2aa8f0', '#ffffff', '#ffc82a', '#ffffff'][i];
      ctx.fill();
    }
    ctx.beginPath();
    ctx.arc(0, 0, 14, 0, 7);
    ctx.lineWidth = 2;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    this.dot(ctx, 0, 0, 3, '#ffffff');
    ctx.restore();
  },
  /* behind the customers: the sky, the sea and the sand */
  drawBack(ctx, t, game) {
    if (this.party(game)) this.fireworks(ctx, t);
    if (this.on('crab')) this.disco(ctx, t);
    const q = this.guest;
    if (q && q.kind !== 'ufo') CONFIG.at(ctx, q.x, q.y, () => this.drawGuest(ctx, q));
  },
  /* in front of the customers */
  drawFront(ctx, t) {
    const q = this.guest;
    if (q && q.kind === 'ufo') CONFIG.at(ctx, q.x, q.y, () => this.drawGuest(ctx, q));
    if (this.on('cold')) this.snow(ctx, t);
  },
  drawGuest(ctx, q) {
    ctx.save();
    ctx.lineJoin = 'round';
    ctx.lineCap = 'round';
    if (q.kind === 'crab') this.crab(ctx, q);
    else if (q.kind === 'duck') this.duck(ctx, q);
    else if (q.kind === 'dolphin') this.dolphin(ctx, q);
    else this.ufo(ctx, q);
    ctx.restore();
  },
  crab(ctx, q) {
    const d = q.dance > 0,
      w = Math.sin(q.t * (d ? 14 : 18)),
      R = '#f0503a';
    if (d)
      for (let i = 0; i < 3; i++) {
        const k = (q.t * 0.9 + i / 3) % 1;
        ctx.globalAlpha = 1 - k;
        GUI.icon(ctx, 'music', q.x + (i - 1) * 34 + Math.sin(q.t * 5 + i) * 5, q.y - 26 - k * 46, 11);
      }
    ctx.globalAlpha = 1;
    ctx.translate(q.x + (d ? Math.sin(q.t * 7) * 12 : 0), q.y - (d ? Math.abs(w) * 7 : 0));
    if (d) ctx.rotate(Math.sin(q.t * 7) * 0.18);
    for (const s of [-1, 1]) {
      for (let i = 0; i < 3; i++) {
        ctx.beginPath();
        ctx.moveTo(s * 13, 3);
        ctx.lineTo(s * (22 + i * 2), 3 + i * 3);
        ctx.lineTo(s * (24 - i * 3), 12 + (i % 2 ? w : -w) * 2);
        ctx.lineWidth = 3.5;
        ctx.strokeStyle = '#8a2216';
        ctx.stroke();
      }
      const cy = d ? -20 - w * s * 6 : -9;
      ctx.beginPath();
      ctx.moveTo(s * 15, -2);
      ctx.lineTo(s * 25, cy + 7);
      ctx.lineWidth = 5;
      ctx.strokeStyle = '#8a2216';
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(s * 26, cy, 7.5, 0, 7);
      this.ink(ctx, R, 2.5);
      ctx.beginPath();
      ctx.moveTo(s * 26, cy);
      ctx.lineTo(s * 23, cy - 10);
      ctx.lineTo(s * 30, cy - 10);
      ctx.closePath();
      ctx.fillStyle = '#8a2216';
      ctx.fill();
      ctx.beginPath();
      ctx.moveTo(s * 6, -8);
      ctx.lineTo(s * 7, -16);
      ctx.lineWidth = 3.5;
      ctx.strokeStyle = '#8a2216';
      ctx.stroke();
    }
    ctx.beginPath();
    ctx.ellipse(0, 0, 20, 12, 0, 0, 7);
    this.ink(ctx, R);
    ctx.beginPath();
    ctx.ellipse(-5, -5, 9, 3.5, -0.2, 0, 7);
    ctx.fillStyle = 'rgba(255,255,255,.4)';
    ctx.fill();
    for (const s of [-1, 1]) {
      ctx.beginPath();
      ctx.arc(s * 7, -18, 5.5, 0, 7);
      this.ink(ctx, '#ffffff', 2.5);
      this.dot(ctx, s * 7 + 1, -18, 2.5, '#1a0a04');
    }
    ctx.beginPath();
    ctx.arc(0, 1, 6, 0.3, Math.PI - 0.3);
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = '#5a140c';
    ctx.stroke();
  },
  /* water rings around something that floats */
  rings(ctx, x, y, r) {
    for (const [k, a] of [
      [1, 0.9],
      [1.5, 0.5],
    ]) {
      ctx.beginPath();
      ctx.ellipse(x, y, r * k, 5, 0, 0.1, Math.PI - 0.1);
      ctx.lineWidth = 3;
      ctx.strokeStyle = `rgba(255,255,255,${a})`;
      ctx.stroke();
    }
  },
  duck(ctx, q) {
    const k = q.dance / 0.7,
      j = q.dance > 0 ? Math.sin(k * Math.PI) * 24 : 0,
      Y = '#ffd42a';
    this.rings(ctx, q.x, q.y + 15, 25);
    ctx.translate(q.x, q.y + Math.sin(q.t * 2.4) * 3 - j);
    ctx.rotate(Math.sin(q.t * 1.8) * 0.1);
    ctx.beginPath();
    ctx.moveTo(-22, 0);
    ctx.quadraticCurveTo(-24, 17, 0, 17);
    ctx.quadraticCurveTo(26, 17, 29, -7);
    ctx.quadraticCurveTo(18, 1, 6, -4);
    ctx.quadraticCurveTo(-10, -9, -22, 0);
    ctx.closePath();
    this.ink(ctx, Y);
    ctx.beginPath();
    ctx.arc(-11, -13, 12.5, 0, 7);
    this.ink(ctx, Y);
    ctx.beginPath();
    ctx.ellipse(-8, -2, 9, 5, 0, 0, 7);
    ctx.fillStyle = Y;
    ctx.fill();
    ctx.beginPath();
    ctx.ellipse(-25, -10, 7.5, j > 2 ? 6 : 4, 0, 0, 7);
    this.ink(ctx, '#ff8a1e', 2.5);
    this.dot(ctx, -14, -17, 3, '#1a0a04');
    this.dot(ctx, -13, -18, 1, '#ffffff');
    ctx.beginPath();
    ctx.ellipse(10, 6, 8, 4.5, -0.3, 0, 7);
    ctx.fillStyle = '#f0b010';
    ctx.fill();
    ctx.beginPath();
    ctx.ellipse(-7, -20, 4, 2.4, 0.5, 0, 7);
    ctx.fillStyle = 'rgba(255,255,255,.7)';
    ctx.fill();
  },
  dolphin(ctx, q) {
    const up = this.leap(q),
      k = (q.t % 1.8) / 1.1;
    if (k < 0.25 || (k > 0.8 && k < 1.2)) this.rings(ctx, q.x, q.y + 6, 24);
    if (up < 0) return;
    Art.rr(ctx, q.x - 90, q.y - 170, 180, 178, 2);
    ctx.clip(); // the water hides the rest
    ctx.translate(q.x, q.y - up + 14);
    ctx.rotate(-1 + k * 2);
    const B = '#4a9ae0';
    ctx.beginPath();
    ctx.moveTo(-34, 2);
    ctx.lineTo(-50, -9);
    ctx.lineTo(-46, 3);
    ctx.lineTo(-52, 13);
    ctx.closePath();
    this.ink(ctx, B);
    ctx.beginPath();
    ctx.moveTo(-4, -14);
    ctx.quadraticCurveTo(-10, -28, -18, -28);
    ctx.quadraticCurveTo(-14, -20, -16, -10);
    ctx.closePath();
    this.ink(ctx, B);
    ctx.beginPath();
    ctx.moveTo(-38, 2);
    ctx.quadraticCurveTo(-14, -22, 16, -14);
    ctx.quadraticCurveTo(28, -10, 32, -2);
    ctx.lineTo(45, 1);
    ctx.quadraticCurveTo(45, 6, 31, 7);
    ctx.quadraticCurveTo(2, 20, -38, 2);
    ctx.closePath();
    this.ink(ctx, B);
    ctx.beginPath();
    ctx.moveTo(30, 6);
    ctx.quadraticCurveTo(2, 18, -26, 5);
    ctx.quadraticCurveTo(4, 8, 30, 6);
    ctx.closePath();
    ctx.fillStyle = '#e4f4ff';
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(4, 9);
    ctx.quadraticCurveTo(0, 24, -10, 24);
    ctx.quadraticCurveTo(-8, 14, -6, 9);
    ctx.closePath();
    this.ink(ctx, '#3a86cc', 2.5);
    this.dot(ctx, 21, -4, 3, '#1a0a04');
    this.dot(ctx, 22, -5, 1, '#ffffff');
  },
  ufo(ctx, q) {
    const gone = q.hit >= 3,
      x = q.x,
      y = q.y + Math.sin(q.t * 3) * 6;
    if (gone && q.dance > 0) {
      ctx.beginPath();
      ctx.moveTo(x - 16, y + 10);
      ctx.lineTo(x - 48, y + 120);
      ctx.lineTo(x + 48, y + 120);
      ctx.lineTo(x + 16, y + 10);
      ctx.closePath();
      ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + 120, [
        [0, 'rgba(160,255,140,.75)'],
        [1, 'rgba(160,255,140,0)'],
      ]);
      ctx.fill();
    }
    ctx.translate(x, y);
    ctx.rotate(Math.sin(q.t * 2) * 0.08 + (q.dance > 0 && !gone ? Math.sin(q.t * 40) * 0.12 : 0));
    ctx.beginPath();
    ctx.arc(0, -6, 19, Math.PI, 0);
    ctx.closePath();
    this.ink(ctx, '#bff4ff');
    ctx.beginPath();
    ctx.ellipse(0, -11, 9, 10, 0, 0, 7);
    ctx.fillStyle = '#6ee04a';
    ctx.fill();
    for (const s of [-1, 1]) {
      ctx.beginPath();
      ctx.ellipse(s * 4, -12, 2.6, 4, s * 0.3, 0, 7);
      ctx.fillStyle = '#1a0a04';
      ctx.fill();
    }
    ctx.beginPath();
    ctx.ellipse(0, 0, 42, 12, 0, 0, 7);
    this.ink(ctx, '#a86af0');
    ctx.beginPath();
    ctx.ellipse(0, -4, 34, 5, 0, 0, 7);
    ctx.fillStyle = 'rgba(255,255,255,.35)';
    ctx.fill();
    for (let i = -2; i < 3; i++)
      this.dot(ctx, i * 15, 3 - Math.abs(i), 3.6, ['#ffe14d', '#5dff8a', '#ff7ac0'][(i + 2 + Math.floor(q.t * 6)) % 3]);
  },
  /* a number between 0 and 1 that belongs to n */
  rnd(n) {
    const v = Math.sin(n * 127.1 + 3.7) * 43758.5;
    return v - Math.floor(v);
  },
  fireworks(ctx, t) {
    ctx.save();
    for (let r = 0; r < 3; r++) {
      const p = t / 1.7 + r / 3,
        n = Math.floor(p) * 3 + r,
        k = p - Math.floor(p),
        x = 110 + this.rnd(n) * 740,
        y = 78 + this.rnd(n + 0.5) * 50,
        col = ['#ff4f9a', '#ffe14d', '#5dff8a', '#35e6ff', '#ff9a3a'][Math.floor(this.rnd(n + 0.2) * 5)];
      if (k < 0.3) {
        ctx.globalAlpha = 0.9;
        this.dot(ctx, x, 200 - ((200 - y) * k) / 0.3, 2.5, '#fff2b0');
        continue;
      }
      const e = (k - 0.3) / 0.7,
        R = 58 * (1 - (1 - e) * (1 - e));
      for (let i = 0; i < 18; i++) {
        const a = i * 0.349,
          m = i % 2 ? 1 : 0.6;
        ctx.globalAlpha = 1 - e;
        this.dot(ctx, x + Math.cos(a) * R * m, y + Math.sin(a) * R * m + e * e * 16, 3.2 - e * 1.4, i % 2 ? col : '#ffffff');
      }
    }
    ctx.restore();
  },
  disco(ctx, t) {
    const x = 480,
      y = 84;
    ctx.save();
    ['#ff4f9a', '#ffe14d', '#5dff8a', '#35e6ff', '#a86af0', '#ff9a3a'].forEach((c, i) => {
      const a = Math.PI / 2 + Math.sin(t * 0.9 + i * 1.05) * 1.35;
      ctx.globalAlpha = 0.24;
      ctx.beginPath();
      ctx.moveTo(x, y);
      ctx.lineTo(x + Math.cos(a - 0.09) * 620, y + Math.sin(a - 0.09) * 620);
      ctx.lineTo(x + Math.cos(a + 0.09) * 620, y + Math.sin(a + 0.09) * 620);
      ctx.closePath();
      ctx.fillStyle = c;
      ctx.fill();
    });
    ctx.globalAlpha = 1;
    ctx.beginPath();
    ctx.moveTo(x, 40);
    ctx.lineTo(x, y - 18);
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(x, y, 19, 0, 7);
    this.ink(ctx, '#c4cede');
    for (let r = -2; r < 3; r++)
      for (let c = -2; c < 3; c++)
        if (r * r + c * c < 7) {
          ctx.fillStyle = ['#ffffff', '#ff9ac8', '#9ae8ff', '#ffe98a'][(r * 3 + c + 12 + Math.floor(t * 5)) % 4];
          ctx.fillRect(x + c * 6.6 - 2.6, y + r * 6.6 - 2.6, 5.2, 5.2);
        }
    ctx.restore();
  },
  snow(ctx, t) {
    const W = CONFIG.W + 2 * CONFIG.VIEW.x;
    ctx.save();
    ctx.fillStyle = '#ffffff';
    for (let i = 0; i < 70; i++) {
      const y = 50 + ((this.rnd(i) * 206 + t * (22 + 20 * this.rnd(i + 0.3))) % 206),
        x = ((this.rnd(i + 0.6) * W + Math.sin(t * 0.8 + i) * 20 + t * 9) % W) - CONFIG.VIEW.x;
      ctx.globalAlpha = Math.min(0.95, (256 - y) / 30);
      ctx.beginPath();
      ctx.arc(x, CONFIG.lift(y), 1.6 + 2 * this.rnd(i + 0.9), 0, 7);
      ctx.fill();
    }
    ctx.restore();
  },
  /* the small sign during a shift: it only covers the HEAT bar */
  drawNote(ctx) {
    const p = this.note;
    if (!p) return;
    const age = (performance.now() - p.t) / 1000;
    if (age > 4.5 || age < 0 || App.screen !== 'playing') {
      this.note = null;
      return;
    }
    const e = this.LIST.find(q => q.id === p.id),
      k = Math.min(1, age / 0.25),
      s = 0.92 * (0.6 + 0.4 * k) * (1 + 0.12 * Math.sin(k * Math.PI));
    ctx.save();
    ctx.globalAlpha = Math.max(0, Math.min(1, age / 0.1, (4.5 - age) / 0.4));
    ctx.translate(672, CONFIG.lift(31));
    ctx.scale(s, s);
    Art.rr(ctx, -222, -29, 444, 58, 18);
    ctx.fillStyle = GUI.gloss(ctx, '#a050e8', -29, 58);
    ctx.fill();
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    GUI.icon(ctx, 'star', -192, 0, 19);
    GUI.fit(ctx, `SURPRISE! ${e.name}`, -162, -11, 21, 365, '#ffe14d', 'left', 5);
    GUI.fit(ctx, this.prize(e), -162, 13, 16.5, 365, '#ffffff', 'left', 4);
    ctx.restore();
  },

  /* ---------- page 2 of the code book ---------- */
  build(ui, app) {
    this.LIST.forEach((e, i) => {
      const [x, y] = Secrets.bookSpot(i);
      if (e.fun && this.has(e.id))
        ui.btn(x + 344, y + 15, 80, 38, this.on(e.id) ? 'ON' : 'OFF', () => this.flip(e.id), this.on(e.id) ? '#39ff88' : '#ffffff', {
          size: 20,
        });
    });
  },
  draw(ctx, TX) {
    GUI.box(ctx, 24, 40, 912, 428, 'SURPRISES', '#ff8a1a');
    this.LIST.forEach((e, i) => {
      const [x, y] = Secrets.bookSpot(i),
        got = this.has(e.id);
      GUI.card(ctx, x, y, 433, 68, got && this.on(e.id));
      GUI.icon(ctx, got ? 'star' : 'help', x + 30, y + 34, 15);
      GUI.fit(ctx, got ? e.name : '? ? ? ? ?', x + 58, y + 20, 20, 270, got ? '#d8560e' : '#a08a68', 'left');
      GUI.fit(ctx, got ? (e.fun ? `Switch: ${e.fun}` : this.prize(e)) : e.hint, x + 58, y + 47, 14.5, got ? 278 : 364, TX, 'left', 0, 600);
      if (got && !e.fun) GUI.icon(ctx, 'check', x + 384, y + 34, 13);
    });
    const n = this.found();
    GUI.fit(ctx, n < 8 ? `${n} of 8 surprises found.` : 'You found all the surprises. Amazing!', 480, 404, 22, 760, '#d8560e', 'center');
    GUI.fit(ctx, 'Some unlock a switch that you can use as often as you like, just for fun.', 480, 436, 17, 760, TX, 'center', 0, 600);
  },
};
