/* Local save in localStorage (works offline, no accounts).
   Coins and upgrades are shared; levels and stars are kept per shop. */
const Save = {
  KEY: 'neonBites.save.v1',
  data: { coins: 0, unlocked: 1, stars: {}, upg: {}, difficulty: 'normal', shop: 'hotdog', owned: ['hotdog'], prog: {} },
  load() {
    try {
      for (const [k, v] of Object.entries(JSON.parse(localStorage.getItem(this.KEY) || '{}') || {}))
        if (v !== null && (!(k in this.data) || typeof v === typeof this.data[k])) this.data[k] = v;
    } catch (e) {} // a damaged save must never stop the game
    if (!CONFIG.SHOPS[this.data.shop]) this.data.shop = 'hotdog';
    if (!CONFIG.DIFFICULTY[this.data.difficulty]) this.data.difficulty = 'normal';
    if (!this.data.owned) this.data.owned = ['hotdog'];
    if (!this.data.owned.includes('hotdog')) this.data.owned.push('hotdog'); // the easiest shop is the free starter
    this.data.owned = this.data.owned.filter((id, i, a) => CONFIG.SHOPS[id] && a.indexOf(id) === i);
    if (!this.data.prog) this.data.prog = {};
    if (!this.data.shopUpg) this.data.shopUpg = { beach: this.data.upg || {} }; // old saves: upgrades so far belong to the beach
    CONFIG.useShop(this.data.shop);
    Sfx.muted = !!this.data.muted;
    Sfx.musicOff = !!this.data.musicOff;
    Sfx.musicVol = this.data.musicVol ?? 0.7;
    Sfx.soundVol = this.data.soundVol ?? 0.7;
  },
  /* sound settings, remembered for next time. Switching on again after sliding down to nothing gives a normal volume. */
  flipSound() {
    Sfx.muted = !Sfx.muted;
    if (!Sfx.muted && Sfx.soundVol < 0.05) Sfx.soundVol = 0.7;
    this.keepSound();
  },
  flipMusic() {
    Sfx.musicOff = !Sfx.musicOff;
    if (!Sfx.musicOff && Sfx.musicVol < 0.05) Sfx.musicVol = 0.7;
    this.keepSound();
  },
  setVol(music, v) {
    if (music) {
      Sfx.musicVol = v;
      Sfx.musicOff = v === 0;
    } else {
      Sfx.soundVol = v;
      Sfx.muted = v === 0;
    }
  },
  keepSound() {
    const d = this.data;
    d.muted = Sfx.muted;
    d.musicOff = Sfx.musicOff;
    d.musicVol = Sfx.musicVol;
    d.soundVol = Sfx.soundVol;
    this.write();
  },
  locked: false, // true during the tutorial: nothing is saved
  write() {
    if (this.locked) return;
    try {
      localStorage.setItem(this.KEY, JSON.stringify(this.data));
    } catch (e) {}
  },
  /* Upgrades belong to the shop you are in: data.shopUpg[shop][key] */
  upg(key) {
    return ((this.data.shopUpg || {})[this.data.shop] || {})[key] || 0;
  },
  setUpg(key, lvl) {
    const s = this.data.shopUpg;
    (s[this.data.shop] = s[this.data.shop] || {})[key] = lvl;
    this.write();
  },
  owns(id) {
    return this.data.owned.includes(id);
  },
  /* Move to another owned shop: park this shop's level progress, load the other's. */
  switchShop(id) {
    const d = this.data;
    d.prog[d.shop] = { unlocked: d.unlocked, stars: d.stars };
    const p = d.prog[id] || { unlocked: 1, stars: {} };
    d.shop = id;
    d.unlocked = p.unlocked;
    d.stars = p.stars;
    CONFIG.useShop(id);
    this.write();
  },
  buy(id) {
    const s = CONFIG.SHOPS[id];
    if (this.owns(id) || this.data.coins < s.cost) return false;
    this.data.coins -= s.cost;
    this.data.owned.push(id);
    this.switchShop(id);
    return true;
  },
  reset() {
    this.data = {
      coins: 0,
      unlocked: 1,
      stars: {},
      upg: {},
      shopUpg: {},
      difficulty: this.data.difficulty || 'normal',
      muted: Sfx.muted,
      musicOff: Sfx.musicOff,
      musicVol: Sfx.musicVol,
      soundVol: Sfx.soundVol,
      giftN: this.data.giftN || 0,
      giftDay: this.data.giftDay || 0,
      specialDay: this.data.specialDay || 0,
      shop: 'hotdog',
      owned: ['hotdog'],
      prog: {},
    };
    CONFIG.useShop('hotdog');
    this.write();
  },
};
