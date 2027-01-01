/* =====================================================================
   MISSIONS – every difficulty has its own three jobs: a small, a middle
   and a big one. They only count while you play on that difficulty, over
   as many shifts as you need. The harder the difficulty, the better the
   prize: more shells, better boosts and more points for your CHEF RANK.
   A new rank gives a gift and better pay for good.
   Saved in Save.data.jobs[difficulty]: { k: kind, n: how many, from:
   counter at the start, pay: shells, gift, size, shop, who, told }.
   The counters are the ones of the achievements (Awards.stat).
   ===================================================================== */
const Missions = {
  KINDS: [
    { k: 'served', icon: 'happy', n: [15, 40, 80], text: m => `Serve ${m.n} customers` },
    { k: 'food', icon: 'plate', n: [10, 25, 50], text: m => `${CONFIG.SHOPS[m.shop].name}: sell ${m.n} dishes` },
    { k: 'five', icon: 'star', n: [5, 15, 35], text: m => `Get ${m.n} five-star comments` },
    { k: 'drinks', icon: 'soda', n: [10, 25, 50], text: m => `Serve ${m.n} drinks` },
    { k: 'quick', icon: 'clock', n: [8, 20, 40], text: m => `Serve ${m.n} customers super fast` },
    {
      k: 'friend',
      icon: 'heart',
      n: [1, 3, 5],
      text: m => `${CONFIG.SHOPS[m.shop].name}: serve ${Regulars.LIST[m.who].name}${m.n === 1 ? '' : ` ${m.n} times`}`,
    },
    { k: 'earned', icon: 'coin', n: [2, 5, 12], text: m => `Earn ${GUI.num(m.n)} shells from orders` },
    { k: 'fevers', icon: 'flame', n: [2, 5, 12], text: m => `Start FEVER ${m.n} times` },
    { k: 'gulls', icon: 'bolt', n: [2, 5, 10], text: m => `Chase away ${m.n} seagulls` },
    { k: 'wins', icon: 'levels', n: [1, 3, 6], text: m => (m.n === 1 ? 'Reach the goal of a shift' : `Reach the goal in ${m.n} shifts`) },
    { k: 'stars', icon: 'star', n: [2, 6, 12], text: m => `Win ${m.n} stars` },
    {
      k: 'stay',
      icon: 'sad',
      n: [1, 2, 4],
      text: m => (m.n === 1 ? 'A shift where nobody walks out' : `${m.n} shifts where nobody walks out`),
    },
    {
      k: 'challenges',
      icon: 'check',
      n: [1, 3, 6],
      text: m => (m.n === 1 ? 'Finish a shift challenge' : `Finish ${m.n} shift challenges`),
    },
  ],
  PAY: [0.25, 0.6, 1.5], // part of the goal of your level
  /* more: that pay times this. many: how much longer the counting jobs are. gifts: one of these comes with the small, middle and big job. */
  MODES: [
    { d: 'easy', name: 'EASY', color: '#4cc832', more: 1, many: 1, points: 1, gifts: [[], [], ['time', 'calm']] },
    { d: 'normal', name: 'MEDIUM', color: '#ffb31a', more: 1.5, many: 1.25, points: 2, gifts: [[], ['time', 'calm'], ['cash']] },
    { d: 'hard', name: 'HARD', color: '#f0382e', more: 2.5, many: 1.5, points: 3, gifts: [['time', 'calm'], ['cash'], ['double', 'gold']] },
  ],
  /* at: points needed. gift: a boost from js/boosts.js */
  RANKS: [
    { name: 'DISHWASHER', at: 0, gift: '' },
    { name: 'KITCHEN HELPER', at: 2, gift: 'time' },
    { name: 'LINE COOK', at: 6, gift: 'calm' },
    { name: 'GRILL COOK', at: 14, gift: 'cash' },
    { name: 'SOUS CHEF', at: 26, gift: 'double' },
    { name: 'HEAD CHEF', at: 44, gift: 'double' },
    { name: 'MASTER CHEF', at: 70, gift: 'gold' },
    { name: 'BEACH LEGEND', at: 110, gift: 'gold' },
  ],
  STEP: 0.02, // better pay per rank

  /* ---------- the three missions of one difficulty (d) ---------- */
  mode(d) {
    return this.MODES.find(q => q.d === d);
  },
  kind(m) {
    return this.KINDS.find(q => q.k === m.k);
  },
  text(m) {
    return this.kind(m).text(m);
  },
  count(m) {
    return Awards.stat(`${m.k === 'friend' ? `friend_${m.who}` : m.k === 'food' ? `food_${m.shop}` : m.k}@${m.d}`);
  },
  have(m) {
    return Math.max(0, Math.min(m.n, this.count(m) - m.from));
  },
  isDone(m) {
    return this.have(m) >= m.n;
  },
  goal(d) {
    const D = CONFIG.DIFFICULTY[d];
    return (CONFIG.targetFor(Save.data.unlocked) * D.target * D.time) / 60;
  },
  fresh(d, k, size) {
    const q = this.KINDS.find(z => z.k === k),
      M = this.mode(d),
      own = Save.data.owned,
      G = M.gifts[size],
      pay = Math.round((this.goal(d) * this.PAY[size] * M.more) / 10) * 10;
    const m = {
      d,
      k,
      size,
      n: q.n[size],
      from: 0,
      pay: Math.max(20, Math.min(3000 * M.more, pay)),
      gift: G.length ? G[Math.floor(Math.random() * G.length)] : '',
      shop: own[Math.floor(Math.random() * own.length)],
      who: 0,
      told: false,
    };
    m.who = Regulars.here(m.shop)[Math.floor(Math.random() * 8)];
    if (k === 'earned') m.n = Math.round((this.goal(d) * q.n[size]) / 50) * 50;
    else if (q.n[0] >= 5) m.n = Math.round((m.n * M.many) / 5) * 5;
    m.from = this.count(m);
    return m;
  },
  list(d) {
    const J = (Save.data.jobs = Save.data.jobs || {});
    if (!J[d]) {
      J[d] = [this.fresh(d, 'served', 0), this.fresh(d, 'food', 0), this.fresh(d, 'five', 1)];
      const old = Save.data.mis; // missions from before there were difficulties: keep them, with what was done
      if (old && d === Save.data.difficulty) {
        old.forEach((m, i) => {
          const had = m.k === 'friend' ? Regulars.visits(m.who) : Awards.stat(m.k === 'food' ? `food_${m.shop}` : m.k),
            f = this.fresh(d, m.k, m.size);
          f.n = m.n;
          f.shop = m.shop;
          f.who = m.who;
          f.pay = Math.max(f.pay, m.pay);
          f.told = m.told;
          f.from = 0;
          f.from = this.count(f) - Math.max(0, had - m.from);
          J[d][i] = f;
        });
        Save.data.mis = null;
      }
    }
    J[d].forEach((m, i) => {
      // from before every restaurant had its own regulars: name one where they live now
      if (m.k !== 'friend' || Regulars.here(m.shop).includes(m.who)) return;
      const home = Save.data.owned.find(s => Regulars.here(s).includes(m.who));
      if (home) m.shop = home;
      else J[d][i] = this.fresh(d, 'friend', m.size);
    });
    return J[d];
  },
  ready(d) {
    return this.list(d).some(m => this.isDone(m));
  },
  anyReady() {
    return this.MODES.some(M => this.ready(M.d));
  },
  put(d, i) {
    const L = this.list(d),
      avoid = L.map(m => m.k),
      kinds = this.KINDS.filter(q => !avoid.includes(q.k) && (q.k !== 'gulls' || Save.data.unlocked >= CONFIG.GULL.fromLevel));
    L[i] = this.fresh(d, kinds[Math.floor(Math.random() * kinds.length)].k, i);
  },
  give(key) {
    Boosts.set(key, Boosts.have(key) + 1);
    if (Boosts.prize(key) && !Save.data.armed) Save.data.armed = key;
  },
  claim(d, i) {
    const m = this.list(d)[i];
    if (!this.isDone(m)) return false;
    const was = this.rank();
    Save.data.coins += m.pay;
    if (m.gift) this.give(m.gift);
    Save.data.misN = this.total() + this.mode(d).points;
    this.up = null;
    if (this.rank() > was) {
      this.up = this.RANKS[this.rank()];
      this.give(this.up.gift);
    }
    this.put(d, i);
    Save.write();
    return true;
  },
  canSwap() {
    return Save.data.swapDay !== Daily.day();
  },
  swap(d, i) {
    if (!this.canSwap() || this.isDone(this.list(d)[i])) return false;
    Save.data.swapDay = Daily.day();
    this.put(d, i);
    Save.write();
    return true;
  },

  /* ---------- the chef rank ---------- */
  up: null, // the rank you just reached
  total() {
    return Save.data.misN || 0;
  },
  rank() {
    let r = 0;
    this.RANKS.forEach((R, i) => {
      if (this.total() >= R.at) r = i;
    });
    return r;
  },
  pay() {
    return 1 + this.STEP * this.rank();
  },

  /* ---------- counting, called by the game ---------- */
  served(c) {
    for (const o of c.order) {
      if (o.id === 'soda') Awards.add('drinks');
      else Awards.add('food_' + Save.data.shop);
    }
    if (c.frac > 0.6) Awards.add('quick');
    if (!c.critic && !c.rude) Awards.add(`friend_${c.who}`);
  },
  finish(g) {
    const s = CONFIG.starsFor(g.earned, g.target);
    Awards.add('stars', s);
    if (s > 0) Awards.add('wins');
    if (!g.lost && g.served >= 6) Awards.add('stay');
    this.check(g);
  },
  check(g) {
    if (Save.locked) return; // the tutorial does not count
    for (const m of this.list(Save.data.difficulty))
      if (!m.told && this.isDone(m)) {
        m.told = true;
        if (!g.over) {
          Sfx.play('award');
          FX.float('MISSION DONE!', CONFIG.W / 2, 400, '#7af0ff', 32, 2.6);
          FX.float(this.text(m), CONFIG.W / 2, 432, '#ffffff', 21, 2.6);
        }
      }
  },

  /* ---------- the screen ---------- */
  back: 'title', // where BACK goes
  tab: 'normal', // the difficulty you are looking at
  open(app, back) {
    this.back = back;
    this.tab = Save.data.difficulty;
    if (!this.ready(this.tab)) for (const M of this.MODES) if (this.ready(M.d)) this.tab = M.d;
    app.go('missions');
  },
  build(ui, app) {
    this.MODES.forEach((M, i) =>
      ui.btn(
        45 + i * 134,
        154,
        126,
        36,
        M.name,
        () => {
          this.tab = M.d;
          ui.build(app);
        },
        M.d === this.tab ? M.color : '#ffffff',
        { size: 19, alert: M.d !== this.tab && this.ready(M.d) },
      ),
    );
    this.list(this.tab).forEach((m, i) => {
      const y = 196 + i * 86;
      if (this.isDone(m))
        ui.btn(
          722,
          y + 38,
          176,
          38,
          'GET PRIZE',
          () => {
            if (this.claim(this.tab, i)) {
              Sfx.play(this.up ? 'win' : 'award');
              FX.flash = 0.3;
              FX.flashColor = '#ffe14d';
              ui.build(app);
            }
          },
          '#4cc832',
          { size: 20, pulse: true },
        );
      else if (this.canSwap())
        ui.btn(
          759,
          y + 42,
          102,
          32,
          'SWAP',
          () => {
            if (this.swap(this.tab, i)) {
              Sfx.play('tap');
              ui.build(app);
            }
          },
          '#ffffff',
          { size: 16, icon: 'retry' },
        );
    });
    ui.btn(
      370,
      478,
      220,
      52,
      'BACK',
      () => {
        this.up = null;
        app.go(this.back);
      },
      '#ffffff',
      { size: 23, icon: 'back' },
    );
  },
  draw(ctx, t, TX) {
    GUI.box(ctx, 24, 40, 912, 428, 'MISSIONS', '#12a8a0');
    const r = this.rank(),
      R = this.RANKS[r],
      N = this.RANKS[r + 1],
      n = this.total(),
      M = this.mode(this.tab),
      P = M.points;
    GUI.card(ctx, 45, 76, 870, 72, this.up !== null);
    UI.badge(ctx, 90, 112, 'trophy');
    Art.text(ctx, this.up ? 'NEW CHEF RANK!' : 'YOUR CHEF RANK', 134, 89, 13, '#8a5a2a', 'left', 0, 900);
    GUI.fit(ctx, R.name, 134, 111, 23, 250, '#d8560e', 'left');
    Art.text(
      ctx,
      r ? `+${Math.round(r * this.STEP * 100)}% shells on every order` : 'Finish missions to move up',
      134,
      134,
      14,
      TX,
      'left',
      0,
      600,
    );
    if (N) {
      GUI.fit(ctx, `NEXT: ${N.name}`, 400, 89, 13.5, 330, '#8a5a2a', 'left');
      GUI.bar(ctx, 400, 98, 330, 22, (n - R.at) / (N.at - R.at), '#12a8a0');
      Art.text(ctx, `${n - R.at} / ${N.at - R.at} points`, 565, 110, 14, '#ffffff', 'center', 4, 900);
      GUI.fit(
        ctx,
        `Gift: ${Boosts.item(N.gift).name}, and ${Math.round(this.STEP * 100)}% better pay for good`,
        400,
        134,
        14,
        330,
        '#8a3ac8',
        'left',
      );
    } else GUI.fit(ctx, `Highest rank! ${GUI.num(n)} points.`, 400, 112, 19, 330, '#8a3ac8', 'left');
    if (this.up) {
      GUI.icon(ctx, 'gift', 822, 101, 17 + Math.sin(t * 5) * 1.5);
      GUI.fit(ctx, `You got ${Boosts.item(this.up.gift).name}`, 822, 134, 14, 170, '#8a3ac8', 'center');
    } else {
      GUI.icon(ctx, 'star', 776, 112, 14);
      Art.text(ctx, `${GUI.num(n)} point${n === 1 ? '' : 's'}`, 798, 113, 17, TX, 'left', 0, 900);
    }
    GUI.fit(
      ctx,
      `Counts when you play on ${M.name}  ·  +${P} rank point${P === 1 ? '' : 's'} each`,
      458,
      173,
      16,
      450,
      '#8a5a2a',
      'left',
      0,
      600,
    );
    this.list(this.tab).forEach((m, i) => {
      const y = 196 + i * 86,
        done = this.isDone(m),
        h = this.have(m);
      GUI.card(ctx, 45, y, 870, 80, done);
      UI.badge(ctx, 90, y + 40, this.kind(m).icon);
      GUI.fit(ctx, this.text(m), 134, y + 24, 20, 550, '#d8560e', 'left');
      GUI.bar(ctx, 134, y + 43, 550, 23, h / m.n, M.color);
      Art.text(ctx, `${GUI.num(h)} / ${GUI.num(m.n)}`, 409, y + 55.5, 15, '#ffffff', 'center', 4, 900);
      GUI.fit(
        ctx,
        `${CONFIG.CURRENCY}${GUI.num(m.pay)}${m.gift ? ` + ${Boosts.item(m.gift).name}` : ''}`,
        810,
        y + (done || this.canSwap() ? 22 : 41),
        18,
        194,
        '#8a3ac8',
        'center',
      );
    });
  },
  /* small list beside the PAUSED window */
  drawSmall(ctx, x, y, TX) {
    const M = this.mode(Save.data.difficulty);
    Art.text(ctx, `${M.name} MISSIONS`, x + 126, y - 14, 20, '#ffffff', 'center', 5, 900);
    this.list(M.d).forEach((m, i) => {
      const q = y + i * 74,
        done = this.isDone(m),
        h = this.have(m);
      GUI.card(ctx, x, q, 252, 66, done);
      const ic = done ? 'check' : this.kind(m).icon;
      if (ic === 'soda') Art.food(ctx, 'soda', x + 26, q + 33, 0.42);
      else GUI.icon(ctx, ic, x + 26, q + 32, 14);
      GUI.fit(ctx, this.text(m), x + 50, q + 21, 15, 192, TX, 'left', 0, 600);
      GUI.bar(ctx, x + 50, q + 35, 192, 19, h / m.n, M.color);
      Art.text(ctx, done ? 'DONE!' : `${GUI.num(h)} / ${GUI.num(m.n)}`, x + 146, q + 45.5, 13, '#ffffff', 'center', 3, 900);
    });
  },
};
