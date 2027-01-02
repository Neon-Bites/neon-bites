/* =====================================================================
   ACHIEVEMENTS – three kinds: EASY, MEDIUM and HARD. The harder the kind,
   the better the prize:
     easy    shells and a boost from the SHOP
     medium  DOUBLE MONEY: 2x money for one whole shift
     hard    GOLD RUSH: 3x money for 60 seconds, DOUBLE MONEY and a lot of shells
   Counters live in Save.data.stat, finished ones in Save.data.awards
   (1 = reached, 2 = prize taken).
   ===================================================================== */
const Awards = {
  TIERS: [
    { key: 'easy', name: 'EASY', color: '#4cc832', shells: 60 },
    { key: 'medium', name: 'MEDIUM', color: '#ffb31a', shells: 200, prize: 'double' },
    { key: 'hard', name: 'HARD', color: '#f0382e', shells: 1000, prize: 'gold', extra: 'double' },
  ],
  LIST: [
    {
      id: 'serve1',
      tier: 0,
      name: 'First orders',
      text: 'Serve 25 customers',
      icon: 'happy',
      n: 25,
      now: () => Awards.stat('served'),
      prize: 'time',
    },
    {
      id: 'five1',
      tier: 0,
      name: 'Yummy!',
      text: 'Get 10 five-star comments',
      icon: 'star',
      n: 10,
      now: () => Awards.stat('five'),
      prize: 'calm',
    },
    {
      id: 'fever1',
      tier: 0,
      name: 'Heating up',
      text: 'Start FEVER 3 times',
      icon: 'flame',
      n: 3,
      now: () => Awards.stat('fevers'),
      prize: 'cash',
    },
    {
      id: 'gull1',
      tier: 0,
      name: 'Shoo!',
      text: 'Chase away 3 seagulls',
      icon: 'bolt',
      n: 3,
      now: () => Awards.stat('gulls'),
      prize: 'time',
    },
    { id: 'upg1', tier: 0, name: 'New gear', text: 'Buy 3 upgrades', icon: 'upgrade', n: 3, now: () => Awards.upgrades(), prize: 'cash' },
    { id: 'level1', tier: 0, name: 'Moving up', text: 'Reach level 4', icon: 'levels', n: 4, now: () => Awards.level(), prize: 'calm' },

    { id: 'serve2', tier: 1, name: 'Busy kitchen', text: 'Serve 250 customers', icon: 'happy', n: 250, now: () => Awards.stat('served') },
    {
      id: 'five2',
      tier: 1,
      name: 'Crowd favourite',
      text: 'Get 100 five-star comments',
      icon: 'star',
      n: 100,
      now: () => Awards.stat('five'),
    },
    {
      id: 'chal2',
      tier: 1,
      name: 'Challenger',
      text: 'Finish 10 shift challenges',
      icon: 'check',
      n: 10,
      now: () => Awards.stat('challenges'),
    },
    {
      id: 'critic2',
      tier: 1,
      name: 'Top marks',
      text: 'Impress the critic or the boss 3 times',
      icon: 'help',
      n: 3,
      now: () => Awards.stat('critic'),
    },
    { id: 'own2', tier: 1, name: 'Small empire', text: 'Own 4 restaurants', icon: 'home', n: 4, now: () => Save.data.owned.length },
    {
      id: 'clean2',
      tier: 1,
      name: 'Spotless',
      text: '3 shifts: nothing ruined, no walk-outs',
      icon: 'pan',
      n: 3,
      now: () => Awards.stat('clean'),
    },

    {
      id: 'serve3',
      tier: 2,
      name: 'Living legend',
      text: 'Serve 1500 customers',
      icon: 'happy',
      n: 1500,
      now: () => Awards.stat('served'),
    },
    {
      id: 'earn3',
      tier: 2,
      name: 'Shell tycoon',
      text: 'Earn 50000 shells from orders',
      icon: 'coin',
      n: 50000,
      now: () => Awards.stat('earned'),
    },
    { id: 'hard3', tier: 2, name: 'Master chef', text: '3 stars on HARD, 10 times', icon: 'star', n: 10, now: () => Awards.stat('hard3') },
    {
      id: 'fame3',
      tier: 2,
      name: 'Talk of the town',
      text: 'Make 5 restaurants FAMOUS',
      icon: 'heart',
      n: 5,
      now: () => Object.values(Save.data.rep || {}).filter(r => r >= Reviews.TIERS[0].at).length,
    },
    {
      id: 'friend3',
      tier: 2,
      name: 'Best friends',
      text: 'Be best friends with 6 regulars',
      icon: 'heart',
      n: 6,
      now: () => Regulars.best(),
    },
    { id: 'own3', tier: 2, name: 'Owner of the beach', text: 'Own 12 restaurants', icon: 'home', n: 12, now: () => Save.data.owned.length },
  ],

  stat(k) {
    return (Save.data.stat || {})[k] || 0;
  },
  /* counts twice: in all, and for the difficulty you play on (that is what missions look at) */
  add(k, n = 1) {
    const s = (Save.data.stat = Save.data.stat || {}),
      q = `${k}@${Save.data.difficulty}`;
    s[k] = (s[k] || 0) + n;
    s[q] = (s[q] || 0) + n;
  },
  upgrades() {
    let n = 0;
    for (const shop of Object.values(Save.data.shopUpg || {})) for (const lv of Object.values(shop)) n += lv;
    return n;
  },
  level() {
    let n = Save.data.unlocked;
    for (const p of Object.values(Save.data.prog || {})) n = Math.max(n, p.unlocked);
    return n;
  },
  state(a) {
    return (Save.data.awards || {})[a.id] || 0;
  },
  mark(a, v) {
    const s = (Save.data.awards = Save.data.awards || {});
    s[a.id] = v;
  },
  /* anything newly reached? Once reached it stays reached. */
  check(game) {
    if (Save.locked) return; // the tutorial does not count
    for (const a of this.LIST)
      if (!this.state(a) && a.now() >= a.n) {
        this.mark(a, 1);
        if (game && !game.over) {
          Sfx.play('award');
          FX.float(`ACHIEVEMENT: ${a.name}!`, CONFIG.W / 2, 440, '#ffe14d', 28, 2.6);
        }
      }
  },
  ready() {
    return this.LIST.some(a => this.state(a) === 1);
  },
  readyIn(tier) {
    return this.LIST.some(a => a.tier === tier && this.state(a) === 1);
  },
  /* everything one achievement gives: shells and boosts */
  gifts(a) {
    const T = this.TIERS[a.tier];
    return [a.prize || T.prize, T.extra].filter(k => k);
  },
  claim(a) {
    if (this.state(a) !== 1) return false;
    this.mark(a, 2);
    Save.data.coins += this.TIERS[a.tier].shells;
    for (const k of this.gifts(a)) {
      Boosts.set(k, Boosts.have(k) + 1);
      if (Boosts.prize(k) && !Save.data.armed) Save.data.armed = k;
    }
    Save.write();
    return true;
  },
  /* a shift is over */
  finish(g) {
    if (g.earned >= g.target && g.served >= 10 && !g.burnt && !g.lost) this.add('clean');
    if (Save.data.difficulty === 'hard' && CONFIG.starsFor(g.earned, g.target) === 3) this.add('hard3');
    this.check(g);
  },
};
