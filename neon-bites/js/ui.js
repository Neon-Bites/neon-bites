/* =====================================================================
   UI – HUD, screens (title, results, upgrades, pause) and buttons.
   Buttons are plain objects {x,y,w,h,label,onTap}; input.js hit-tests them.
   ===================================================================== */
const UI = {
  buttons: [],
  clock(sec) {
    const s = Math.ceil(sec);
    return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
  },
  btn(x, y, w, h, label, onTap, color = CONFIG.COLORS.pink, opts = {}) {
    this.buttons.push({ x, y, w, h, label, onTap, color, ...opts });
  },
  /* the red button at the right end of the bar */
  barBtn(right, w, label, onTap, opts) {
    const z = CONFIG.barZoom();
    this.btn(CONFIG.W - right * z, CONFIG.lift(7), w * z, 40 * z, label, onTap, '#ff5a4a', opts);
  },
  openT: 0, // when this screen opened (windows pop in)
  mouse: null, // mouse position on a PC, for the highlight
  press: null, // last tap, for the little squash
  /* Menus grow on squarer screens (tablets) as far as their width allows. 1 = the size on a phone. */
  WIDE: { welcome: 1.3, tutdone: 1.3, settings: 1.34, confirmReset: 1.34, confirmQuit: 1.34, code: 1.34, levels: 1.22, title: 1.05 },
  zoom() {
    if (['map', 'playing', 'tutorial', 'loading'].includes(App.screen)) return 1;
    const most = App.screen === 'levels' && Save.data.unlocked > 10 ? 1.05 : this.WIDE[App.screen] || 1.03; // 1.05: room for the page arrows
    return Math.min(1 + CONFIG.VIEW.y * 0.004, most);
  },
  /* a finger on the screen -> the place in the menu it touches */
  px(x) {
    return CONFIG.W / 2 + (x - CONFIG.W / 2) / this.zoom();
  },
  py(y) {
    return CONFIG.H / 2 + (y - CONFIG.H / 2) / this.zoom();
  },
  render(ctx, app, t) {
    const POP = [
        'levels',
        'upgrades',
        'regulars',
        'reviews',
        'code',
        'book',
        'cheats',
        'shop',
        'styles',
        'awards',
        'daily',
        'missions',
        'settings',
        'paused',
        'howto',
        'confirmReset',
        'confirmQuit',
        'results',
        'welcome',
        'tutdone',
      ],
      age = Math.max(0, performance.now() - this.openT) / 1000;
    this.age = age;
    if (POP.includes(app.screen)) GUI.tint(ctx);
    ctx.save();
    const z = this.zoom();
    if (z > 1) {
      ctx.translate(CONFIG.W / 2, CONFIG.H / 2);
      ctx.scale(z, z);
      ctx.translate(-CONFIG.W / 2, -CONFIG.H / 2);
    }
    if (POP.includes(app.screen) && age < 0.3) {
      // windows bounce open
      const k = age / 0.3 - 1,
        s = 0.8 + 0.2 * (1 + 2.7 * k * k * k + 1.7 * k * k);
      ctx.globalAlpha = Math.min(1, age / 0.1);
      ctx.translate(CONFIG.W / 2, CONFIG.H / 2);
      ctx.scale(s, s);
      ctx.translate(-CONFIG.W / 2, -CONFIG.H / 2);
    }
    this.drawScreen(ctx, app, t);
    this.drawButtons(ctx, t);
    if (app.screen === 'map' && this.mapT < 5.5 && !this.shopCard) {
      // a short hint on top of everything
      ctx.globalAlpha = Math.min(1, (5.5 - this.mapT) * 1.5);
      Art.rr(ctx, 260, 66, 440, 34, 17);
      ctx.fillStyle = 'rgba(80,34,6,.88)';
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = '#ffb84a';
      ctx.stroke();
      GUI.fit(ctx, 'Tap a restaurant to buy it. Drag to move. Pinch or scroll to zoom.', 480, 83, 17.5, 415, '#ffffff', 'center', 0, 600);
    }
    ctx.restore();
    Secrets.drawParty(ctx);
    Secrets.drawPaper(ctx);
    Eggs.drawNote(ctx);
    const m = this.mouse;
    canvas.style.cursor = m && this.hit(this.px(m[0]), this.py(m[1])) ? 'pointer' : 'default';
  },
  drawButtons(ctx, t) {
    const now = performance.now(),
      mouse = this.mouse && [this.px(this.mouse[0]), this.py(this.mouse[1])],
      over = (b, p) => p && p[0] >= b.x && p[0] <= b.x + b.w && p[1] >= b.y && p[1] <= b.y + b.h;
    for (const b of this.buttons) {
      if (b.arrow) {
        this.drawArrow(ctx, b);
        continue;
      }
      const squash = this.press && now - this.press[2] < 130 && over(b, this.press),
        hot = !b.disabled && over(b, mouse),
        k = squash ? 0.92 : hot ? 1.035 : b.pulse ? 1 + 0.02 * Math.sin(t * 4) : 1;
      ctx.save();
      ctx.translate(b.x + b.w / 2, b.y + b.h / 2);
      ctx.scale(k, k);
      ctx.translate(-b.x - b.w / 2, -b.y - b.h / 2);
      if (b.draw) b.draw(ctx, b);
      else Art.button(ctx, b.x, b.y, b.w, b.h, b.label, b.size || 26, b.color, b.disabled, b);
      if (b.alert && App.screen === 'map') this.drawAlert(ctx, b, t); // on the map the arrows and signs go over it
      ctx.restore();
    }
    if (App.screen !== 'map') for (const b of this.buttons) if (b.alert) this.drawAlert(ctx, b, t);
  },
  drawAlert(ctx, b, t) {
    const s = Math.max(17, Math.min(26, b.h * 0.55));
    GUI.alert(ctx, b.x + b.w - 5, b.y + 4, t, s);
  },
  /* Topmost button under a point. Greyed-out map arrows still count, so a tap never lands on a shop's BUY button behind them. */
  hit(x, y) {
    const list = [...this.buttons].reverse().filter(b => !b.disabled || b.arrow),
      on = p => list.find(b => (!p || b.pad) && x >= b.x - p && x <= b.x + b.w + p && y >= b.y - p && y <= b.y + b.h + p);
    return on(0) || on(12); // small buttons (pad) also feel taps just beside them
  },
  tap(x, y) {
    const b = this.hit(x, y);
    if (!b || b.arrow) return false;
    this.press = [x, y, performance.now()];
    Sfx.play('tap');
    b.onTap();
    return true;
  },
  drawArrow(ctx, b) {
    const [dx, dy] = b.arrow,
      h = App.hold,
      down = h && !b.disabled && (dx ? h.dx === dx : h.dy === dy),
      k = down ? 0.92 : 1;
    ctx.save();
    if (b.disabled) ctx.globalAlpha = 0.4;
    ctx.translate(b.x + b.w / 2, b.y + b.h / 2);
    ctx.scale(k, k);
    Art.button(ctx, -b.w / 2, -b.h / 2, b.w, b.h, '', 10, b.color, b.disabled);
    ctx.translate(0, -3);
    ctx.rotate(Math.atan2(dy, dx));
    ctx.beginPath();
    ctx.moveTo(13, 0);
    ctx.lineTo(-10, -17);
    ctx.lineTo(-10, 17);
    ctx.closePath();
    ctx.lineJoin = 'round';
    ctx.lineWidth = 9;
    ctx.strokeStyle = '#5a2a0a';
    ctx.stroke();
    ctx.lineWidth = 3;
    ctx.strokeStyle = ctx.fillStyle = '#ffffff';
    ctx.stroke();
    ctx.fill();
    ctx.restore();
  },

  /* ---------- HUD during a level ---------- */
  hud(ctx, g, t) {
    const z = CONFIG.barZoom(); // at the very top of the screen, and bigger on tablets
    ctx.save();
    ctx.translate(0, -CONFIG.VIEW.y);
    ctx.scale(z, z);
    this.drawBar(ctx, g, t, CONFIG.W / z);
    ctx.restore();
  },
  drawBar(ctx, g, t, W) {
    const V = CONFIG.VIEW,
      row = 27,
      ex = V.x > 0 ? V.x + 30 : 0,
      bar = (d, y, h, r) => Art.rr(ctx, d - ex, y, W - 2 * d + 2 * ex, h, r); // on long screens the bar runs from edge to edge
    GUI.shade(ctx, 8, 3, () => {
      bar(6, 5, 44, 20);
      ctx.fillStyle = '#e07a14';
      ctx.fill();
    });
    bar(6, 5, 44, 20);
    ctx.fillStyle = Art.lin(ctx, 0, 5, 0, 49, [
      [0, '#ffd27a'],
      [0.5, '#ffa53a'],
      [0.54, '#f89428'],
      [1, '#e67818'],
    ]);
    ctx.fill();
    bar(10, 8.5, 37, 16);
    ctx.lineWidth = 2;
    ctx.strokeStyle = 'rgba(255,255,255,.5)';
    ctx.stroke();
    bar(6, 5, 44, 20);
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    // level badge
    ctx.beginPath();
    ctx.arc(32, row, 21, 0, 7);
    ctx.fillStyle = GUI.gloss(ctx, '#2a9cf0', 6, 42);
    ctx.fill();
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(32, row, 17, 0, 7);
    ctx.lineWidth = 2;
    ctx.strokeStyle = 'rgba(255,255,255,.6)';
    ctx.stroke();
    Art.text(ctx, 'LEVEL', 32, row - 9, 8.5, '#ffffff', 'center', 2, 900);
    GUI.fit(ctx, `${g.level}`, 32, row + 5, 21, 28, '#ffffff', 'center', 4);
    // coins: the bar runs up to the 3-star amount, with a star at each step
    const was = g.shown || 0;
    g.shown = Math.abs(g.earned - was) < 0.6 ? g.earned : was + (g.earned - was) * 0.14;
    const x0 = 80,
      bw = 232,
      S = CONFIG.starsAt,
      q = g.shown / g.target,
      full =
        q < S[0] ? (q / S[0]) * 0.62 : q < S[1] ? 0.62 + (0.19 * (q - S[0])) / (S[1] - S[0]) : 0.81 + (0.19 * (q - S[1])) / (S[2] - S[1]),
      pass = g.earned >= g.target;
    GUI.bar(ctx, x0, row - 13, bw, 26, full, pass ? '#4cc832' : '#ffb81e');
    GUI.icon(ctx, 'coin', x0, row, 18 * (g.shown !== g.earned ? 1.12 : 1));
    Art.text(ctx, GUI.num(g.shown), x0 + 26, row + 1, 19, '#ffffff', 'left', 4, 900);
    const tx = x0 + 32 + GUI.width(ctx, GUI.num(g.shown), 19);
    if (tx < x0 + 112) GUI.fit(ctx, `/ ${GUI.num(g.target)}`, tx, row + 2, 14, x0 + 122 - tx, '#ffe9c4', 'left', 3); // no room for it next to a huge number
    CONFIG.starsAt.forEach((k, i) => {
      const on = g.earned >= k * g.target;
      GUI.icon(ctx, 'star', x0 + 2 + (bw - 12) * [0.62, 0.81, 1][i], row - 1, on ? 13 + Math.sin(t * 5 + i) : 11, !on);
    });
    Boosts.drawSign(ctx, t, g);
    // time
    const low = g.time < 15,
      beat = low ? 1 + 0.08 * Math.sin(t * 12) : 1;
    GUI.bar(ctx, 346, row - 13, 92, 26, low || g.rush ? 1 : 0, low ? '#e8382c' : '#d8309a');
    GUI.icon(ctx, 'clock', 348, row, 18 * beat);
    Art.text(ctx, UI.clock(g.time), 400, row + 1, 19, '#ffffff', 'center', 4, 900);
    // heat, turning into fever
    const gx = 468,
      gw = W - 76 - gx,
      hot = g.fever > 0,
      grad = Art.lin(
        ctx,
        gx,
        0,
        gx + gw,
        0,
        hot
          ? [
              [0, '#ff4fa0'],
              [(t * 0.7) % 1, '#ffd23f'],
              [1, '#ff4fa0'],
            ]
          : [
              [0, '#ffd23f'],
              [0.6, '#ff8a1a'],
              [1, '#ff3a3a'],
            ],
      );
    GUI.bar(ctx, gx, row - 13, gw, 26, g.heat / 100, grad);
    GUI.icon(ctx, 'flame', gx + 2, row - 1, hot ? 21 + 2 * Math.sin(t * 12) : 18);
    const combo = g.combo > 0,
      mid = gx + (gw - (combo ? 96 : 0)) / 2 + 8;
    GUI.fit(
      ctx,
      hot ? `FEVER! DOUBLE TIPS  ${Math.ceil(g.fever)}s` : 'HEAT',
      mid,
      row + 1,
      hot ? 17 : 15,
      gw - (combo ? 140 : 50),
      '#ffffff',
      'center',
      4,
    );
    if (combo) {
      const mult = Math.min(g.comboMax, 1 + g.combo * g.comboStep),
        cx = gx + gw - 94,
        k = Math.max(0, Math.min(1, g.comboT / CONFIG.COMBO_WINDOW)); // the line runs out with the combo time
      Art.rr(ctx, cx, row - 12, 92, 24, 12);
      ctx.fillStyle = GUI.gloss(ctx, '#ff4f9a', row - 12, 24);
      ctx.fill();
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      GUI.fit(ctx, `COMBO x${mult.toFixed(2).replace(/0$/, '')}`, cx + 46, row - 1, 14, 82, '#ffffff', 'center', 3);
      ctx.fillStyle = '#ffe45a';
      ctx.fillRect(cx + 12, row + 7, 68 * k, 2.5);
    }
  },

  /* ---------- screens ---------- */
  build(app) {
    this.buttons = [];
    const C = CONFIG.COLORS,
      W = CONFIG.W,
      H = CONFIG.H;
    const col = 600,
      cw = 300; // right-hand button column used by most menus
    switch (app.screen) {
      case 'title': {
        Awards.check();
        this.btn(col, 78, cw, 84, 'PLAY', () => app.loadLevel(Save.data.unlocked), C.green, {
          size: 40,
          icon: 'play',
          iconSize: 22,
          sub: `LEVEL ${Save.data.unlocked}`,
          pulse: true,
        });
        [
          ['MAP', 'map', C.yellow, () => app.openMap(), this.canBuyShop()],
          ['UPGRADES', 'upgrade', C.cyan, () => app.go('upgrades'), this.canUpgrade()],
          [
            'LEVELS',
            'levels',
            '#a86af0',
            () => {
              this.page = Math.floor((Save.data.unlocked - 1) / 12);
              app.go('levels');
            },
          ],
        ].forEach(([l, icon, c, f, alert], i) => this.btn(col + i * 103, 174, 94, 92, l, f, c, { size: 17, icon, tile: true, alert }));
        Object.entries(CONFIG.DIFFICULTY).forEach(([k, d], i) => {
          const on = CONFIG.diff() === d;
          this.btn(
            col + 14 + i * 92,
            312,
            88,
            38,
            d.label,
            () => {
              Save.data.difficulty = k;
              CONFIG.useShop(Save.data.shop);
              Save.write();
              this.build(app);
            },
            on ? [C.green, C.yellow, C.red][i] : '#ffffff',
            { size: 17 },
          );
        });
        this.btn(col, 402, 90, 52, 'SHOP', () => app.go('shop'), '#ff8a1a', { size: 20, icon: 'coin', iconSize: 13 });
        this.btn(col + 96, 402, 96, 52, 'STYLES', () => Styles.open(app), '#a86af0', {
          size: 18,
          icon: 'star',
          iconSize: 12,
          alert: !Save.data.styled,
        });
        this.btn(
          col + 198,
          402,
          102,
          52,
          'REGULARS',
          () => {
            this.friend = -1;
            app.go('regulars');
          },
          C.pink,
          { size: 15, icon: 'heart', iconSize: 11, alert: Regulars.news() },
        );
        this.btn(
          col,
          462,
          162,
          46,
          'ACHIEVEMENTS',
          () => {
            Awards.check();
            app.go('awards');
          },
          C.yellow,
          { size: 17, icon: 'trophy', iconSize: 13, alert: Awards.ready() },
        );
        this.btn(col + 170, 462, 130, 46, 'TUTORIAL', () => Tutorial.start(), C.cyan, { size: 19, icon: 'help' });
        this.btn(169, 336, 262, 34, 'WHAT CUSTOMERS THINK', () => Reviews.open(app), '#ffffff', { draw: this.drawNothing }); // the stars under the name
        this.btn(24, 478, 54, 54, '', () => this.openSettings(app), C.cyan, { icon: 'gear', round: true, alert: Secrets.news() });
        this.btn(24, 354, 130, 52, 'MISSIONS', () => Missions.open(app, 'title'), '#12a8a0', {
          size: 17,
          icon: 'mission',
          iconSize: 15,
          alert: Missions.anyReady(),
        });
        this.btn(24, 414, 130, 52, 'TODAY', () => app.go('daily'), '#a86af0', {
          size: 22,
          icon: 'gift',
          iconSize: 17,
          alert: Daily.news(),
        });
        this.btn(90, 485, 104, 42, 'RESET', () => app.go('confirmReset'), '#ffffff', { size: 17, icon: 'retry' });
        break;
      }
      case 'map': {
        if (this.shopCard) {
          this.buildCard(app);
          break;
        }
        const V = CONFIG.VIEW,
          ex = CONFIG.edgeX(),
          top = -V.y,
          low = H + V.y; // the buttons sit at the edges of the screen
        this.setSigns();
        for (const [id, sh] of this.shopList()) {
          if (!this.signLevel(id, sh)) continue;
          const own = Save.owns(id),
            cur = Save.data.shop === id,
            can = Save.data.coins >= sh.cost;
          const k = this.tagScale,
            x = (sh.map.x - this.mapX) * this.mapZ - 54 * k,
            y = (sh.map.y - this.mapY) * this.mapZ + 27 * this.mapZ + 39 * k;
          if (x < -108 * k - V.x || x > W + V.x || y < -36 * k - V.y || y > H + V.y || (y < 62 - V.y && (x < 310 - ex || x > W - 300 + ex)))
            continue; // off the screen, or behind the title and coins
          const label = cur ? 'HERE' : own ? 'GO' : `${can ? 'BUY ' : ''}${CONFIG.CURRENCY}${GUI.num(sh.cost)}`;
          this.btn(
            x,
            y,
            108 * k,
            34 * k,
            label,
            () => {
              if (own) {
                if (!cur) Save.switchShop(id);
                app.go('title');
              } else this.openCard(id);
            },
            cur ? C.green : own ? C.cyan : can ? C.yellow : '#b5a999',
            { size: 18 * k, alert: !own && can, pad: true },
          );
        }
        this.btn(20 - ex, low - 64, 150, 50, 'BACK', () => app.go('title'), '#ffffff', { size: 21, icon: 'back' });
        const arrow = (x, y, w, h, dx, dy, end) => this.btn(x, y, w, h, '', null, C.yellow, { arrow: [dx, dy], disabled: end });
        const [x0, y0] = this.clampMap(-1e9, -1e9),
          [x1, y1] = this.clampMap(1e9, 1e9);
        arrow(10 - ex, 228, 60, 84, -1, 0, this.mapX <= x0 + 0.01);
        arrow(W - 70 + ex, 228, 60, 84, 1, 0, this.mapX >= x1 - 0.01);
        arrow(W / 2 - 42, top + 8, 84, 56, 0, -1, this.mapY <= y0 + 0.01);
        arrow(W / 2 - 42, low - 64, 84, 56, 0, 1, this.mapY >= y1 - 0.01);
        const goal = this.nextShop(); // what you are saving up for; tap it to see it
        if (goal)
          this.btn(180 - ex, low - 62, 248, 48, '', () => this.openCard(goal), C.yellow, {
            draw: this.drawGoal,
            goal,
            alert: Save.data.coins >= CONFIG.SHOPS[goal].cost,
          });
        const z = (this.zoomGoal || { z: this.mapZ }).z;
        this.btn(W - 148 + ex, low - 68, 64, 56, '', () => this.zoomMap(1 / 1.35), C.cyan, {
          icon: 'minus',
          disabled: z <= this.minZoom + 0.001,
        });
        this.btn(W - 78 + ex, low - 68, 64, 56, '', () => this.zoomMap(1.35), C.cyan, {
          icon: 'plus',
          disabled: z >= this.MAX_ZOOM - 0.001,
        });
        break;
      }
      case 'welcome':
        this.btn(436, 346, 198, 58, 'SHOW ME HOW', () => Tutorial.start(), C.green, { size: 21, icon: 'play', pulse: true });
        this.btn(646, 346, 100, 58, 'SKIP', () => Tutorial.skip(), '#ffffff', { size: 21 });
        break;
      case 'tutorial':
        this.barBtn(66, 56, 'SKIP', () => Tutorial.skip(), { size: 16 * CONFIG.barZoom() });
        break;
      case 'tutdone':
        this.btn(426, 332, 328, 54, `PLAY LEVEL ${Save.data.unlocked}`, () => app.loadLevel(Save.data.unlocked), C.green, {
          size: 24,
          icon: 'play',
          pulse: true,
        });
        this.btn(426, 394, 166, 48, 'TRIAL AGAIN', () => Tutorial.start(true), C.yellow, { size: 18, icon: 'retry' });
        this.btn(600, 394, 154, 48, 'MAIN MENU', () => app.go('title'), '#ffffff', { size: 18, icon: 'home' });
        break;
      case 'daily':
        Daily.build(this, app);
        break;
      case 'missions':
        Missions.build(this, app);
        break;
      case 'reviews':
        Reviews.build(this, app);
        break;
      case 'code':
        Secrets.build(this, app);
        break;
      case 'book':
        Secrets.buildBook(this, app);
        break;
      case 'cheats':
        Secrets.buildCheats(this, app);
        break;
      case 'styles':
        Styles.build(this, app);
        break;
      case 'awards':
        Awards.TIERS.forEach((T, i) =>
          this.btn(
            168 + i * 212,
            88,
            200,
            38,
            T.name,
            () => {
              this.awardTab = i;
              this.build(app);
            },
            i === this.awardTab ? T.color : '#ffffff',
            { size: 20, alert: i !== this.awardTab && Awards.readyIn(i) },
          ),
        );
        Awards.LIST.filter(a => a.tier === this.awardTab).forEach((a, i) => {
          if (Awards.state(a) === 1)
            this.btn(
              42 + (i % 3) * 296 + 12,
              134 + Math.floor(i / 3) * 122 + 76,
              262,
              34,
              'GET PRIZE',
              () => {
                if (Awards.claim(a)) {
                  Sfx.play('award');
                  this.build(app);
                }
              },
              C.green,
              { size: 19, icon: 'trophy', pulse: true },
            );
        });
        Boosts.PRIZES.forEach((b, i) => {
          const on = Save.data.armed === b.key;
          this.btn(
            42 + i * 443 + 332,
            394,
            90,
            40,
            on ? 'ON' : 'USE',
            () => {
              Boosts.toggle(b.key);
              this.build(app);
            },
            on ? C.green : C.yellow,
            { size: 20, disabled: !Boosts.have(b.key) },
          );
        });
        this.btn(370, 478, 220, 52, 'BACK', () => app.go('title'), '#ffffff', { size: 23, icon: 'back' });
        break;
      case 'shop':
        Boosts.ITEMS.forEach((b, i) => {
          const full = Boosts.have(b.key) >= Boosts.MAX;
          this.btn(
            78 + i * 280,
            288,
            244,
            42,
            full ? 'FULL' : GUI.num(Boosts.cost(b)),
            () => {
              if (Boosts.buy(b)) {
                Sfx.play('cash');
                this.build(app);
              }
            },
            C.green,
            { disabled: !Boosts.canBuy(b), size: 24, icon: full ? 'check' : 'coin' },
          );
        });
        this.btn(370, 404, 220, 52, 'BACK', () => app.go('title'), '#ffffff', { size: 23, icon: 'back' });
        break;
      case 'regulars':
        if (this.friend >= 0) {
          this.btn(
            370,
            444,
            220,
            52,
            'BACK',
            () => {
              this.friend = -1;
              this.build(app);
            },
            '#ffffff',
            { size: 23, icon: 'back' },
          );
          break;
        }
        Regulars.here().forEach((i, k) => {
          const r = Regulars.LIST[i];
          if (Regulars.visits(i))
            this.btn(
              42 + (k % 3) * 296,
              76 + Math.floor(k / 3) * 96,
              286,
              90,
              r.name,
              () => {
                this.friend = i;
                Regulars.read(i);
                this.build(app);
              },
              '#ffffff',
              { draw: this.drawNothing, alert: Regulars.fresh(i) },
            );
        });
        this.btn(370, 478, 220, 52, 'BACK', () => app.go('title'), '#ffffff', { size: 23, icon: 'back' });
        break;
      case 'confirmReset':
        this.btn(
          300,
          318,
          172,
          60,
          'ERASE',
          () => {
            Save.reset();
            app.go('title');
          },
          C.red,
          { size: 24, icon: 'trash' },
        );
        this.btn(488, 318, 172, 60, 'KEEP', () => app.go('title'), C.green, { size: 24, icon: 'check' });
        break;
      case 'levels': {
        const pages = Math.max(1, Math.ceil((Save.data.unlocked + 2) / 12));
        this.page = Math.max(0, Math.min(pages - 1, this.page));
        for (let i = 0; i < 12; i++) {
          const lv = this.page * 12 + i + 1,
            x = 126 + (i % 6) * 120,
            y = 128 + Math.floor(i / 6) * 146,
            open = lv <= Save.data.unlocked;
          this.btn(x, y, 108, 128, `${lv}`, () => app.loadLevel(lv), lv === Save.data.unlocked ? C.green : '#ffb31a', {
            disabled: !open,
            stars: Save.data.stars[lv] || 0,
            draw: this.drawLevel,
            pulse: lv === Save.data.unlocked,
          });
        }
        if (this.page > 0)
          this.btn(
            34,
            240,
            56,
            56,
            '',
            () => {
              this.page--;
              this.build(app);
            },
            C.cyan,
            { icon: 'prev', round: true },
          );
        if (this.page < pages - 1)
          this.btn(
            W - 90,
            240,
            56,
            56,
            '',
            () => {
              this.page++;
              this.build(app);
            },
            C.cyan,
            { icon: 'next', round: true },
          );
        this.btn(380, 456, 200, 54, 'BACK', () => app.go('title'), '#ffffff', { size: 24, icon: 'back' });
        break;
      }
      case 'playing':
        this.barBtn(60, 48, '', () => app.go('paused'), { icon: 'pause' });
        break;
      case 'paused':
        this.btn(330, 184, 300, 66, 'RESUME', () => app.go('playing'), C.green, { size: 30, icon: 'play', pulse: true });
        this.btn(330, 260, 300, 52, 'RESTART LEVEL', () => app.loadLevel(app.game.level, app.game.twist !== ''), C.yellow, {
          size: 22,
          icon: 'retry',
        });
        this.btn(330, 322, 300, 52, 'HOW TO PLAY', () => app.go('howto'), C.cyan, { size: 22, icon: 'help' });
        this.btn(330, 384, 146, 52, 'SETTINGS', () => this.openSettings(app), '#a86af0', { size: 18, icon: 'gear' });
        this.btn(484, 384, 146, 52, 'MAIN MENU', () => app.go('confirmQuit'), C.pink, { size: 18, icon: 'home' });
        break;
      case 'settings':
        this.btn(
          618,
          196,
          92,
          48,
          Sfx.musicOff ? 'OFF' : 'ON',
          () => {
            Save.flipMusic();
            this.build(app);
          },
          Sfx.musicOff ? '#ffffff' : C.green,
          { size: 22 },
        );
        this.btn(
          618,
          306,
          92,
          48,
          Sfx.muted ? 'OFF' : 'ON',
          () => {
            Save.flipSound();
            this.build(app);
            Sfx.play('ding');
          },
          Sfx.muted ? '#ffffff' : C.green,
          { size: 22 },
        );
        this.btn(app.from === 'title' ? 254 : 370, 410, 220, 54, 'BACK', () => app.go(app.from), '#ffffff', { size: 24, icon: 'back' });
        if (app.from === 'title')
          this.btn(486, 410, 220, 54, 'SECRET CODE', () => Secrets.open(app), '#a86af0', { size: 21, icon: 'lock', alert: Secrets.news() });
        break;
      case 'confirmQuit':
        this.btn(262, 318, 210, 60, 'MAIN MENU', () => app.go('title'), C.pink, { size: 22, icon: 'home' });
        this.btn(488, 318, 210, 60, 'KEEP PLAYING', () => app.go('paused'), C.green, { size: 21, icon: 'play' });
        break;
      case 'howto':
        this.btn(380, 474, 200, 52, 'BACK', () => app.go('paused'), '#ffffff', { size: 24, icon: 'back' });
        break;
      case 'results': {
        const g = app.game,
          won = g.earned >= g.target;
        let y = won ? 112 : 142;
        if (won) {
          this.btn(622, y, 264, 76, 'NEXT LEVEL', () => app.loadLevel(g.level + 1), C.green, { size: 28, icon: 'play', pulse: true });
          y += 90;
        }
        this.btn(622, y, 264, 64, 'PLAY AGAIN', () => app.loadLevel(g.level, g.twist !== '' && !won), C.yellow, {
          size: 24,
          icon: 'retry',
          pulse: !won,
        });
        y += 78;
        this.btn(622, y, 264, 64, 'UPGRADES', () => app.go('upgrades'), C.cyan, { size: 24, icon: 'upgrade', alert: this.canUpgrade() });
        y += 78;
        const prize = Missions.anyReady();
        this.btn(622, y, prize ? 128 : 264, 54, prize ? 'MENU' : 'MAIN MENU', () => app.go('title'), '#ffffff', {
          size: 20,
          icon: 'home',
          alert: this.canBuyShop() || Awards.ready(),
        });
        if (prize)
          this.btn(758, y, 128, 54, 'MISSION', () => Missions.open(app, 'results'), '#12a8a0', {
            size: 16,
            icon: 'mission',
            iconSize: 13,
            alert: true,
            pulse: true,
          });
        break;
      }
      case 'upgrades': {
        CONFIG.shopUpgrades().forEach(([key, u], i) => {
          const lvl = Save.upg(key),
            max = lvl >= u.costs.length,
            cost = u.costs[lvl];
          if (max || CONFIG.barred(key)) return; // finished upgrades show a MAX badge instead
          const [x, y, w] = this.upgSpot(i);
          this.btn(
            x + w - 122,
            y + 40,
            114,
            30,
            GUI.num(cost),
            () => {
              Save.data.coins -= cost;
              Save.setUpg(key, lvl + 1);
              Sfx.play('cash');
              this.build(app);
            },
            C.green,
            { disabled: Save.data.coins < cost, size: 20, icon: 'coin', alert: Save.data.coins >= cost },
          );
        });
        this.btn(
          370,
          478,
          220,
          52,
          app.game && app.game.over ? 'CONTINUE' : 'BACK',
          () => (app.game && app.game.over ? app.go('results') : app.go('title')),
          '#ffffff',
          { size: 23, icon: app.game && app.game.over ? 'play' : 'back' },
        );
        break;
      }
    }
  },

  /* ---------- settings: two sliders, for music and for sounds ---------- */
  SL: { x: 306, w: 288, music: 222, sound: 332 }, // where the sliders are
  slide: '', // the slider under the finger: '', 'music' or 'sound'
  openSettings(app) {
    app.from = app.screen;
    app.go('settings');
  },
  grab(x, y) {
    const S = this.SL;
    if (x < S.x - 22 || x > S.x + S.w + 16) return false;
    this.slide = Math.abs(y - S.music) < 26 ? 'music' : Math.abs(y - S.sound) < 26 ? 'sound' : '';
    if (!this.slide) return false;
    this.slideTo(x);
    return true;
  },
  slideTo(x) {
    const S = this.SL;
    Save.setVol(this.slide === 'music', Math.round(Math.max(0, Math.min(1, (x - S.x) / S.w)) * 20) / 20);
    this.build(App);
  },
  letGo() {
    if (!this.slide) return;
    if (this.slide === 'sound') Sfx.play('ding');
    this.slide = '';
    Save.keepSound();
  },
  drawSettings(ctx, TX) {
    GUI.box(ctx, 216, 118, 528, 270, 'SETTINGS', '#a050e8');
    const S = this.SL;
    for (const [name, key, y, v, off, on, no] of [
      ['MUSIC', 'music', S.music, Sfx.musicVol, Sfx.musicOff, 'music', 'nomusic'],
      ['SOUND EFFECTS', 'sound', S.sound, Sfx.soundVol, Sfx.muted, 'sound', 'mute'],
    ]) {
      ctx.beginPath();
      ctx.arc(262, y - 6, 24, 0, 7);
      ctx.fillStyle = GUI.gloss(ctx, off ? '#b5a999' : '#2a9cf0', y - 30, 48);
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      GUI.icon(ctx, off ? no : on, 262, y - 6, 15);
      Art.text(ctx, name, S.x, y - 32, 19, '#d8560e', 'left', 0, 900);
      Art.text(ctx, off ? 'OFF' : `${Math.round(v * 100)}%`, S.x + S.w, y - 32, 19, off ? '#a07a50' : TX, 'right', 0, 900);
      const k = off ? 0 : v;
      GUI.bar(ctx, S.x - 8, y - 9, S.w + 16, 18, (k * S.w + 8) / (S.w + 16), off ? '#b5a999' : '#4cc832');
      const x = S.x + k * S.w,
        r = this.slide === key ? 18 : 16;
      ctx.beginPath();
      ctx.arc(x, y, r, 0, 7);
      ctx.fillStyle = GUI.gloss(ctx, '#ffb31a', y - r, 2 * r);
      ctx.fill();
      ctx.lineWidth = 3.5;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
    }
  },

  awardTab: 0, // EASY, MEDIUM or HARD achievements
  page: 0, // which dozen of levels is showing
  upgSpot: i => [i > 11 ? 164 + (i - 12) * 346 : 42 + (i % 3) * 296, 73 + Math.floor(i / 3) * 77, 286], // x, y, width (the last two: one OR the other)
  UPG_ICONS: {
    speed: 'bolt',
    server: 'main',
    chef: 'flame',
    plates: 'plate',
    value: 'coin',
    refill: 'soda',
    patience: 'heart',
    tips: 'jar',
    nonstick: 'pan',
    fever: 'flame',
    keepwarm: 'clock',
    autobin: 'trash',
    pay: 'happy',
  },

  drawLevel(ctx, b) {
    Art.button(ctx, b.x, b.y, b.w, b.h, '', 10, b.color, b.disabled);
    const cx = b.x + b.w / 2;
    if (b.disabled) {
      GUI.icon(ctx, 'lock', cx, b.y + 48, 26);
      Art.text(ctx, b.label, cx, b.y + 96, 24, '#ffffff', 'center', 5, 900);
      return;
    }
    Art.text(ctx, b.label, cx, b.y + 50, 48, '#ffffff', 'center', 8, 900);
    Art.rr(ctx, b.x + 9, b.y + 84, b.w - 18, 30, 15);
    ctx.fillStyle = 'rgba(90,42,10,.35)';
    ctx.fill();
    for (let i = 0; i < 3; i++) GUI.icon(ctx, 'star', cx + (i - 1) * 28, b.y + 99, 13, i >= b.stars);
  },

  /* Everything on a screen that isn't a button. */
  drawScreen(ctx, app, t) {
    const W = CONFIG.W,
      INK = GUI.INK,
      age = this.age,
      TX = '#6a3410',
      left = 300;
    /* the counters sit in the top corner of the screen, also when the menu is bigger */
    const corner = f => {
      const z = this.zoom();
      ctx.save();
      ctx.translate(W / 2, CONFIG.H / 2);
      ctx.scale(1 / z, 1 / z);
      ctx.translate(-W / 2, -CONFIG.H / 2 - CONFIG.VIEW.y);
      f();
      ctx.restore();
    };
    const coins = () => corner(() => GUI.chip(ctx, W - 176, 12, 156, 'coin', GUI.num(Save.data.coins)));
    switch (app.screen) {
      case 'title': {
        const sh = CONFIG.shop(),
          d = CONFIG.diff();
        Eggs.drawBall(ctx);
        GUI.logo(ctx, left, 104 + Math.sin(t * 1.6) * 4, t);
        // wooden sign with the shop's name
        const w = Math.max(300, GUI.width(ctx, sh.name.toUpperCase(), 30) + 70, GUI.width(ctx, sh.tagline, 18, 600) + 50);
        GUI.shade(ctx, 8, 4, () => {
          Art.rr(ctx, left - w / 2, 268, w, 74, 18);
          ctx.fillStyle = '#c9661c';
          ctx.fill();
        });
        Art.rr(ctx, left - w / 2, 268, w, 74, 18);
        ctx.fillStyle = Art.lin(ctx, 0, 268, 0, 342, [
          [0, '#ffc65c'],
          [1, '#e67818'],
        ]);
        ctx.fill();
        ctx.lineWidth = 3.5;
        ctx.strokeStyle = INK;
        ctx.stroke();
        Art.rr(ctx, left - w / 2 + 6, 274, w - 12, 36, 12);
        ctx.fillStyle = GUI.gloss(ctx, sh.color, 274, 36);
        ctx.fill();
        Art.text(ctx, sh.name.toUpperCase(), left, 293, 27, '#ffffff', 'center', 7, 900);
        Art.text(ctx, sh.tagline, left, 326, 17.5, '#5a2408', 'center', 0, 600);
        for (const [x, rx] of [
          [left - 50, 70],
          [left + 88, 40],
        ]) {
          ctx.beginPath();
          ctx.ellipse(x, 456, rx, 12, 0, 0, 7);
          ctx.fillStyle = 'rgba(90,50,10,.28)';
          ctx.fill();
        }
        Art.food(ctx, sh.main, left - 50, 424, 1.18);
        Art.food(ctx, 'soda', left + 88, 430, 1.1);
        Reviews.drawPill(ctx, left, 353); // after the food: tall dishes must not cover the stars
        // counters and the difficulty box
        coins();
        corner(() =>
          GUI.chip(
            ctx,
            W - 304,
            12,
            112,
            'star',
            Object.values(Save.data.stars).reduce((a, b) => a + b, 0),
          ),
        );
        GUI.shade(ctx, 8, 4, () => {
          Art.rr(ctx, 600, 278, 300, 112, 20);
          ctx.fillStyle = '#c9661c';
          ctx.fill();
        });
        Art.rr(ctx, 600, 278, 300, 112, 20);
        ctx.fillStyle = Art.lin(ctx, 0, 278, 0, 390, [
          [0, '#ffc65c'],
          [1, '#e67818'],
        ]);
        ctx.fill();
        ctx.lineWidth = 3.5;
        ctx.strokeStyle = INK;
        ctx.stroke();
        Art.text(ctx, 'DIFFICULTY', 750, 296, 17, '#ffffff', 'center', 5, 900);
        Art.text(
          ctx,
          `${d.customers} customers · ${d.toppings ? `${d.toppings} toppings · ${d.flavors} drinks` : 'no toppings · 1 drink'}`,
          750,
          362,
          15,
          '#5a2408',
          'center',
          0,
          600,
        );
        Art.text(
          ctx,
          d.pay > 1
            ? `+${Math.round((d.pay - 1) * 100)}% shells  ·  ${Save.data.difficulty === 'hard' ? 'best' : 'better'} missions`
            : 'Normal pay  ·  easy missions',
          750,
          379,
          15,
          '#ffffff',
          'center',
          4,
          900,
        );
        break;
      }
      case 'confirmReset':
        GUI.box(ctx, 250, 150, 460, 256, 'START OVER?');
        GUI.icon(ctx, 'sad', W / 2, 222, 24);
        Art.text(ctx, 'This erases all your shells, shops and stars.', W / 2, 272, 19, TX, 'center', 0, 600);
        break;
      case 'confirmQuit':
        GUI.box(ctx, 232, 150, 496, 256, 'LEAVE THIS SHIFT?', '#2a9cf0');
        Art.text(ctx, 'You keep the shells you earned,', W / 2, 232, 20, TX, 'center', 0, 600);
        Art.text(ctx, "but this level won't count.", W / 2, 260, 20, TX, 'center', 0, 600);
        break;
      case 'map':
        this.drawMap(ctx, t);
        break;
      case 'loading':
        this.drawLoading(ctx, t);
        break;
      case 'welcome':
        Tutorial.drawWelcome(ctx, t, TX);
        break;
      case 'tutorial':
        Tutorial.draw(ctx, t);
        break;
      case 'tutdone':
        Tutorial.drawDone(ctx, t, TX);
        break;
      case 'settings':
        this.drawSettings(ctx, TX);
        break;
      case 'daily':
        Daily.draw(ctx, t, TX);
        coins();
        break;
      case 'missions':
        Missions.draw(ctx, t, TX);
        coins();
        break;
      case 'reviews':
        Reviews.draw(ctx, t, TX);
        coins();
        break;
      case 'code':
        Secrets.draw(ctx, t, TX);
        coins();
        break;
      case 'book':
        Secrets.drawBook(ctx, t, TX);
        coins();
        break;
      case 'cheats':
        Secrets.drawCheats(ctx, t, TX);
        coins();
        break;
      case 'awards':
        this.drawAwards(ctx, TX);
        coins();
        break;
      case 'styles':
        Styles.draw(ctx, t, TX);
        coins();
        break;
      case 'shop':
        this.drawShop(ctx, TX);
        coins();
        break;
      case 'regulars':
        this.drawRegulars(ctx, t, TX);
        coins();
        break;
      case 'levels': {
        GUI.box(ctx, 98, 58, 764, 374, 'LEVELS', '#a050e8');
        coins();
        Art.text(ctx, CONFIG.shop().name, 126, 108, 20, TX, 'left', 0, 900);
        const got = Object.values(Save.data.stars).reduce((a, b) => a + b, 0);
        GUI.icon(ctx, 'star', 786, 107, 13);
        Art.text(ctx, `${got}`, 806, 108, 20, TX, 'left', 0, 900);
        break;
      }
      case 'paused': {
        const g = app.game;
        GUI.box(ctx, 296, 72, 368, 388, 'PAUSED', '#2a9cf0');
        if (g.challenge) {
          this.drawChallenge(ctx, g, 296, 472, 368);
          Missions.drawSmall(ctx, 24, 170, TX);
        }
        GUI.chip(ctx, 326, 132, 86, 'levels', g.level);
        GUI.chip(ctx, 424, 132, 92, 'clock', this.clock(g.time));
        GUI.chip(ctx, 528, 132, 106, 'coin', `${GUI.num(g.earned)}/${GUI.num(g.target)}`);
        break;
      }
      case 'howto': {
        GUI.box(ctx, 24, 36, 912, 426, 'HOW TO PLAY', '#2a9cf0');
        const cook = CONFIG.STATIONS.filter(d => d.kind === 'cook' && d.id !== 'drinks').map(d => {
          return [
            d.label,
            d.twist === 'flip'
              ? `Tap to ${d.smoke ? 'smoke' : 'start'}. Tap ${d.flipLabel || 'FLIP!'} halfway or it ${CONFIG.ruin().verb}.`
              : `Tap to start. Tap ${d.stirLabel || 'STIR!'} or it may ${d.overLabel ? 'get stuck' : 'boil over'}.`,
            'main',
          ];
        });
        const burger = CONFIG.shop().main === 'burger',
          custom = CONFIG.customOrders();
        [
          ...cook,
          burger
            ? ['BURGERS', 'Drag a bun onto a plate, then drag a patty onto it.', 'plate']
            : ['PLATES', 'Drag finished food onto a plate.', 'plate'],
          ['TOPPINGS', custom ? 'Drag exactly the toppings shown onto the food.' : 'Play on MEDIUM or HARD to add toppings!', 'topping'],
          ['DRINKS', custom ? 'Tap to pour. Drag the right flavour over.' : 'Tap to pour. Drag the cup to a customer.', 'soda'],
          ['SERVE', 'Drag finished food to the customer who wants it.', 'happy'],
          [CONFIG.keeper(), `Food goes off! Tap ${CONFIG.reheatWord()} once, or bin it.`, 'clock'],
          ['TRASH', 'Drag food you do not want into the trash.', 'trash'],
          ['HEAT', 'Serve fast to fill it. Full = Double Tips!', 'flame'],
        ].forEach(([h, d, ic], i) => {
          const x = 48 + Math.floor(i / 4) * 436,
            y = 82 + (i % 4) * 90;
          GUI.card(ctx, x, y, 428, 80);
          this.badge(ctx, x + 42, y + 40, ic);
          Art.text(ctx, h, x + 84, y + 27, 21, '#d8560e', 'left', 0, 900);
          GUI.fit(ctx, d, x + 84, y + 54, 16.5, 332, TX, 'left', 0, 600);
        });
        break;
      }
      case 'results':
        this.drawResults(ctx, app.game, t, age, TX);
        break;
      case 'upgrades':
        GUI.box(ctx, 24, 40, 912, 428, 'UPGRADES', '#2a9cf0');
        coins();
        GUI.shade(ctx, 5, 2, () => {
          Art.rr(ctx, 24, 6, 230, 28, 14);
          ctx.fillStyle = CONFIG.shop().color;
          ctx.fill();
        });
        Art.rr(ctx, 24, 6, 230, 28, 14);
        ctx.lineWidth = 3;
        ctx.strokeStyle = INK;
        ctx.stroke();
        GUI.fit(ctx, `${CONFIG.shop().name} only`, 139, 20.5, 17, 208, '#ffffff', 'center', 5);
        CONFIG.shopUpgrades().forEach(([key, u], i) => {
          const lvl = Save.upg(key),
            n = u.costs.length,
            [x, y, cw] = this.upgSpot(i),
            sp = !!u.key,
            shut = CONFIG.barred(key);
          ctx.globalAlpha = shut ? 0.5 : 1;
          GUI.card(ctx, x, y, cw, 73, sp);
          this.badge(ctx, x + 34, y + 29, sp ? 'star' : this.UPG_ICONS[key]);
          GUI.fit(ctx, u.name.replace('★ ', ''), x + 72, y + 15, 17.5, cw - 82, sp ? '#a83a08' : '#d8560e', 'left');
          GUI.fit(ctx, u.desc, x + 72, y + 31, 14, cw - 94, TX, 'left', 0, 600);
          for (let k = 0; k < n; k++) {
            // one block per step
            const w = Math.min(40, (138 - (n - 1) * 4) / n),
              px = x + 14 + k * (w + 4);
            Art.rr(ctx, px, y + 55, w, 12, 5);
            ctx.fillStyle = k < lvl ? GUI.gloss(ctx, '#4cc832', y + 55, 13) : '#e8d3ae';
            ctx.fill();
            ctx.lineWidth = 2;
            ctx.strokeStyle = k < lvl ? '#2a7a1a' : '#c9a873';
            ctx.stroke();
          }
          ctx.globalAlpha = 1;
          if (shut) {
            GUI.icon(ctx, 'lock', x + cw - 94, y + 55, 10);
            Art.text(ctx, 'NOT PICKED', x + cw - 46, y + 56, 13, '#8a5a2a', 'center', 0, 900);
          }
          if (lvl >= n) {
            const mx = x + cw - 106;
            Art.rr(ctx, mx, y + 41, 92, 28, 14);
            ctx.fillStyle = GUI.gloss(ctx, '#ffb81e', y + 41, 28);
            ctx.fill();
            ctx.lineWidth = 3;
            ctx.strokeStyle = INK;
            ctx.stroke();
            GUI.icon(ctx, 'check', mx + 22, y + 55, 10);
            Art.text(ctx, 'MAX', mx + 58, y + 56, 18, '#ffffff', 'center', 5, 900);
          }
        });
        // the last two are a choice
        GUI.shade(ctx, 4, 2, () => {
          ctx.beginPath();
          ctx.arc(480, 417, 25, 0, 7);
          ctx.fillStyle = '#ff4f86';
          ctx.fill();
        });
        ctx.beginPath();
        ctx.arc(480, 417, 25, 0, 7);
        ctx.lineWidth = 3;
        ctx.strokeStyle = INK;
        ctx.stroke();
        Art.text(ctx, 'OR', 480, 418, 20, '#ffffff', 'center', 5, 900);
        GUI.fit(ctx, 'PICK ONE', 92, 411, 17, 116, '#a83a08', 'center');
        GUI.fit(ctx, 'for good!', 92, 428, 13, 116, TX, 'center', 0, 600);
        break;
    }
  },

  /* round picture on a card: an icon, or real food */
  badge(ctx, x, y, name) {
    ctx.beginPath();
    ctx.arc(x, y, 27, 0, 7);
    ctx.fillStyle = Art.lin(ctx, 0, y - 27, 0, y + 27, [
      [0, '#ffe9b8'],
      [1, '#ffc870'],
    ]);
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#d98a3a';
    ctx.stroke();
    if (name === 'main') Art.food(ctx, CONFIG.shop().main, x, y, 0.5);
    else if (name === 'soda') Art.food(ctx, 'soda', x, y + 1, 0.5);
    else if (name === 'topping') Art.topping(ctx, CONFIG.shop().toppings[0], x, y, 1);
    else GUI.icon(ctx, name, x, y, 19);
  },

  drawAwards(ctx, TX) {
    GUI.box(ctx, 24, 40, 912, 428, 'ACHIEVEMENTS', '#a050e8');
    const T = Awards.TIERS[this.awardTab];
    Awards.LIST.filter(a => a.tier === this.awardTab).forEach((a, i) => {
      const x = 42 + (i % 3) * 296,
        y = 134 + Math.floor(i / 3) * 122,
        s = Awards.state(a),
        have = Math.min(a.n, a.now());
      GUI.card(ctx, x, y, 286, 116, s === 1);
      this.badge(ctx, x + 36, y + 37, a.icon);
      GUI.fit(ctx, a.name, x + 72, y + 18, 18, 204, '#d8560e', 'left');
      GUI.fit(ctx, a.text, x + 72, y + 38, 14.5, 204, TX, 'left', 0, 600);
      GUI.fit(
        ctx,
        `${CONFIG.CURRENCY}${GUI.num(T.shells)}${Awards.gifts(a)
          .map(k => ` + ${Boosts.item(k).name}`)
          .join('')}`,
        x + 72,
        y + 58,
        13.5,
        204,
        '#8a3ac8',
        'left',
      );
      if (s === 0) {
        GUI.bar(ctx, x + 14, y + 81, 258, 24, have / a.n, T.color);
        Art.text(ctx, `${GUI.num(have)} / ${GUI.num(a.n)}`, x + 143, y + 94, 15, '#ffffff', 'center', 4, 900);
      }
      if (s === 2) {
        GUI.icon(ctx, 'check', x + 106, y + 93, 11);
        Art.text(ctx, 'DONE', x + 126, y + 94, 19, '#2a8a1a', 'left', 0, 900);
      }
    });
    Boosts.PRIZES.forEach((b, i) => {
      const x = 42 + i * 443,
        n = Boosts.have(b.key);
      GUI.card(ctx, x, 384, 435, 62, n > 0);
      GUI.icon(ctx, b.icon, x + 32, 415, 19);
      Art.text(ctx, `${b.name}  x${n}`, x + 62, 404, 19, '#d8560e', 'left', 0, 900);
      GUI.fit(ctx, b.desc, x + 62, 427, 14.5, 260, TX, 'left', 0, 600);
    });
  },

  drawShop(ctx, TX) {
    GUI.box(ctx, 24, 96, 912, 268, 'SHOP', '#ff8a1a');
    Art.text(ctx, 'Boosts work in your next shift', 70, 135, 17, TX, 'left', 0, 600);
    Boosts.ITEMS.forEach((b, i) => {
      const x = 67 + i * 280,
        n = Boosts.have(b.key);
      GUI.card(ctx, x, 154, 280 - 14, 190, n > 0);
      this.badge(ctx, x + 46, 198, b.icon);
      GUI.fit(ctx, b.name, x + 84, 188, 21, 170, '#d8560e', 'left');
      Art.text(ctx, n ? `You have ${n}` : 'You have none', x + 84, 211, 15.5, n ? '#2a8a1a' : '#a07a50', 'left', 0, 600);
      GUI.fit(ctx, b.desc, x + 133, 257, 18, 244, TX, 'center', 0, 600);
    });
  },

  drawChallenge(ctx, g, x, y, w, end) {
    const c = g.challenge;
    GUI.card(ctx, x, y, w, 52, c.done);
    GUI.icon(ctx, c.done ? 'check' : end ? 'close' : 'levels', x + 26, y + 26, 15);
    GUI.fit(ctx, end ? (c.done ? 'CHALLENGE DONE' : 'CHALLENGE MISSED') : 'CHALLENGE', x + 50, y + 16, 14, w - 136, '#d8560e', 'left');
    GUI.fit(ctx, c.text, x + 50, y + 36, 17, w - 136, '#6a3410', 'left', 0, 600);
    Art.text(ctx, `+${CONFIG.CURRENCY}${c.reward}`, x + w - 44, y + 27, 20, c.done ? '#2a8a1a' : '#a07a50', 'center', 0, 900);
  },

  drawResults(ctx, g, t, age, TX) {
    const W = CONFIG.W,
      H = CONFIG.H,
      won = g.earned >= g.target,
      stars = CONFIG.starsFor(g.earned, g.target),
      cx = 322;
    if (won)
      for (let i = 0; i < 46; i++) {
        // confetti behind the window
        const x = ((i * 211) % (W + 2 * CONFIG.VIEW.x)) - CONFIG.VIEW.x + Math.sin(t * 2 + i) * 16,
          y = ((i * 97 + t * (70 + (i % 5) * 18)) % (H + 40)) - 20;
        ctx.save();
        ctx.translate(x, y);
        ctx.rotate(t * 3 + i);
        ctx.fillStyle = ['#ff4f86', '#ffd23f', '#4cc832', '#2aa8f0', '#a86af0'][i % 5];
        ctx.fillRect(-5, -3, 10, 6);
        ctx.restore();
      }
    GUI.box(
      ctx,
      34,
      44,
      892,
      468,
      won ? 'SHIFT COMPLETE!' : g.earned >= g.target * 0.7 ? 'SO CLOSE!' : 'TRY AGAIN!',
      won ? '#3cb828' : '#f0423a',
    );
    for (let i = 0; i < 3; i++) {
      // the stars land one after another
      const x = cx + (i - 1) * 92,
        y = i === 1 ? 131 : 136,
        r = i === 1 ? 40 : 36,
        k = Math.max(0, Math.min(1, (age - 0.35 - i * 0.28) / 0.22));
      GUI.icon(ctx, 'star', x, y, r, true);
      if (i < stars && k > 0) {
        ctx.save();
        ctx.globalAlpha = Math.min(1, k * 2);
        ctx.translate(x, y);
        ctx.rotate((1 - k) * -0.9);
        GUI.icon(ctx, 'star', 0, 0, r * (1 + (1 - k) * 1.1));
        ctx.restore();
      }
    }
    const shown = Math.round(g.earned * Math.min(1, age / 0.9)),
      sw = GUI.width(ctx, GUI.num(shown), 38),
      gw = GUI.width(ctx, `/ ${GUI.num(g.target)}`, 20),
      x0 = cx - (48 + sw + 10 + gw) / 2;
    GUI.icon(ctx, 'coin', x0 + 19, 199, 20);
    Art.text(ctx, GUI.num(shown), x0 + 48, 200, 38, '#ffffff', 'left', 7, 900);
    Art.text(ctx, `/ ${GUI.num(g.target)}`, x0 + 58 + sw, 204, 20, '#8a5a2a', 'left', 0, 900);
    const need = stars < 3 ? Math.ceil(g.target * CONFIG.starsAt[stars]) - g.earned : 0;
    GUI.fit(
      ctx,
      (stars === 3
        ? 'Perfect shift!'
        : `${CONFIG.CURRENCY}${GUI.num(need)} more for ${stars === 0 ? 'your first star' : `${stars + 1} stars`}`) +
        (g.boost > 0
          ? `  ·  ${CONFIG.diff().label[0] + CONFIG.diff().label.slice(1).toLowerCase()} bonus +${CONFIG.CURRENCY}${g.boost}`
          : ''),
      cx,
      231,
      17,
      500,
      '#8a5a2a',
      'center',
      0,
      600,
    );
    [
      ['happy', g.served, 'Served'],
      ['sad', g.lost, 'Walked out'],
      ['trash', g.burnt + g.wasted, 'Wasted'],
      ['coin', GUI.num(Save.data.coins), 'Wallet'],
    ].forEach(([ic, v, l], i) => {
      const x = 66 + i * 130;
      GUI.card(ctx, x, 248, 122, 62);
      GUI.icon(ctx, ic, x + 24, 270, 15);
      GUI.fit(ctx, `${v}`, x + 46, 271, 24, 70, '#d8560e', 'left');
      Art.text(ctx, l, x + 61, 297, 13.5, TX, 'center', 0, 600);
    });
    if (g.challenge) this.drawChallenge(ctx, g, 622, 434, 264, true);
    if (g.twist && (g.twistWon || !won)) {
      // how today's special went
      const y = won ? 70 : 92;
      const px = won ? 672 : 622,
        pw = 886 - px;
      Art.rr(ctx, px, y, pw, 32, 16);
      ctx.fillStyle = GUI.gloss(ctx, g.twistWon ? '#a050e8' : '#b5a999', y, 32);
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = GUI.INK;
      ctx.stroke();
      GUI.fit(
        ctx,
        g.twistWon ? `${g.twistName}  +${CONFIG.CURRENCY}${GUI.num(g.twistPrize)}` : `${g.twistName}: not yet!`,
        px + pw / 2,
        y + 17,
        17,
        pw - 20,
        '#ffffff',
        'center',
        4,
      );
    }
    // what the customers thought
    const r = g.rating,
      any = g.ratings.length;
    GUI.card(ctx, 66, 318, 512, 172);
    Art.text(ctx, 'CUSTOMER RATING', cx, 335, 16, '#d8560e', 'center', 0, 900);
    Reviews.stars(ctx, cx, 363, r, 18, 42);
    const verdict = !any
      ? 'Nobody left a review'
      : r >= 4.5
        ? 'LEGENDARY!'
        : r >= 4
          ? 'Excellent'
          : r >= 3
            ? 'Good'
            : r >= 2
              ? 'Needs work'
              : 'Disaster!';
    Art.text(ctx, any ? `${r.toFixed(1)} / 5  ·  ${verdict}` : verdict, cx, 394, 20, '#5a2e12', 'center', 0, 900);
    if (g.reviews.length) {
      // the real comments, one after another
      const q = g.reviews[Math.floor(age / 2.4) % g.reviews.length],
        k = age % 2.4;
      ctx.save();
      ctx.globalAlpha = Math.max(0, Math.min(1, k / 0.25, (2.4 - k) / 0.25));
      GUI.fit(
        ctx,
        `"${q.text}"  ${q.name}`,
        cx,
        418,
        17,
        480,
        Reviews.color(q.stars) === '#e8382c' ? '#c0301c' : '#8a5a2a',
        'center',
        0,
        600,
      );
      ctx.restore();
      Art.text(
        ctx,
        `${any} review${any === 1 ? '' : 's'}${Save.data.bestRating ? `  ·  best ever ${Save.data.bestRating.toFixed(1)}` : ''}`,
        cx,
        438,
        13.5,
        '#a07a50',
        'center',
        0,
        600,
      );
    }
    // and what that did to the restaurant's name
    const rep = Reviews.rep(),
      T = Reviews.tier(),
      up = rep - g.rep0,
      move = Math.abs(up) >= 0.05;
    Art.rr(ctx, 80, 451, 484, 31, 15);
    ctx.fillStyle = '#ffeccb';
    ctx.fill();
    GUI.icon(ctx, 'star', 98, 466, 11);
    Art.text(ctx, rep.toFixed(1), 114, 467, 18, '#5a2e12', 'left', 0, 900);
    if (move) {
      const d = up > 0 ? -1 : 1;
      ctx.beginPath();
      ctx.moveTo(152, 466 + d * 7);
      ctx.lineTo(144, 466 - d * 5);
      ctx.lineTo(160, 466 - d * 5);
      ctx.closePath();
      ctx.fillStyle = up > 0 ? '#3cb828' : '#e8382c';
      ctx.fill();
    }
    Art.text(ctx, T.name, 170, 467, 17, T.color, 'left', 0, 900);
    const tx = 180 + GUI.width(ctx, T.name, 17);
    GUI.fit(ctx, T.desc, tx, 467, 14.5, 552 - tx, '#8a5a2a', 'left', 0, 600);
  },

  /* ---------- the town map: bigger than the screen both ways, moves freely in any direction ---------- */
  mapX: 0,
  mapY: 0, // top left corner of the view, in map units
  mapZ: 1, // zoom: 1 = normal, bigger = closer
  MAX_ZOOM: 2.2,
  zoomGoal: null, // { z, x, y }: zooming towards z while screen point x, y stays put; with cx, cy the view centres on that map point
  get minZoom() {
    const V = CONFIG.VIEW;
    return Math.max((CONFIG.W + 2 * V.x) / CONFIG.MAP.W, (CONFIG.H + 2 * V.y) / CONFIG.MAP.H);
  }, // the town just fills the screen
  get tagScale() {
    return Math.max(0.75, Math.min(1.25, this.mapZ));
  }, // names and buttons stay readable when zoomed out
  clampZoom(z) {
    return Math.max(this.minZoom, Math.min(this.MAX_ZOOM, z));
  },
  setZoom(z, x, y) {
    z = this.clampZoom(z);
    const mx = this.mapX + x / this.mapZ,
      my = this.mapY + y / this.mapZ;
    this.mapZ = z;
    [this.mapX, this.mapY] = this.clampMap(mx - x / z, my - y / z);
  },
  /* the album of regulars: who you have met, what they are like and how good friends you are */
  friend: -1, // whose story is open
  drawNothing(ctx, b) {},
  /* one regular close up: three chapters of their story, one for every heart */
  drawFriend(ctx, t, TX) {
    const i = this.friend,
      r = Regulars.LIST[i],
      h = Regulars.hearts(i),
      n = Regulars.visits(i),
      im = Art.img('person' + i);
    GUI.box(ctx, 150, 62, 660, 366, r.name.toUpperCase(), '#ff4f86');
    ctx.save();
    Art.rr(ctx, 178, 116, 176, 212, 16);
    ctx.fillStyle = Art.lin(ctx, 0, 116, 0, 328, [
      [0, '#9ae4ff'],
      [1, '#ffe9b8'],
    ]);
    ctx.fill();
    ctx.clip();
    if (im) ctx.drawImage(im, h ? 255 : 0, 0, 255, 350, 176, 118 + Math.sin(t * 2) * 2, 180, 247);
    ctx.restore();
    Art.rr(ctx, 178, 116, 176, 212, 16);
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#c98a4a';
    ctx.stroke();
    for (let k = 0; k < 3; k++) {
      ctx.save();
      if (k >= h) ctx.globalAlpha = 0.28;
      GUI.icon(ctx, 'heart', 226 + k * 40, 350, 16 + (k < h ? Math.sin(t * 4 + k) : 0));
      ctx.restore();
    }
    GUI.wrap(ctx, r.quirk, 266, 388, 14.5, 176, 17, TX, 'center');
    for (let k = 0; k < 3; k++) {
      const y = 112 + k * 98;
      GUI.card(ctx, 372, y, 412, 90, k < h);
      if (k < h) GUI.wrap(ctx, `"${r.story[k]}"`, 388, y + 46, 15.5, 382, 19, TX);
      else {
        const more = Regulars.STEPS[k] - n;
        GUI.icon(ctx, 'lock', 410, y + 45, 15);
        GUI.fit(
          ctx,
          `Serve ${r.name} ${more} more time${more === 1 ? '' : 's'} to hear more`,
          438,
          y + 46,
          16,
          330,
          '#a08a68',
          'left',
          0,
          600,
        );
      }
    }
  },
  drawRegulars(ctx, t, TX) {
    if (this.friend >= 0) {
      this.drawFriend(ctx, t, TX);
      return;
    }
    GUI.box(ctx, 24, 40, 912, 428, 'MY REGULARS', '#ff4f86');
    GUI.shade(ctx, 5, 2, () => {
      Art.rr(ctx, 24, 6, 230, 28, 14);
      ctx.fillStyle = CONFIG.shop().color;
      ctx.fill();
    });
    Art.rr(ctx, 24, 6, 230, 28, 14);
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    GUI.fit(ctx, `At ${CONFIG.shop().name}`, 139, 20.5, 17, 208, '#ffffff', 'center', 5);
    Regulars.here().forEach((i, at) => {
      const r = Regulars.LIST[i],
        x = 42 + (at % 3) * 296,
        y = 76 + Math.floor(at / 3) * 96,
        n = Regulars.visits(i),
        h = Regulars.hearts(i),
        next = Regulars.STEPS[h],
        from = h ? Regulars.STEPS[h - 1] : 0;
      GUI.card(ctx, x, y, 286, 90, h === 3);
      ctx.save();
      Art.rr(ctx, x + 7, y + 7, 74, 76, 12);
      ctx.fillStyle = n
        ? Art.lin(ctx, 0, y, 0, y + 90, [
            [0, '#9ae4ff'],
            [1, '#ffe9b8'],
          ])
        : '#d8c8ac';
      ctx.fill();
      ctx.clip();
      const im = Art.img('person' + i);
      if (n && im) ctx.drawImage(im, h ? 255 : 0, 0, 255, 350, x + 5, y + 4, 78, 107);
      ctx.restore();
      Art.rr(ctx, x + 7, y + 7, 74, 76, 12);
      ctx.lineWidth = 2.5;
      ctx.strokeStyle = '#c98a4a';
      ctx.stroke();
      if (!n) {
        Art.text(ctx, '?', x + 44, y + 46, 44, '#ffffff', 'center', 6, 900);
        Art.text(ctx, 'Not met yet', x + 92, y + 30, 18, '#a08a68', 'left', 0, 900);
        Art.text(ctx, 'Keep serving to meet everyone!', x + 92, y + 56, 13, '#a08a68', 'left', 0, 600);
        return;
      }
      GUI.fit(ctx, r.name, x + 92, y + 19, 19, 98, h === 3 ? '#a83a08' : '#d8560e', 'left');
      for (let k = 0; k < 3; k++) {
        ctx.save();
        if (k >= h) {
          ctx.globalAlpha = 0.28;
        }
        GUI.icon(ctx, 'heart', x + 208 + k * 23, y + 19, 11 + (k < h ? Math.sin(t * 4 + k) * 0.7 : 0));
        ctx.restore();
      }
      GUI.wrap(ctx, r.quirk, x + 92, y + 45, 13.5, 186, 15, TX);
      if (h < 3) {
        GUI.bar(ctx, x + 92, y + 65, 184, 16, (n - from) / (next - from), '#ff5a8a');
        Art.text(
          ctx,
          `${next - n} more visit${next - n === 1 ? '' : 's'} for a gift`,
          x + 184,
          y + 73.5,
          11.5,
          '#ffffff',
          'center',
          3,
          900,
        );
      } else Art.text(ctx, 'BEST FRIENDS!', x + 184, y + 73, 17, '#ff4f86', 'center', 0, 900);
    });
  },
  /* "Next shop" sign at the bottom of the map */
  drawGoal(ctx, b) {
    const s = CONFIG.SHOPS[b.goal],
      coins = Save.data.coins,
      ready = coins >= s.cost;
    GUI.shade(ctx, 7, 3, () => {
      Art.rr(ctx, b.x, b.y, b.w, b.h, 16);
      ctx.fillStyle = '#c9661c';
      ctx.fill();
    });
    Art.rr(ctx, b.x, b.y, b.w, b.h, 16);
    ctx.fillStyle = Art.lin(
      ctx,
      0,
      b.y,
      0,
      b.y + b.h,
      ready
        ? [
            [0, '#a4f07a'],
            [1, '#3cb828'],
          ]
        : [
            [0, '#ffc65c'],
            [1, '#e67818'],
          ],
    );
    ctx.fill();
    ctx.lineWidth = 3.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(b.x + 27, b.y + 24, 19, 0, 7);
    ctx.fillStyle = '#fff3dc';
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    Art.food(ctx, s.icon, b.x + 27, b.y + 24, 0.36);
    GUI.fit(ctx, ready ? `READY: ${s.name}` : `NEXT: ${s.name}`, b.x + 53, b.y + 14, 16, 184, '#ffffff', 'left', 4);
    GUI.bar(ctx, b.x + 53, b.y + 24, 184, 18, coins / s.cost, ready ? '#4cc832' : '#ffc81e');
    Art.text(ctx, `${GUI.num(Math.min(coins, s.cost))} / ${GUI.num(s.cost)}`, b.x + 145, b.y + 33.5, 13, '#ffffff', 'center', 3, 900);
  },
  canBuyShop() {
    return this.shopList().some(([id, s]) => !Save.owns(id) && Save.data.coins >= s.cost);
  },
  canUpgrade() {
    return CONFIG.shopUpgrades().some(
      ([k, u]) => Save.upg(k) < u.costs.length && !CONFIG.barred(k) && Save.data.coins >= u.costs[Save.upg(k)],
    );
  },

  /* ---------- loading screen when the game opens: the name, Chef Pip, food, a bar and a tip ---------- */
  drawLoading(ctx, t) {
    const W = CONFIG.W,
      H = CONFIG.H,
      low = H + CONFIG.VIEW.y,
      L = App.loading,
      k = L.shown,
      x0 = 270,
      bw = 420,
      y = 372,
      c = W / 2;
    ctx.fillStyle = Art.rad(ctx, c, 170, 640, [
      [0, '#ffe98a'],
      [0.55, '#ffb63a'],
      [1, '#f07a1e'],
    ]);
    CONFIG.fill(ctx);
    ctx.save();
    ctx.translate(c, 170);
    ctx.rotate(t * 0.08);
    ctx.fillStyle = 'rgba(255,255,255,.17)';
    for (let i = 0; i < 14; i++) {
      ctx.rotate(Math.PI / 7);
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.lineTo(900, -90);
      ctx.lineTo(900, 90);
      ctx.fill();
    }
    ctx.restore();
    const pop = Math.min(1, L.t / 0.35) - 1,
      s = 1.08 * (0.6 + 0.4 * (1 + 2.7 * pop * pop * pop + 1.7 * pop * pop)); // the name bounces in
    ctx.save();
    ctx.translate(c, 92 + Math.sin(t * 2) * 4);
    ctx.scale(s, s);
    GUI.logo(ctx, 0, 0, t);
    ctx.restore();
    Art.text(ctx, 'Cook fast. Serve hot. Light up the beach!', c, 312, 23, '#ffffff', 'center', 5, 900);
    Tutorial.guide(ctx, 140, low, 1.15, 'wave', t);
    [
      ['burger', 806, 214, 0.95],
      ['pizza', 872, 318, 0.95],
      ['hotdog', 800, 414, 1],
    ].forEach(([f, x, fy, fs], i) => Art.food(ctx, f, x, fy + Math.sin(t * 2.4 + i * 2) * 6, fs));
    GUI.bar(ctx, x0, y - 15, bw, 32, k, '#4cc832');
    Art.text(ctx, `Loading... ${Math.floor(k * 100)}%`, c, y + 1, 17, '#ffffff', 'center', 4, 900);
    GUI.card(ctx, 250, 420, 460, 76);
    Art.text(ctx, 'TIP', c, 437, 15, '#d8560e', 'center', 0, 900);
    GUI.wrap(ctx, L.tip, c, 467, 17, 430, 20, '#6a3410', 'center');
  },

  /* How much a shop's sign says, to keep the map tidy: 0 = just a padlock (zoomed out, can't afford it yet),
     1 = name and button, 2 = also the difficulty (zoomed in). */
  /* signs come and go at a certain zoom, but only once clearly past it: fingers that tremble right there must not make them flicker */
  signs: 1,
  setSigns() {
    const z = this.mapZ,
      s = this.signs;
    if (z >= 1.24) this.signs = 2;
    else if (z < 0.86) this.signs = 0;
    else if ((s !== 0 || z >= 0.94) && (s !== 2 || z < 1.16)) this.signs = 1;
  },
  signLevel(id, sh) {
    return this.signs === 2 ? 2 : this.signs === 1 || Save.owns(id) || Save.data.coins >= sh.cost || id === this.nextShop() ? 1 : 0;
  },
  nextShop() {
    const n = this.shopList().find(([id]) => !Save.owns(id));
    return n && n[0];
  },
  /* Smoothly zoom in (f > 1) or out (f < 1) around a point on the screen. */
  zoomMap(f, x = CONFIG.W / 2, y = CONFIG.H / 2) {
    this.mapGoal = null;
    this.zoomGoal = { z: this.clampZoom((this.zoomGoal || { z: this.mapZ }).z * f), x, y };
    this.build(App);
  },
  /* Two quick taps on the ground: closer, and when it is as close as it gets, back to normal. */
  tapped: null, // the last tap on the ground, { x, y, t }
  tapGround(x, y) {
    const p = this.tapped,
      t = performance.now();
    this.tapped = { x, y, t };
    if (!p || t - p.t > 400 || Math.abs(x - p.x) > 40 || Math.abs(y - p.y) > 40) return;
    this.tapped = null;
    this.zoomMap(this.mapZ > this.MAX_ZOOM * 0.95 ? 1 / this.mapZ : 1.5, x, y);
  },
  /* ---------- the restaurant card: tap any restaurant on the map ---------- */
  shopCard: null, // { id, bought }: the card that is open
  openCard(id, bought = false) {
    const m = CONFIG.SHOPS[id].map;
    this.shopCard = { id, bought, t: performance.now() };
    this.mapGoal = null;
    App.hold = App.drag = null;
    this.zoomGoal = { z: Math.max(1, this.mapZ), cx: m.x, cy: m.y - 20 };
    this.build(App); // the map flies there behind the card
  },
  closeCard() {
    this.shopCard = null;
    this.build(App);
  },
  /* Tapping the building, its name or its price all open the card. */
  tapShop(x, y) {
    const mx = this.mapX + x / this.mapZ,
      my = this.mapY + y / this.mapZ,
      far = this.mapZ <= 0.9,
      e = this.shopList()
        .filter(([, s]) => Math.abs(mx - s.map.x) < (far ? 100 : 85) && my > s.map.y - 160 && my < s.map.y + (far ? 60 : 110))
        .sort((a, b) => b[1].map.y - a[1].map.y)[0];
    if (!e) return false;
    this.openCard(e[0]);
    return true;
  },
  buildCard(app) {
    const C = CONFIG.COLORS,
      { id, bought } = this.shopCard,
      sh = CONFIG.SHOPS[id],
      own = Save.owns(id),
      more = sh.cost - Save.data.coins,
      P = CONFIG.CURRENCY;
    const cook = () => {
      if (Save.data.shop !== id) Save.switchShop(id);
      this.shopCard = null;
      app.go('title');
    };
    if (bought) {
      this.btn(
        244,
        398,
        268,
        60,
        'START COOKING',
        () => {
          this.shopCard = null;
          app.loadLevel(Save.data.unlocked);
        },
        C.green,
        { size: 24, icon: 'play', pulse: true },
      );
      this.btn(524, 398, 192, 60, 'STAY ON MAP', () => this.closeCard(), '#ffffff', { size: 20 });
      return;
    }
    if (own) this.btn(244, 398, 312, 60, 'COOK HERE', cook, C.green, { size: 26, icon: 'play', pulse: true });
    else if (more > 0)
      this.btn(244, 398, 312, 60, `YOU NEED ${P}${GUI.num(more)} MORE`, null, '#ffffff', { size: 21, icon: 'lock', disabled: true });
    else
      this.btn(
        244,
        398,
        312,
        60,
        `BUY FOR ${GUI.num(sh.cost)}`,
        () => {
          if (Save.buy(id)) {
            Sfx.play('cash');
            Sfx.play('win');
            FX.flash = 0.3;
            FX.flashColor = '#fff';
            this.openCard(id, true);
          }
        },
        C.green,
        { size: 26, icon: 'coin', pulse: true },
      );
    this.btn(568, 398, 148, 60, 'CLOSE', () => this.closeCard(), '#ffffff', { size: 21 });
    const list = this.shopList().map(([k]) => k),
      i = list.indexOf(id); // the restaurants before and after it, cheapest first
    if (i > 0) this.btn(134, 240, 64, 64, '', () => this.openCard(list[i - 1]), C.yellow, { icon: 'prev', round: true });
    if (i < list.length - 1) this.btn(762, 240, 64, 64, '', () => this.openCard(list[i + 1]), C.yellow, { icon: 'next', round: true });
  },
  drawCard(ctx, t) {
    const { id, bought, t: t0 } = this.shopCard,
      sh = CONFIG.SHOPS[id],
      own = Save.owns(id),
      coins = Save.data.coins,
      P = CONFIG.CURRENCY,
      TX = '#6a3410',
      age = (performance.now() - t0) / 1000;
    GUI.tint(ctx, 0.5);
    if (bought)
      for (let i = 0; i < 46; i++) {
        const x = ((i * 211) % (CONFIG.W + 2 * CONFIG.VIEW.x)) - CONFIG.VIEW.x + Math.sin(t * 2 + i) * 16,
          y = ((i * 97 + age * (90 + (i % 5) * 18)) % 600) - 40;
        ctx.save();
        ctx.translate(x, y);
        ctx.rotate(t * 3 + i);
        ctx.fillStyle = ['#ff4f86', '#ffd23f', '#4cc832', '#2aa8f0', '#a86af0'][i % 5];
        ctx.fillRect(-5, -3, 10, 6);
        ctx.restore();
      }
    GUI.box(ctx, 220, 76, 520, 402, bought ? "IT'S YOURS!" : sh.name.toUpperCase(), bought ? '#3cb828' : sh.color);
    Art.rr(ctx, 244, 126, 204, 214, 16);
    ctx.fillStyle = Art.lin(ctx, 0, 126, 0, 340, [
      [0, '#8fdcff'],
      [0.62, '#d8f4ff'],
      [0.63, '#a8dc6a'],
      [1, '#6fbf3a'],
    ]);
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#efc083';
    ctx.stroke();
    if (!Art.shopHouse(ctx, id, 346, 278, true, bought ? 0.86 + 0.03 * Math.sin(t * 6) : 0.84)) Art.food(ctx, sh.icon, 346, 240, 1.2);
    if (bought) {
      Art.text(ctx, sh.name, 590, 158, 24, '#d8560e', 'center', 0, 900);
      GUI.wrap(ctx, 'You cook here now. You still own your other restaurants too!', 590, 212, 17.5, 240, 23, TX, 'center');
      Art.food(ctx, sh.main, 590, 300, 0.75);
      GUI.icon(ctx, 'coin', 440, 370, 15);
      Art.text(ctx, `You have ${GUI.num(coins)} left`, 462, 371, 18, TX, 'left', 0, 600);
      return;
    }
    GUI.wrap(ctx, sh.tagline[0].toUpperCase() + sh.tagline.slice(1), 590, 150, 17.5, 244, 21, TX, 'center');
    GUI.card(ctx, 464, 182, 252, 74);
    Art.food(ctx, sh.main, 502, 220, 0.5);
    Art.text(ctx, 'YOU COOK', 540, 202, 13, '#b08a5a', 'left', 0, 900);
    GUI.fit(ctx, sh.food.name, 540, 219, 19, 168, '#d8560e', 'left');
    Art.text(ctx, `${P}${Math.round(sh.food.value * CONFIG.EARN)} each`, 540, 240, 15, TX, 'left', 0, 600);
    GUI.card(ctx, 464, 266, 252, 74);
    Art.text(ctx, 'HOW HARD?', 590, 285, 13, '#b08a5a', 'center', 0, 900);
    const D = ['EASY', 'MEDIUM', 'HARD', 'EXPERT', 'MASTER', 'LEGEND'],
      n = D.indexOf(sh.difficulty) + 1;
    Art.text(ctx, sh.difficulty, 590, 304, 19, '#d8560e', 'center', 0, 900);
    for (let i = 0; i < 6; i++) {
      Art.rr(ctx, 499 + i * 31, 320, 27, 9, 4.5);
      ctx.fillStyle = i < n ? ['#4cc832', '#a4d82a', '#ffc81e', '#ff9a1a', '#f0423a', '#a86af0'][n - 1] : '#ead9bf';
      ctx.fill();
    }
    if (own) {
      const T = Reviews.tier(id);
      Art.text(ctx, 'Your reputation', 262, 371, 18, TX, 'left', 0, 600);
      Reviews.stars(ctx, 492, 369, Reviews.rep(id), 12, 27);
      Art.text(ctx, T.name, 640, 371, 19, T.color, 'center', 0, 900);
    } else {
      GUI.bar(ctx, 244, 354, 472, 30, coins / sh.cost, coins >= sh.cost ? '#4cc832' : '#ffc81e');
      Art.text(ctx, `Your shells: ${GUI.num(coins)}  /  Price: ${GUI.num(sh.cost)}`, 480, 370, 17, '#ffffff', 'center', 4, 900);
    }
  },
  mapGoal: null, // where the map is gliding to, [x, y] (null = standing still)
  mapT: 0, // seconds since the map was opened (for the hint)
  shopList() {
    return Object.entries(CONFIG.SHOPS).sort((a, b) => a[1].cost - b[1].cost);
  },
  clampMap(x, y) {
    const M = CONFIG.MAP,
      z = this.mapZ,
      V = CONFIG.VIEW;
    return [Math.max(V.x / z, Math.min(M.W - (CONFIG.W + V.x) / z, x)), Math.max(V.y / z, Math.min(M.H - (CONFIG.H + V.y) / z, y))];
  },
  panMap(dx, dy) {
    this.mapGoal = this.zoomGoal = null;
    [this.mapX, this.mapY] = this.clampMap(this.mapX + dx / this.mapZ, this.mapY + dy / this.mapZ);
  },
  centerMap(id) {
    const m = CONFIG.SHOPS[id].map;
    this.mapGoal = this.zoomGoal = this.shopCard = null;
    this.mapT = 0;
    [this.mapX, this.mapY] = this.clampMap(m.x - CONFIG.W / 2 / this.mapZ, m.y - (CONFIG.H / 2 - 20) / this.mapZ);
  },
  /* Glide this far from where the map is now (or is already heading). Returns false at the edge of town. */
  slideMap(dx, dy) {
    const from = this.mapGoal || [this.mapX, this.mapY],
      to = this.clampMap(from[0] + dx / this.mapZ, from[1] + dy / this.mapZ);
    if (to[0] === from[0] && to[1] === from[1]) return false;
    this.zoomGoal = null;
    this.mapGoal = to;
    return true;
  },
  glideMap(dt, app) {
    this.mapT += dt;
    const h = app.hold;
    if (h && (h.t += dt) > 0.3) this.slideMap(h.dx * 760 * dt, h.dy * 760 * dt); // arrow held down
    const g = this.zoomGoal;
    if (g) {
      const k = Math.min(1, dt * 9),
        done = Math.abs(Math.log(g.z / this.mapZ)) < 0.004,
        z = done ? g.z : this.mapZ * Math.pow(g.z / this.mapZ, k);
      if (g.cx === undefined) this.setZoom(z, g.x, g.y);
      else {
        const W = CONFIG.W,
          H = CONFIG.H,
          x = this.mapX + W / 2 / this.mapZ,
          y = this.mapY + H / 2 / this.mapZ,
          q = done ? 1 : k;
        this.mapZ = z;
        [this.mapX, this.mapY] = this.clampMap(x + (g.cx - x) * q - W / 2 / z, y + (g.cy - y) * q - H / 2 / z);
      }
      if (done) this.zoomGoal = null;
      this.build(app);
      return;
    }
    if (!this.mapGoal) return;
    const k = Math.min(1, dt * 8),
      dx = this.mapGoal[0] - this.mapX,
      dy = this.mapGoal[1] - this.mapY;
    this.mapX += dx * k;
    this.mapY += dy * k;
    if (Math.hypot(dx, dy) < 0.6) {
      [this.mapX, this.mapY] = this.mapGoal;
      this.mapGoal = null;
    }
    this.build(app);
  },

  drawMap(ctx, t) {
    const W = CONFIG.W,
      H = CONFIG.H,
      V = CONFIG.VIEW,
      coins = Save.data.coins;
    const shops = this.shopList(),
      next = shops.find(([id]) => !Save.owns(id)),
      over = [];
    Art.warmMap();
    Art.town(ctx, this.mapX, this.mapY, this.mapZ);
    Eggs.drawX(ctx, (Eggs.X[0] - this.mapX) * this.mapZ, (Eggs.X[1] - this.mapY) * this.mapZ, this.mapZ);
    const z = this.mapZ,
      k = this.tagScale,
      at = (x, y, f) => {
        ctx.save();
        ctx.translate(x, y);
        ctx.scale(k, k);
        f();
        ctx.restore();
      };
    for (const [id, sh] of [...shops].sort((a, b) => a[1].map.y - b[1].map.y)) {
      // back to front
      const x = (sh.map.x - this.mapX) * z,
        y = (sh.map.y - this.mapY) * z,
        own = Save.owns(id),
        far = Math.max(1, z);
      if (x < -150 * far - V.x || x > W + 150 * far + V.x || y < -130 * far - V.y || y > H + 230 * far + V.y) continue; // only draw (and load) shops near the screen
      if (!Art.shopHouse(ctx, id, x, y, own, z)) Art.food(ctx, sh.icon, x, y - 60 * z, 0.8 * z);
      over.push([id, sh, x, y, own]);
    }
    for (const [id, sh, x, y, own] of over) {
      const top = y + 136 * (k - z),
        bottom = y + 27 * (z - k); // where the signs above and below the house hang
      const sign = this.signLevel(id, sh);
      if (!sign) {
        GUI.icon(ctx, 'lock', x, y + 27 * z + 4, 12);
        continue;
      }
      at(x, bottom, () => {
        Art.panel(ctx, -76, 40, 152, 24, 12, own ? '#fff1d6' : '#e6e2dc', '#6a3410', 0);
        GUI.fit(ctx, sh.name, 0, 52.5, 16, 138, own ? '#8a3c08' : '#5a5048');
        if (sign < 2) return;
        const dc = { EASY: '#39ff88', MEDIUM: '#ffe14d', HARD: '#ff9a1a', EXPERT: '#ff3b6b', MASTER: '#c04cff', LEGEND: '#ffffff' }[
          sh.difficulty
        ];
        Art.panel(ctx, -34, 27, 68, 15, 8, dc, '#5a2a0a', 0);
        Art.text(ctx, sh.difficulty, 0, 35, 10, '#1a1030', 'center', 0, 900);
      });
      if (Save.data.shop === id)
        at(x, top, () => {
          // bouncing pointer over the shop you are in
          const by = -158 - Math.abs(Math.sin(t * 4)) * 12;
          ctx.beginPath();
          ctx.moveTo(0, by + 24);
          ctx.lineTo(-19, by);
          ctx.lineTo(-8, by);
          ctx.lineTo(-8, by - 20);
          ctx.lineTo(8, by - 20);
          ctx.lineTo(8, by);
          ctx.lineTo(19, by);
          ctx.closePath();
          ctx.lineJoin = 'round';
          ctx.lineWidth = 7;
          ctx.strokeStyle = '#ffffff';
          ctx.stroke();
          ctx.lineWidth = 3;
          ctx.strokeStyle = '#1a6a1a';
          ctx.stroke();
          ctx.fillStyle = '#4cd038';
          ctx.fill();
        });
      if (next && next[0] === id)
        at(x, top, () => {
          // the next shop to save up for
          const by = -182 + Math.sin(t * 3) * 3,
            ready = coins >= sh.cost;
          Art.panel(ctx, -72, by, 144, 46, 14, ready ? '#4cc832' : '#ff9a1a', '#7a3408', 0);
          Art.text(ctx, ready ? 'READY TO BUY!' : 'NEXT SHOP', 0, by + 14, 15, '#ffffff', 'center', 4, 900);
          GUI.bar(ctx, -62, by + 23, 124, 18, coins / sh.cost, '#ffc81e');
          Art.text(ctx, `${GUI.num(Math.min(coins, sh.cost))} / ${GUI.num(sh.cost)}`, 0, by + 33, 12, '#ffffff', 'center', 3, 900);
        });
    }
    GUI.ribbon(ctx, 158 - CONFIG.edgeX(), 36 - V.y, 'WORLD MAP', '#f0423a', 27);
    GUI.chip(ctx, W - 176 + CONFIG.edgeX(), 18 - V.y, 156, 'coin', GUI.num(coins));
    if (this.shopCard) this.drawCard(ctx, t);
  },

  /* "Level 3" sign before the clock starts */
  drawIntro(ctx, g) {
    const W = CONFIG.W,
      age = CONFIG.INTRO - g.introT,
      k = Math.min(1, age / 0.25) - 1,
      s = 0.7 + 0.3 * (1 + 2.7 * k * k * k + 1.7 * k * k),
      out = Math.min(1, g.introT / 0.2);
    ctx.save();
    ctx.globalAlpha = out;
    ctx.fillStyle = 'rgba(60,24,4,.45)';
    CONFIG.fill(ctx);
    const z = s * CONFIG.folkZoom();
    ctx.translate(W / 2, 270);
    ctx.scale(z, z);
    ctx.translate(-W / 2, -270);
    GUI.box(ctx, 270, 176, 420, g.challenge ? 246 : 190, `LEVEL ${g.level}`, '#ff4f86');
    g.perks.forEach((key, i) => {
      const b = Boosts.item(key),
        x = W / 2 + (i - (g.perks.length - 1) / 2) * 210;
      GUI.card(ctx, x - 100, 434, 200, 42, true);
      GUI.icon(ctx, b.icon, x - 78, 455, 14);
      GUI.fit(ctx, b.say, x + 14, 456, 17, 150, '#a83a08');
    });
    GUI.icon(ctx, 'coin', 352, 252, 26);
    Art.text(ctx, GUI.num(g.target), 388, 253, 36, '#ffffff', 'left', 7, 900);
    GUI.icon(ctx, 'clock', 520, 252, 25);
    Art.text(ctx, UI.clock(g.time), 554, 253, 36, '#ffffff', 'left', 7, 900);
    const c = { EASY: '#4cc832', MEDIUM: '#ffb31a', HARD: '#f0382e' }[g.diff.label];
    const pw = g.twist ? 300 : 140;
    Art.rr(ctx, W / 2 - pw / 2, 300, pw, 36, 18);
    ctx.fillStyle = GUI.gloss(ctx, g.twist ? '#a050e8' : c, 300, 36);
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    Art.text(ctx, g.twist ? g.twistName : g.diff.label, W / 2, 318, 20, '#ffffff', 'center', 5, 900);
    if (g.challenge) this.drawChallenge(ctx, g, 296, 350, 368);
    ctx.restore();
  },
};
