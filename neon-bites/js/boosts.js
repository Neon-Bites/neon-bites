/* =====================================================================
   BOOSTS – the SHOP on the start screen. A boost is paid with shells and
   works in the next shift. It is only used up once you sell something in
   that shift, so leaving straight away wastes nothing.
   Prices follow the shift you are about to play (cost = part of its goal).
   ===================================================================== */
const Boosts = {
  MAX: 9, // most of one kind you can keep
  ITEMS: [
    { key: 'time', name: 'EXTRA TIME', icon: 'clock', desc: '30 seconds longer', say: '+30 SECONDS', cost: 0.4, sec: 30 },
    { key: 'cash', name: 'MONEY BOOST', icon: 'coin', desc: 'every order pays +50%', say: 'ORDERS PAY +50%', cost: 0.8, pay: 1.5 },
    { key: 'calm', name: 'CALM CROWD', icon: 'heart', desc: 'customers wait 40% longer', say: 'CALM CUSTOMERS', cost: 0.4, patience: 1.4 },
  ],
  /* Prizes from ACHIEVEMENTS, never for sale. You choose when: the one that is ON (Save.data.armed) runs in the next shift.
     Only one money boost runs at a time, so they never multiply each other. */
  PRIZES: [
    { key: 'double', name: 'DOUBLE MONEY', icon: 'coin', desc: '2x money for one whole shift', say: '2x MONEY', pay: 2 },
    {
      key: 'gold',
      name: 'GOLD RUSH',
      icon: 'star',
      desc: '3x money for 60 seconds, from your first sale',
      say: '3x MONEY, 60s',
      pay: 3,
      sec: 60,
    },
  ],
  /* Only from js/secrets.js. Runs by itself in the next shift, and any other money boost is kept for later. */
  MEGA: { key: 'mega', name: '10x MONEY', icon: 'trophy', desc: '10x money for one whole shift', say: '10x MONEY', pay: 10 },
  /* Shell packs for real money. They need the store's own payment system, so nothing can be bought
     until the game is on Google Play: OPEN stays false and the cards say SOON. */
  OPEN: false,
  PACKS: [
    { name: 'HANDFUL OF SHELLS', shells: 1000 },
    { name: 'BUCKET OF SHELLS', shells: 5000 },
    { name: 'TREASURE CHEST', shells: 15000 },
  ],

  item(key) {
    return key === 'mega' ? this.MEGA : this.ITEMS.find(b => b.key === key) || this.prize(key);
  },
  prize(key) {
    return this.PRIZES.find(b => b.key === key);
  },
  toggle(key) {
    Save.data.armed = Save.data.armed === key || !this.have(key) ? '' : key;
    Save.write();
  },
  have(key) {
    return (Save.data.boosts || {})[key] || 0;
  },
  cost(b) {
    const d = CONFIG.diff();
    return Math.max(20, Math.round(((((CONFIG.targetFor(Save.data.unlocked) / CONFIG.EARN) * d.target * d.time) / 60) * b.cost) / 5) * 5);
  },
  canBuy(b) {
    return this.have(b.key) < this.MAX && Save.data.coins >= this.cost(b);
  },
  set(key, n) {
    const s = (Save.data.boosts = Save.data.boosts || {});
    s[key] = n;
  },
  buy(b) {
    if (!this.canBuy(b)) return false;
    Save.data.coins -= this.cost(b);
    this.set(b.key, this.have(b.key) + 1);
    Save.write();
    return true;
  },
  /* a shift starts: switch on one of each kind you own */
  begin(game) {
    if (Secrets.on('time')) game.time += 60;
    const mega = this.have('mega') > 0,
      armed = Save.data.armed || '',
      big = mega || (armed !== '' && this.have(armed) > 0);
    if (mega) game.perks.push('mega');
    else if (big) game.perks.push(armed);
    this.ITEMS.filter(b => this.have(b.key) > 0 && !(big && b.key === 'cash')).forEach(b => {
      game.perks.push(b.key);
      if (b.sec) game.time += b.sec;
    });
  },
  /* the first sale: now they are used up */
  use(game) {
    if (game.perksUsed) return;
    game.perksUsed = true;
    for (const k of game.perks) this.set(k, Math.max(0, this.have(k) - 1));
    if (game.perks.includes('gold')) game.goldT = this.prize('gold').sec;
    if (Save.data.armed && !this.have(Save.data.armed)) Save.data.armed = '';
  },
  /* how much more orders pay right now */
  pay(game) {
    const on = k => game.perks.includes(k);
    return Secrets.on('money') || on('mega')
      ? this.MEGA.pay
      : on('double')
        ? this.prize('double').pay
        : on('gold') && game.goldT > 0
          ? this.prize('gold').pay
          : on('cash')
            ? this.item('cash').pay
            : 1;
  },
  /* golden shells rain over the beach while a prize is running */
  drawRain(ctx, t, game) {
    if (this.pay(game) < 2) return;
    const V = CONFIG.VIEW,
      w = CONFIG.W + 2 * Math.max(0, V.x),
      n = Math.round(w / 60);
    for (let i = 0; i < n; i++) {
      const x = ((i * 137) % w) - Math.max(0, V.x),
        y = 40 + ((i * 83 + t * (60 + (i % 4) * 22)) % 230);
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(Math.sin(t * 2 + i) * 0.7);
      GUI.icon(ctx, i % 3 ? 'coin' : 'star', 0, 0, 9 + (i % 3) * 2);
      ctx.restore();
    }
  },
  /* small sign under the shell counter: which prize is running and for how long */
  drawSign(ctx, t, game) {
    const gold = game.perks.includes('gold'),
      k = this.pay(game);
    if (k < 2) return;
    const x = 80,
      y = 48,
      s = gold ? `3x MONEY  ${Math.ceil(game.goldT)}s` : `${k}x MONEY`;
    Art.rr(ctx, x, y, 120, 20, 10);
    ctx.fillStyle = GUI.gloss(ctx, '#ffc81e', y, 20);
    ctx.fill();
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = GUI.INK;
    ctx.stroke();
    GUI.fit(ctx, s, x + 60, y + 10.5, 14 + 0.6 * Math.sin(t * 8), 108, '#ffffff', 'center', 4);
  },
};
