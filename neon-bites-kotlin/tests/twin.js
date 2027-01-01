// twin.js <part> <of>: the web game plays with fixed dice; every touch and the state of the game are written to twin/*.json. TwinTest.kt must end up with the same state.
const { chromium } = require('playwright'), fs = require('fs'); const [part, of] = process.argv.slice(2).map(Number);
(async () => {
  const b = await chromium.launch(), p = await b.newPage({ viewport: { width: 960, height: 540 } }); p.on('pageerror', x => console.log('ERR', x.message));
  await p.addInitScript(() => {
    const R = window.requestAnimationFrame.bind(window); window.requestAnimationFrame = f => window.__virt ? 0 : R(f);
    const pn = performance.now.bind(performance), st = window.setTimeout.bind(window); window.__c = 1000; performance.now = () => window.__virt ? window.__c : pn(); window.__tm = [];
    window.setTimeout = (f, ms = 0, ...a) => window.__virt ? window.__tm.push({ f, ms }) : st(f, ms, ...a);
  });
  const fresh = async () => { await p.goto('file:///home/user/neon-bites/index.html'); await p.waitForFunction(() => window.play && App.screen !== 'loading' && Art.loaded(true) >= 1); };
  await p.addInitScript(() => {
    function mine(a,f){a=a.slice();const n=a.length;if(n<2)return a;let run=2;const down=f(a[1],a[0])<0;while(run<n){const o=f(a[run],a[run-1]);if(down?o>=0:o<0)break;run++} if(down)a=[...a.slice(0,run).reverse(),...a.slice(run)];for(let i=run;i<n;i++){const x=a[i];let l=0,r=i;while(l<r){const m=l+((r-l)>>1);if(f(x,a[m])<0)r=m;else l=m+1}a.splice(i,1);a.splice(l,0,x)}return a}
    const own = Array.prototype.sort; Array.prototype.sort = function (f) { if (!f || !window.__virt) return own.call(this, f); const r = mine(this, f); for (let i = 0; i < r.length; i++) this[i] = r[i]; return this; };      // browsers differ in how they sort; Kotlin does it like this
    window.dice = s => () => (s = (s * 48271) % 2147483647) / 2147483647;
    const r5 = v => Math.round(v * 1e5) / 1e5, val = v => v === undefined || v === null || v === false || (typeof v === 'number' && isNaN(v)) ? null : typeof v === 'number' ? r5(v) : v;
    const DEEP = { customers: 1, order: 1, plates: 1, racks: 1, cups: 1, warmer: 1, items: 1, opts: 1, stations: 1, slots: 1, gull: 1, hands: 1, dish: 1, tops: 1, ratings: 1, reviews: 1, says: 1, challenge: 1, perks: 1, got: 1 }, SKIP = { look: 1, reg: 1, def: 1, st: 1, box: 1, plate: 1, spots: 1, bins: 1, slotX: 1, diff: 1, menu: 1 };
    const walk = (o, path, out) => { for (const k of Array.isArray(o) ? o.keys() : Object.keys(o)) { const v = o[k]; if (SKIP[k] || typeof v === 'function') continue;
      if (v && typeof v === 'object') { if (Array.isArray(o) || DEEP[k]) { if (Array.isArray(v)) out.push([path + k + '.length', v.length]); walk(v, path + k + '.', out); } } else out.push([path + k, val(v)]); } return out; };
    window.dump = () => { const o = [['screen', App.screen], ['dice', window.__n], ['save', JSON.stringify(Save.data)], ['buttons', UI.buttons.map(b => `${b.label}|${r5(b.x)}|${r5(b.y)}|${!!b.disabled}`).join(';')], ['map', [UI.mapX, UI.mapY, UI.mapZ].map(v => v === undefined ? 0 : r5(v)).join()]]; return App.game ? walk(App.game, 'g.', o) : o; };
    window.play = J => {
      window.__virt = true; const all = [], D = 1 / 30, rnd = dice(J.seed * 7 + 5); Math.random = dice(J.seed); window.__tm = []; Daily.day = () => Math.floor(J.date / 86400); let ev = []; UI.mouse = null;
      const T = (x, y, id = 0) => { ev.push(['t', x, y, id]); App.tap(x, y, undefined, id); }, M = (x, y, id = 0) => { ev.push(['m', x, y, id]); App.move(x, y, undefined, undefined, id); }, U = (x, y, id = 0) => { ev.push(['u', x, y, id]); App.up(x, y, id); };
      const Z = (n, ...a) => { ev.push([n, ...a]); App.zoom[n](...a); };
      Save.data = JSON.parse(J.save); App.t = 0; Tips.last = null; Sfx.muted = Sfx.musicOff = false; Sfx.musicVol = Sfx.soundVol = 0.7; Art.loaded = () => 1; window.__n = 0; const D0 = Math.random; Math.random = () => { window.__n++; return D0(); }; App.wait = null; CONFIG.useShop(Save.data.shop); App.game = null; App.go(J.go); if (J.level) App.startLevel(J.level, !!J.daily);
      const touch = () => { const g = App.game; if (J.menus || rnd() < 0.06 || !g || !['playing', 'tutorial'].includes(App.screen)) {
          const bs = UI.buttons.filter(b => !b.disabled && b.label !== undefined && !(J.keep && /QUIT|MENU|BACK/.test(b.label))); let x = rnd() * 960, y = rnd() * 540;
          if (App.screen === 'map' && rnd() < 0.25) { if (rnd() < 0.5) { Z('start'); const k = 0.8 + rnd() * 0.5, q = rnd() * 40; Z('pinch', k, x, y, q, -q); Z('end', x, y); M(x + 20, y + 9); U(x + 20, y + 9); return; } T(x, y); for (let i = 1; i < 4; i++) M(x + i * 25 * (rnd() - 0.5), y + i * 21 * (rnd() - 0.5)); U(x, y); return; }
          const back = J.keep && bs.find(b => /^(RESUME|NEXT|START|GOT IT|SHOW ME)/.test(b.label)); if (back) { x = back.x + back.w / 2; y = back.y + back.h / 2; } else if (bs.length && rnd() < (J.keep && App.screen === 'playing' ? 0.1 : 0.8)) { const q = bs[Math.floor(rnd() * bs.length)]; x = q.x + q.w / 2; y = q.y + q.h / 2; if (q.arrow) { ev.push(['a', ...q.arrow]); App.arrow(...q.arrow); } }
          T(x, y); U(x, y); return; }
        if (g.introT > 0) return; if (g.gull && rnd() < 0.6) { T(g.gull.x, g.gull.y); U(g.gull.x, g.gull.y); return; }
        const w = g.customers.filter(c => c.state === 'refusing'); if (w.length && rnd() < 0.8) { T(w[0].x, 200); U(w[0].x, 200); return; }
        const L = []; for (const s of g.stations) { if (s.slots) for (const k of s.slots) L.push([k.x, k.y, k.state === 'empty' ? 1 : 4]); if (s.bins) for (const z of s.bins) L.push([z.x + z.w / 2, z.y + z.h / 2, 2]); }
        for (const q of g.plates) if (q.dish) L.push([q.x, q.y, 4]); for (const r of g.racks) r.cups.forEach((c, i) => c && L.push([r.spots[i].x, r.spots[i].y, 4])); g.warmer.items.forEach((c, i) => c && L.push([g.warmer.spots[i].x, g.warmer.spots[i].y, 3]));
        const s = L[Math.floor(rnd() * L.length)], id = Math.floor(rnd() * 2); T(s[0], s[1], id); const h = g.hands && g.hands.find(q => q.id === id && !q.back);
        if (h) { let q = g.targets(h); if (rnd() < 0.94) { const c = q.filter(z => z.kind !== 'trash'); q = c.length ? c : (h.from === 'plate' && rnd() < 0.8) ? [] : q; } const z = q.length && rnd() < 0.93 ? q[0].r : [rnd() * 800, rnd() * 450, 30, 30], x = z[0] + z[2] / 2, y = z[1] + z[3] / 2; M((s[0] + x) / 2, (s[1] + y) / 2, id); M(x, y, id); if (rnd() < 0.97) U(x, y, id); else { ev.push(['c', id]); App.up(null, null, id); } }
        else U(s[0], s[1], id); };
      for (let n = 0; n < J.steps; n++) {
        ev = []; window.__c += 1000 * D; const before = window.__c;
        App.t += D; for (const t of window.__tm.slice()) { t.ms -= D * 1000; if (t.ms <= 0) { window.__tm.splice(window.__tm.indexOf(t), 1); t.f(); } }
        if (App.wait) App.waitStep(D); if (App.screen === 'loading') App.loadStep(D); if (App.screen === 'tutorial') Tutorial.update(D); if (App.screen === 'map') UI.glideMap(D, App);
        const g = App.game; if (App.screen === 'playing') { g.update(D); if (g.over) App.finishLevel(); } App.sound();
        if (n % (J.every || 5) === 2) touch();
        all.push(n % 25 === 0 || n === J.steps - 1 || n < 3 ? { ev, d: window.__n, s: Object.fromEntries(dump()) } : { ev, d: window.__n });
        if (J.level && !J.menus && App.screen === 'results' && n % 25 === 0 && --J.more < 0) break;
      }
      const served = App.game ? [App.game.served, App.game.lost, App.game.earned] : []; window.__virt = false; return { job: J, steps: all, served };
    };
  });
  await fresh(); const only = process.argv[4], jobs = await p.evaluate(() => { const S = Object.keys(CONFIG.SHOPS), o = [], date = 1798500000;
    const save = (shop, d, lv, up, coins) => { Save.reset(); Save.data.tut = true; Save.data.difficulty = d; Save.data.owned = S.slice(); Save.switchShop(shop); Save.data.unlocked = lv; for (const [k, u] of CONFIG.shopUpgrades()) Save.setUpg(k, up === 0 ? 0 : up === 1 ? Math.min(1, u.costs.length) : u.costs.length); Save.data.coins = coins; return JSON.stringify(Save.data); };
    S.forEach((s, i) => ['easy', 'normal', 'hard'].forEach((d, j) => o.push({ name: `${s}_${d}`, seed: 11 + i * 3 + j, date: date + 86400 * (i * 3 + j), save: save(s, d, [1, 3, 6, 12, 25][(i + j) % 5], (i + j) % 3, 300), go: 'title', level: [1, 3, 6, 12, 25][(i + j) % 5], daily: (i + j) % 4 === 0, steps: 5200, keep: true, more: 3 })));
    for (let i = 0; i < 9; i++) { const n = save(S[i], ['easy', 'normal', 'hard'][i % 3], 5, 1, [0, 900, 60000][i % 3]); if (i % 2) { const q = JSON.parse(n); q.owned = ['hotdog', S[i]]; o.push({ name: 'menus_' + i, seed: 900 + i, date: date + i * 7777, save: JSON.stringify(q), go: 'title', steps: 4000, menus: true, every: 7 }); } else o.push({ name: 'menus_' + i, seed: 900 + i, date, save: n, go: 'title', steps: 4000, menus: true, every: 7 }); }
    for (let i = 0; i < 3; i++) { Save.reset(); o.push({ name: 'tutorial_' + i, seed: 700 + i, date, save: JSON.stringify(Save.data), go: 'welcome', steps: 3500, keep: true }); } return o; });
  for (let i = part; i < jobs.length; i += of) { if (only && !jobs[i].name.includes(only)) continue; await fresh(); const r = await p.evaluate(J => play(J), jobs[i]); fs.writeFileSync(`${__dirname}/twin/${jobs[i].name}.json`, JSON.stringify(r)); console.log(jobs[i].name, r.steps.length, r.served.join('/')); }
  await b.close();
})();
