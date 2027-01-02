/* =====================================================================
   REVIEWS – every customer says what they think, and it is about what
   really happened: how long they waited, how hot the food was, whether
   something was burning. The stars they give make up the shift's rating
   and slowly change the reputation of that restaurant (saved per shop):
   a good name brings more customers and bigger tips, a bad one fewer.
   ===================================================================== */
const Reviews = {
  START: 3, // reputation of a new restaurant, 1–5
  PULL: 0.07, // how far one review moves it
  FRESH: 9,
  COLD: 24, // seconds on a plate: up to FRESH it is hot, from COLD on it is cold
  STAY: 1.9, // seconds a customer stands there talking
  EAT: 0.9, // of which: seconds of eating, before they show how they liked it
  // spawn: multiplier on the time between customers; tips: multiplier on tips
  TIERS: [
    { at: 4.4, name: 'FAMOUS', color: '#a050e8', spawn: 0.8, tips: 1.5, desc: 'lots more customers, tips +50%' },
    { at: 3.7, name: 'POPULAR', color: '#3cb828', spawn: 0.9, tips: 1.25, desc: 'more customers, tips +25%' },
    { at: 2.7, name: 'NICE PLACE', color: '#f09a1a', spawn: 1, tips: 1, desc: 'good reviews bring more customers' },
    { at: 1.9, name: 'QUIET', color: '#e0641c', spawn: 1.15, tips: 0.75, desc: 'fewer customers, smaller tips' },
    { at: 0, name: 'AVOIDED', color: '#e8382c', spawn: 1.3, tips: 0.5, desc: 'few customers, tiny tips' },
  ],
  LINES: {
    best: ['Fast AND piping hot!', 'Wow, hot and so quick!', 'Best service on the beach!', "Perfect! I'll tell my friends!"],
    bestCool: ['Fast AND super fresh!', 'Wow, fresh and so quick!', 'Best service on the beach!', "Perfect! I'll tell my friends!"],
    fast: ['That was fast!', 'Wow, no waiting at all!', 'Speedy service!', 'Here already? Amazing!'],
    hot: ['Mmm, nice and hot!', 'Fresh off the heat. Yum!', 'Piping hot, just how I like it!', 'Hot and tasty!'],
    hotCool: ['Mmm, so fresh!', 'Made just for me. Yum!', 'Lovely and fresh!', 'Fresh and tasty!'],
    ok: ['Pretty good, thanks!', 'Not bad at all.', 'Tasty! A bit quicker next time?', 'Nice little place.'],
    slowHot: ['Slow, but nice and hot!', 'Worth the wait... just about.', 'Hot food, long wait.'],
    slowCool: ['Slow, but nice and fresh!', 'Worth the wait... just about.', 'Fresh food, long wait.'],
    slow: ['That took ages...', 'The service was so slow!', 'I nearly gave up waiting.', 'Finally! I was starving.'],
    cold: ['My food was cold!', 'Brr, this went cold.', 'How long was this sitting there?'],
    coldCool: ['This is not very fresh.', 'It was all warm!', 'How long was this sitting there?'],
    again: ['Was this reheated?', 'Tastes a bit warmed up...', 'Hmm, not very fresh.'],
    againCool: ['Has this been here a while?', 'Tastes a bit old...', 'Hmm, not very fresh.'],
    smoke: ['Is something burning?', 'Good food, smoky kitchen!', 'Cough! What is that smell?'],
    smokeMelt: ['Is something melting?', 'Good food, sticky kitchen!', 'Oh no, what a puddle!'],
    smokeSoggy: ['Is something overcooked?', 'Good food, messy kitchen!', 'Oh dear, what is in that pot?'],
    left: ["Too slow! I'm leaving!", 'I waited forever!', "I'm going somewhere else!", 'Still no food? Bye!'],
  },
  last: '',

  rep(id) {
    return (Save.data.rep || {})[id || Save.data.shop] || this.START;
  },
  tier(id) {
    const r = this.rep(id);
    return this.TIERS.find(t => r >= t.at);
  },

  /* How good one served dish is: null for drinks, else 0.5 fresh, 0 warm, -0.8 reheated, -1.5 cold. */
  quality(id, spec) {
    if (id === 'soda') return null;
    const age = spec.age || 0;
    return age >= this.COLD ? -1.5 : spec.again ? -0.8 : spec.kept || age > this.FRESH ? 0 : 0.5;
  },
  /* What a served customer thinks: { stars, kind }. food: their worst dish, null if they only had drinks. */
  judge(wait, food, combo, smoke) {
    const stars = Math.max(1, Math.min(5, 2.3 + 2.2 * wait + (food === null ? 0.2 : food) + (combo ? 0.3 : 0) - (smoke ? 0.4 : 0)));
    const fresh = food === 0.5,
      quick = wait >= 0.65,
      slow = wait < 0.35;
    const kind =
      food === -1.5
        ? 'cold'
        : slow
          ? fresh
            ? 'slowHot'
            : 'slow'
          : food === -0.8
            ? 'again'
            : smoke
              ? 'smoke'
              : quick
                ? fresh
                  ? 'best'
                  : 'fast'
                : fresh
                  ? 'hot'
                  : 'ok';
    return { stars, kind };
  },
  line(kind) {
    if (kind === 'smoke' && CONFIG.ruinKind() !== 'burn') kind = CONFIG.ruinKind() === 'melt' ? 'smokeMelt' : 'smokeSoggy';
    const cool = { best: 'bestCool', hot: 'hotCool', slowHot: 'slowCool', cold: 'coldCool', again: 'againCool' }[kind],
      list = this.LINES[cool && CONFIG.servedCold() ? cool : kind].filter(l => l !== this.last);
    return (this.last = list[Math.floor(Math.random() * list.length)]);
  },
  /* A customer speaks: show the bubble, count the stars, move the reputation. */
  add(game, c, r) {
    const text = r.text || Talk.fit(c, this.line(r.kind)),
      was = this.tier(),
      n = c.critic ? Shift.CRITIC.reviews : c.reg.review || 1;
    c.says = { text, stars: r.stars };
    c.stay = this.STAY;
    game.reviews.push({ name: c.critic ? c.reg.who : c.reg.name, text, stars: r.stars, kind: r.kind });
    const rep = (Save.data.rep = Save.data.rep || {}),
      id = Save.data.shop;
    for (let i = 0; i < n; i++) {
      game.ratings.push(r.stars);
      rep[id] = this.rep(id) + (r.stars - this.rep(id)) * this.PULL;
    }
    this.keep(id, { w: c.who, n: c.critic ? c.reg.who : c.reg.name, t: text, s: r.stars, k: r.kind });
    if (r.stars >= 4.5) Awards.add('five');
    if (c.critic && r.text) Shift.verdict(game, c, r);
    else if (c.critic) Shift.left(c);
    const now = this.tier();
    if (now !== was && !game.told.includes(now.name)) {
      // say it once per shift, also when the score hovers on the edge
      game.told.push(now.name);
      const up = now.at > was.at;
      Sfx.play(up ? 'win' : 'lose');
      FX.float(up ? `REPUTATION UP: ${now.name}!` : `REPUTATION DOWN: ${now.name}`, CONFIG.W / 2, 366, up ? '#ffe14d' : '#ff8a7a', 27, 2.4);
      FX.float(now.desc, CONFIG.W / 2, 396, '#ffffff', 20, 2.4);
    }
  },

  color: s => (s >= 3.8 ? '#3cb828' : s >= 2.7 ? '#f0a01a' : '#e8382c'),
  /* five small stars, filled up to r */
  stars(ctx, x, y, r, size, gap) {
    for (let i = 0; i < 5; i++) {
      const sx = x + (i - 2) * gap,
        part = Math.max(0, Math.min(1, r - i));
      GUI.icon(ctx, 'star', sx, y, size, true);
      if (part >= 0.98) GUI.icon(ctx, 'star', sx, y, size);
      else if (part > 0.02) {
        ctx.save();
        ctx.beginPath();
        ctx.rect(sx - size * 1.1, y - size * 1.2, size * 2.2 * part, size * 2.4);
        ctx.clip();
        GUI.icon(ctx, 'star', sx, y, size);
        ctx.restore();
      }
    }
  },
  /* the speech bubble, in the customer's own (bigger) units */
  drawBubble(ctx, c) {
    const age = this.STAY - c.stay,
      k = Math.max(0.05, Math.min(1, age / 0.16)),
      s = c.says,
      w = Math.max(178, Math.min(288, GUI.width(ctx, s.text, 23, 600) + 36)),
      two = GUI.width(ctx, s.text, 23, 600) > 254,
      h = two ? 98 : 72,
      y = 208 - h;
    ctx.save();
    ctx.translate(c.x, 224);
    ctx.scale(k * (1 + 0.12 * Math.sin(k * Math.PI)), k * (1 + 0.12 * Math.sin(k * Math.PI)));
    ctx.translate(-c.x, -224);
    ctx.save();
    ctx.shadowColor = 'rgba(0,0,0,.25)';
    ctx.shadowBlur = 8;
    ctx.shadowOffsetY = 3;
    Art.rr(ctx, c.x - w / 2, y, w, h, 22);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    ctx.restore();
    Art.rr(ctx, c.x - w / 2, y, w, h, 22);
    ctx.lineWidth = 4;
    ctx.strokeStyle = this.color(s.stars);
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(c.x - 12, 205);
    ctx.lineTo(c.x, 224);
    ctx.lineTo(c.x + 12, 205);
    ctx.fillStyle = '#ffffff';
    ctx.fill();
    ctx.stroke();
    ctx.fillRect(c.x - 11, 200, 22, 6);
    this.stars(ctx, c.x, y + 20, Math.round(s.stars), 11, 26);
    GUI.wrap(ctx, s.text, c.x, y + (two ? 63 : 49), 23, 254, 25, '#5a2e12', 'center');
    ctx.restore();
  },
  /* ---------- the window behind the stars: what people said last, and what would make them happier ----------
     Save.data.said[shop]: the newest comments first, { w: whose face, n: name, t: text, s: stars, k: kind } */
  KEEP: 30,
  keep(id, note) {
    const all = (Save.data.said = Save.data.said || {});
    all[id] = [note, ...(all[id] || [])].slice(0, this.KEEP);
  },
  said() {
    return (Save.data.said || {})[Save.data.shop] || [];
  },
  // kinds: the comments that point at it; upg: the upgrade that helps
  ADVICE: [
    {
      key: 'wait',
      kinds: ['slow', 'slowHot', 'left'],
      icon: 'clock',
      name: 'They wait too long',
      count: 'said it was slow, or left',
      how: 'Never let the kitchen stand still, and serve the most impatient customer first.',
      upg: 'speed',
    },
    {
      key: 'cold',
      kinds: ['cold'],
      icon: 'plate',
      name: 'Food sits on the plate too long',
      count: 'got old food',
      how: 'Hand food over as soon as it is on the plate.',
      upg: 'plates',
    },
    {
      key: 'again',
      kinds: ['again'],
      icon: 'flame',
      name: 'They notice old food',
      count: 'got food that was kept too long',
      how: '',
      upg: 'keepwarm',
    },
    { key: 'smoke', kinds: ['smoke'], icon: 'pan', name: '', count: '', how: '', upg: 'nonstick' },
    {
      key: 'ok',
      kinds: ['ok', 'hot', 'fast'],
      icon: 'star',
      name: 'Nearly perfect',
      count: 'were almost fully happy',
      how: 'Be quick AND serve it fresh: that is what gets you 5 stars.',
      upg: 'patience',
    },
  ],
  /* the words of one piece of advice (what: name, count or how); some depend on the restaurant */
  words(a, what) {
    return a.key === 'smoke'
      ? CONFIG.ruin()[what]
      : a.key === 'again' && what === 'how'
        ? `Take food out of the ${CONFIG.keeper().toLowerCase()} before it goes off.`
        : a[what];
  },
  hits(a) {
    return this.said().filter(q => a.kinds.includes(q.k)).length;
  },
  /* the biggest problems first, three at most; "nearly perfect" only when there is room left */
  advice() {
    const bad = this.ADVICE.filter(a => a.key !== 'ok' && this.hits(a) > 0).sort((a, b) => this.hits(b) - this.hits(a)),
      ok = this.ADVICE.filter(a => a.key === 'ok' && this.hits(a) > 0);
    return bad.concat(ok).slice(0, 3);
  },
  /* the name of the upgrade that helps, '' when it is finished */
  helps(a) {
    const u = CONFIG.shopUpgrades().find(([k]) => k === a.upg);
    return u && Save.upg(a.upg) < u[1].costs.length ? u[1].name : '';
  },
  page: 0,
  ROWS: 4,
  open(app) {
    this.page = 0;
    app.go('reviews');
  },
  build(ui, app) {
    const pages = Math.ceil(this.said().length / this.ROWS);
    if (pages > 1) {
      UI.btn(
        330,
        151,
        48,
        32,
        '',
        () => {
          this.page--;
          UI.build(App);
        },
        '#22e4ff',
        { icon: 'prev', disabled: this.page <= 0, pad: true },
      );
      UI.btn(
        428,
        151,
        48,
        32,
        '',
        () => {
          this.page++;
          UI.build(App);
        },
        '#22e4ff',
        { icon: 'next', disabled: this.page >= pages - 1, pad: true },
      );
    }
    UI.btn(254, 478, 220, 52, 'BACK', () => app.go('title'), '#ffffff', { size: 23, icon: 'back' });
    UI.btn(486, 478, 220, 52, 'UPGRADES', () => app.go('upgrades'), '#22e4ff', { size: 23, icon: 'upgrade', alert: UI.canUpgrade() });
  },
  draw(ctx, t, TX) {
    const list = this.said(),
      rep = this.rep(),
      T = this.tier(),
      i = this.TIERS.indexOf(T),
      RED = '#d8560e';
    GUI.box(ctx, 24, 40, 912, 428, 'WHAT CUSTOMERS THINK', '#f0901a');
    // the restaurant's name, its stars, and how far it is to the next step
    GUI.card(ctx, 42, 72, 876, 70, false);
    GUI.fit(ctx, CONFIG.shop().name, 60, 92, 21, 200, RED, 'left');
    Art.text(ctx, T.name, 60, 120, 18, T.color, 'left', 0, 900);
    this.stars(ctx, 350, 107, rep, 15, 34);
    Art.text(ctx, rep.toFixed(1), 450, 108, 27, RED, 'left', 0, 900);
    if (i > 0) {
      const up = this.TIERS[i - 1];
      GUI.bar(ctx, 520, 82, 380, 22, (rep - T.at) / (up.at - T.at), up.color);
      Art.text(ctx, `${Math.max(0.1, up.at - rep).toFixed(1)} more stars to ${up.name}`, 710, 93.5, 14.5, '#ffffff', 'center', 4, 900);
      GUI.fit(ctx, `${up.name}: ${up.desc}`, 710, 123, 15, 376, TX, 'center', 0, 600);
    } else {
      Art.text(ctx, 'The best name in town!', 710, 95, 19, T.color, 'center', 0, 900);
      GUI.fit(ctx, `You get ${T.desc}`, 710, 121, 15, 376, TX, 'center', 0, 600);
    }
    // left: the latest comments
    Art.text(ctx, 'THEY SAID', 46, 168, 19, RED, 'left', 0, 900);
    if (!list.length) {
      GUI.card(ctx, 42, 190, 434, 262, false);
      GUI.icon(ctx, 'happy', 259, 268, 30);
      Art.text(ctx, 'No comments yet', 259, 326, 22, RED, 'center', 0, 900);
      GUI.wrap(ctx, 'Play a shift here and read what your customers say about it.', 259, 364, 16, 340, 21, TX, 'center');
    } else {
      const good = list.filter(q => q.s >= 3.8).length,
        bad = list.filter(q => q.s < 2.7).length;
      [
        ['happy', good],
        ['', list.length - good - bad],
        ['sad', bad],
      ].forEach(([icon, n], k) => {
        if (icon) GUI.icon(ctx, icon, 162 + k * 56, 167, 10);
        else this.drawSoSo(ctx, 162 + k * 56, 167, 10);
        Art.text(ctx, `${n}`, 177 + k * 56, 168, 17, TX, 'left', 0, 900);
      });
      const pages = Math.ceil(list.length / this.ROWS);
      if (pages > 1) Art.text(ctx, `${this.page + 1}/${pages}`, 403, 168, 16, TX, 'center', 0, 900);
      list.slice(this.page * this.ROWS, (this.page + 1) * this.ROWS).forEach((q, k) => this.drawNote(ctx, q, 42, 190 + k * 66, TX));
    }
    // right: what would make them happier
    const tips = list.length ? this.advice() : this.ADVICE.filter(a => ['wait', 'cold', 'smoke'].includes(a.key));
    Art.text(ctx, list.length ? 'WHAT COULD BE BETTER' : 'HOW TO GET 5 STARS', 488, 168, 19, RED, 'left', 0, 900);
    if (!tips.length) {
      GUI.card(ctx, 484, 190, 434, 262, true);
      GUI.icon(ctx, 'trophy', 701, 262, 32 + Math.sin(t * 3));
      Art.text(ctx, 'Nothing at all!', 701, 322, 24, '#2a8a1a', 'center', 0, 900);
      GUI.wrap(ctx, 'Everybody loved it. Keep serving fast and fresh.', 701, 360, 16, 340, 21, TX, 'center');
    }
    tips.forEach((a, k) => {
      const y = 190 + k * 88,
        n = this.hits(a),
        help = this.helps(a);
      GUI.card(ctx, 484, y, 434, 84, false);
      UI.badge(ctx, 520, y + 42, a.icon);
      GUI.fit(
        ctx,
        list.length ? this.words(a, 'name') : ['Be quick', 'Serve it fresh', CONFIG.ruin().short][k],
        556,
        y + 17,
        18,
        350,
        a.key === 'ok' ? '#2a8a1a' : '#c0301c',
        'left',
      );
      const how = this.words(a, 'how'),
        lines = GUI.width(ctx, how, 14, 600) > 350 ? 2 : 1;
      GUI.wrap(ctx, how, 556, y + (lines === 2 ? 44 : 38), 14, 350, 16, TX);
      const foot = [list.length ? `${n} of ${list.length} ${this.words(a, 'count')}` : '', help ? `Helps: ${help}` : '']
        .filter(s => s)
        .join('  ·  ');
      if (foot) GUI.fit(ctx, foot, 556, y + (lines === 2 ? 72 : 62), 13, 350, '#8a3ac8', 'left');
    });
  },
  /* the face between happy and sad */
  drawSoSo(ctx, x, y, s) {
    ctx.beginPath();
    ctx.arc(x, y, s, 0, 7);
    ctx.fillStyle = '#ffd23f';
    ctx.fill();
    ctx.lineWidth = s * 0.16;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.fillStyle = GUI.INK;
    for (const d of [-0.34, 0.34]) {
      ctx.beginPath();
      ctx.arc(x + d * s, y - s * 0.2, s * 0.13, 0, 7);
      ctx.fill();
    }
    ctx.beginPath();
    ctx.moveTo(x - s * 0.4, y + s * 0.35);
    ctx.lineTo(x + s * 0.4, y + s * 0.35);
    ctx.stroke();
  },
  /* one comment: a face that shows how they felt, stars, name and words */
  drawNote(ctx, q, x, y, TX) {
    const im = Art.img('person' + q.w),
      mood = q.s >= 3.8 ? 1 : q.s >= 2.7 ? 0 : q.k === 'left' ? 3 : 2;
    GUI.card(ctx, x, y, 434, 62, false);
    ctx.save();
    Art.rr(ctx, x + 7, y + 6, 50, 50, 10);
    ctx.fillStyle = Art.lin(ctx, 0, y, 0, y + 62, [
      [0, '#9ae4ff'],
      [1, '#ffe9b8'],
    ]);
    ctx.fill();
    ctx.clip();
    if (im) ctx.drawImage(im, mood * 255 + 38, 45, 180, 180, x + 7, y + 6, 50, 50);
    ctx.restore();
    Art.rr(ctx, x + 7, y + 6, 50, 50, 10);
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = this.color(q.s);
    ctx.stroke();
    GUI.fit(ctx, q.n, x + 70, y + 19, 17, 210, '#d8560e', 'left');
    this.stars(ctx, x + 372, y + 18, Math.round(q.s), 9, 22);
    GUI.fit(ctx, `"${q.t}"`, x + 70, y + 43, 16, 352, TX, 'left', 0, 600);
  },
  /* pill with stars and the name of the tier, for the start screen; tap it to read the comments */
  drawPill(ctx, x, y) {
    const T = this.tier(),
      w = 262;
    Art.rr(ctx, x - w / 2, y - 14, w, 28, 14);
    ctx.fillStyle = '#fff6e0';
    ctx.fill();
    ctx.lineWidth = 3;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    this.stars(ctx, x - 71, y, this.rep(), 9, 21);
    Art.text(ctx, T.name, x + 37, y + 1, 16, T.color, 'center', 0, 900);
    ctx.beginPath();
    ctx.arc(x + 114, y, 10, 0, 7);
    ctx.fillStyle = '#2aa8f0';
    ctx.fill();
    ctx.lineWidth = 2;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(x + 111, y - 5);
    ctx.lineTo(x + 117, y);
    ctx.lineTo(x + 111, y + 5);
    ctx.lineWidth = 3;
    ctx.strokeStyle = '#ffffff';
    ctx.stroke();
  },
};
