/* =====================================================================
   DAILY – reasons to come back tomorrow, without punishing anyone:
   - a GIFT every day. After a missed day you simply go on where you were.
   - TODAY'S SPECIAL: a shift with a twist, a different one every day, with
     a prize for the first time you reach the goal.
   ===================================================================== */
const Daily = {
  GIFTS: [
    { shells: 100, item: '' },
    { shells: 0, item: 'time' },
    { shells: 250, item: '' },
    { shells: 0, item: 'calm' },
    { shells: 500, item: '' },
    { shells: 0, item: 'cash' },
    { shells: 1000, item: 'double' },
  ],
  TWISTS: [
    { key: 'gulls', name: 'SEAGULL PARTY', desc: 'Seagulls everywhere! Shoo them off for 15 shells each.', icon: 'bolt' },
    { key: 'night', name: 'NEON NIGHT', desc: 'It is Neon Rush all shift long: everyone pays 50% more.', icon: 'star' },
    { key: 'feast', name: 'HUNGRY CROWD', desc: 'Everyone orders three things, but they wait longer.', icon: 'plate' },
    { key: 'turbo', name: 'TURBO KITCHEN', desc: '', icon: 'flame' },
    { key: 'dry', name: 'NO DRINKS TODAY', desc: 'The drinks truck broke down. They only want food!', icon: 'happy' },
    { key: 'rich', name: 'BIG SPENDERS', desc: 'Tips are four times as big, but nobody likes to wait.', icon: 'coin' },
  ],
  /* today as a number: one more every midnight, local time */
  day() {
    const d = new Date();
    return Math.floor((d.getTime() / 60000 - d.getTimezoneOffset()) / 1440);
  },

  /* ---------- the gift ---------- */
  taken() {
    return Save.data.giftN || 0;
  },
  ready() {
    const last = Save.data.giftDay || 0,
      now = this.day();
    return now > last || now < last - 1;
  }, // (a clock that was wrong once must not lock the gifts)
  claim() {
    if (!this.ready()) return false;
    const g = this.GIFTS[this.taken() % 7];
    Save.data.coins += g.shells;
    if (g.item) Boosts.set(g.item, Boosts.have(g.item) + 1);
    if (g.item === 'double' && !Save.data.armed) Save.data.armed = 'double';
    Save.data.giftN = this.taken() + 1;
    Save.data.giftDay = this.day();
    Save.write();
    return true;
  },

  /* ---------- today's special ---------- */
  twist() {
    return this.TWISTS[this.day() % this.TWISTS.length];
  },
  done() {
    return Save.data.specialDay === this.day();
  },
  prize() {
    const d = CONFIG.diff();
    return Math.min(1500, Math.round((CONFIG.targetFor(Save.data.unlocked) * d.target * d.time) / 60 / 10) * 10);
  }, // as much as the goal of your level
  news() {
    return this.ready() || (!this.done() && Save.data.unlocked > 1);
  },
  begin(game) {
    const T = this.twist();
    game.twist = T.key;
    game.twistName = T.name;
    game.twistPrize = this.done() ? 0 : this.prize();
    if (T.key === 'gulls') game.gullT = 6;
  },
  finish(game) {
    if (!game.twist || !game.twistPrize || game.earned < game.target) return;
    Save.data.specialDay = this.day();
    Save.data.coins += game.twistPrize;
    game.twistWon = true;
    Awards.add('specials');
  },
  patience(game) {
    return game.twist === 'feast' ? 1.5 : game.twist === 'rich' ? 0.75 : 1;
  },

  /* ---------- the screen ---------- */
  spot(i) {
    return 45 + i * 125;
  },
  build(ui, app) {
    const n = this.taken() % 7;
    if (this.ready())
      ui.btn(
        this.spot(n) + 8,
        222,
        104,
        38,
        'OPEN',
        () => {
          if (this.claim()) {
            Sfx.play('award');
            FX.flash = 0.3;
            FX.flashColor = '#ffe14d';
            ui.build(app);
          }
        },
        '#4cc832',
        { size: 21, pulse: true },
      );
    ui.btn(652, 362, 248, 62, 'PLAY', () => app.loadLevel(Save.data.unlocked, true), '#4cc832', {
      size: 28,
      icon: 'play',
      sub: this.done() ? 'just for fun' : '',
      pulse: !this.done() && !this.ready(),
    });
    ui.btn(370, 478, 220, 52, 'BACK', () => app.go('title'), '#ffffff', { size: 23, icon: 'back' });
  },
  draw(ctx, t, TX) {
    GUI.box(ctx, 24, 40, 912, 428, 'TODAY', '#a050e8');
    const ready = this.ready(),
      n = this.taken() % 7,
      all = !ready && n === 0 && this.taken() > 0;
    this.GIFTS.forEach((g, i) => {
      const x = this.spot(i),
        got = i < n || all,
        now = i === n && ready;
      GUI.card(ctx, x, 92, 120, 176, now);
      Art.text(ctx, `GIFT ${i + 1}`, x + 60, 110, 16, '#d8560e', 'center', 0, 900);
      ctx.save();
      if (got) ctx.globalAlpha = 0.45;
      const b = g.item ? Boosts.item(g.item) : null,
        wob = now ? Math.sin(t * 5) * 0.08 : 0;
      ctx.translate(x + 60, 154);
      ctx.rotate(wob);
      ctx.beginPath();
      ctx.arc(0, 0, 30, 0, 7);
      ctx.fillStyle = Art.lin(ctx, 0, -30, 0, 30, [
        [0, '#ffe9b8'],
        [1, '#ffc870'],
      ]);
      ctx.fill();
      ctx.lineWidth = 3;
      ctx.strokeStyle = '#d98a3a';
      ctx.stroke();
      GUI.icon(ctx, i === 6 ? 'gift' : b ? b.icon : 'coin', 0, 0, 21);
      ctx.restore();
      if (g.shells) Art.text(ctx, `${CONFIG.CURRENCY}${GUI.num(g.shells)}`, x + 60, b ? 194 : 202, 18, TX, 'center', 0, 900);
      if (b) GUI.fit(ctx, b.name, x + 60, g.shells ? 212 : 202, 14.5, 108, '#8a3ac8');
      if (got) {
        GUI.icon(ctx, 'check', x + 60, 241, 13);
      } else if (!now) Art.text(ctx, i === n ? 'tomorrow' : 'later', x + 60, 242, 14.5, '#a08a68', 'center', 0, 600);
    });
    Art.text(ctx, 'One gift every day. If you miss a day, you lose nothing.', 480, 286, 15.5, '#8a5a2a', 'center', 0, 600);
    const T = this.twist(),
      done = this.done();
    GUI.card(ctx, 45, 306, 870, 140, !done);
    UI.badge(ctx, 100, 376, T.icon);
    Art.text(ctx, "TODAY'S SPECIAL SHIFT", 146, 330, 15, '#8a5a2a', 'left', 0, 900);
    GUI.fit(ctx, T.name, 146, 356, 27, 480, '#d8560e', 'left');
    GUI.fit(ctx, T.key === 'turbo' ? CONFIG.ruin().turbo : T.desc, 146, 385, 16.5, 490, TX, 'left', 0, 600);
    if (done) {
      GUI.icon(ctx, 'check', 156, 418, 11);
      Art.text(ctx, 'Prize won! A new special comes tomorrow.', 176, 419, 16, '#2a8a1a', 'left', 0, 900);
    } else
      GUI.fit(
        ctx,
        `Reach the goal of level ${Save.data.unlocked} to win ${CONFIG.CURRENCY}${GUI.num(this.prize())}`,
        146,
        419,
        17,
        490,
        '#8a3ac8',
        'left',
      );
  },
};
