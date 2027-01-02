/* =====================================================================
   MAIN – boots the game, fits the canvas to the window, runs the loop
   and switches screens. App is the single place that changes screens.
   ===================================================================== */
const canvas = document.getElementById('game');
const ctx = canvas.getContext('2d');

const App = {
  screen: 'title',
  game: null,
  t: 0,
  go(screen) {
    if (screen !== this.screen) UI.openT = performance.now();
    this.screen = screen;
    this.hold = null;
    if (this.game) this.game.dropAll();
    UI.build(this);
  },
  /* The loading screen: only when the game is opened. Its bar runs at a random, uneven pace for 1.8 to 3 seconds,
     and only waits longer if the pictures are still coming in. */
  loading: null,
  load(then) {
    const secs = 1.8 + Math.random() * 1.2,
      some = n => Array.from({ length: n }, () => 0.08 + Math.random() * 0.84).sort((a, b) => a - b),
      at = some(5),
      to = some(5);
    this.loading = { t: 0, secs, shown: 0, then, tip: Tips.pick(), steps: [[0, 0], ...at.map((x, i) => [x * secs, to[i]]), [secs, 1]] };
    this.go('loading');
  },
  loadStep(dt) {
    const L = this.loading;
    L.t += dt;
    const i = L.steps.findIndex(([t]) => t > L.t),
      ready = Art.loaded() >= 1 || L.t > 12; // 12 s: give up waiting on a bad connection
    let k = i < 0 ? 1 : 0;
    if (i > 0) {
      const [t0, v0] = L.steps[i - 1],
        [t1, v1] = L.steps[i];
      k = v0 + ((v1 - v0) * (L.t - t0)) / Math.max(0.001, t1 - t0);
    }
    L.shown = Math.max(L.shown, ready ? k : Math.min(k, 0.97));
    if (L.shown >= 1) {
      this.loading = null;
      Art.needTown();
      L.then();
    } // the map's pictures come in quietly from here on
  },
  /* Everything else opens straight away. If a picture it needs is still on its way, the current screen just stays a moment. */
  wait: null,
  soon(then, town) {
    if (Art.loaded(town) >= 1) then();
    else this.wait = { then, town, t: 0 };
  },
  waitStep(dt) {
    const w = this.wait;
    w.t += dt;
    if (Art.loaded(w.town) >= 1 || w.t > 4) {
      this.wait = null;
      w.then();
    }
  },
  /* every frame: which music fits this screen, the sizzle of the kitchen, and the stars landing on the results */
  stars: 0,
  from: 'title', // the screen SETTINGS was opened from
  inShift() {
    return ['paused', 'howto', 'confirmQuit'].includes(this.screen) || (this.screen === 'settings' && this.from === 'paused');
  },
  sound() {
    const s = this.screen,
      g = this.game,
      on = s === 'playing' || s === 'tutorial',
      paused = this.inShift();
    Sfx.music(g && (on || paused) ? (g.rush ? 'rush' : 'song_' + Save.data.shop) : 'beach', paused && s !== 'settings'); // full volume while you set it
    Sfx.fry(
      !!g &&
        on &&
        !CONFIG.servedCold() &&
        g.stations.some(
          x => x.slots && x.def.id !== 'drinks' && !x.def.wet && x.slots.some(k => k.state === 'cooking' || k.state === 'flip'),
        ),
    );
    if (s !== 'results') {
      this.stars = 0;
      return;
    }
    if (this.stars < CONFIG.starsFor(g.earned, g.target) && UI.age > 0.5 + this.stars * 0.28) {
      Sfx.play('star', 1 + 0.12 * this.stars);
      this.stars++;
    }
  },
  loadLevel(lv, special = false) {
    this.soon(() => this.startLevel(lv, special));
  },
  openMap() {
    Art.needTown();
    this.soon(() => {
      UI.centerMap(Save.data.shop);
      this.go('map');
    }, true);
  },
  startLevel(lv, special = false) {
    this.game = new Game(lv);
    Boosts.begin(this.game);
    Shift.begin(this.game);
    Talk.begin(this.game);
    Secrets.begin(this.game);
    Eggs.begin(this.game);
    if (special) Daily.begin(this.game);
    this.go('playing');
  },
  finishLevel() {
    const g = this.game,
      stars = CONFIG.starsFor(g.earned, g.target);
    if (stars > 0) {
      Save.data.stars[g.level] = Math.max(Save.data.stars[g.level] || 0, stars);
      Save.data.unlocked = Math.max(Save.data.unlocked, g.level + 1);
      Sfx.play('win');
    } else Sfx.play('lose');
    Shift.finish(g);
    Daily.finish(g);
    Awards.finish(g);
    Missions.finish(g);
    if (g.ratings.length) Save.data.bestRating = Math.max(Save.data.bestRating || 0, g.rating);
    Save.write();
    this.go('results');
    if (stars === 3) Secrets.clue('NEONBITES');
  },
  /* Map screen: press-and-drag moves the map in any direction; a press without much movement is a tap.
     The arrow buttons (and arrow keys) slide the map along, and keep going while held. */
  drag: null,
  hold: null,
  arrow(dx, dy) {
    if (this.screen !== 'map' || UI.shopCard) return;
    this.hold = dx || dy ? { dx, dy, t: 0 } : null;
    if (this.hold && UI.slideMap(dx * 300, dy * 220)) Sfx.play('tap');
  },
  move(x, y, sx, sy, id = 0) {
    if (UI.slide && x !== null) {
      UI.slideTo(UI.px(x));
      return;
    }
    if (x !== null && (this.screen === 'playing' || this.screen === 'tutorial') && this.game) {
      this.game.moveHand(x, CONFIG.unlift(y), id);
      return;
    } // dragging food
    if (this.screen !== 'map' || UI.shopCard) return;
    if (sx !== undefined) {
      UI.panMap(sx, sy);
      UI.build(this);
      return;
    }
    const d = this.drag;
    if (!d) return;
    const dx = x - d.lx,
      dy = y - d.ly,
      now = performance.now(),
      dt = Math.max(1, now - d.time);
    d.lx = x;
    d.ly = y;
    d.time = now;
    d.moved = Math.max(d.moved, Math.hypot(x - d.x, y - d.y));
    const k = Math.min(1, dt / 50);
    d.vx += (dx / dt - d.vx) * k;
    d.vy += (dy / dt - d.vy) * k; // smoothed speed, for the glide after letting go
    if (d.far) {
      UI.panMap(-dx, -dy);
      UI.build(this);
    } else if (d.moved > d.slop) {
      d.far = true;
      UI.panMap(d.x - x, d.y - y);
      UI.build(this);
    } // a finger always slides a little: that is still a tap
  },
  zoom: {
    start() {
      if (App.screen !== 'map' || UI.shopCard) return false;
      App.drag = App.hold = null;
      UI.mapGoal = UI.zoomGoal = null;
      return true;
    },
    pinch(k, x, y, dx, dy) {
      if (App.screen !== 'map') return;
      UI.panMap(-dx, -dy);
      UI.setZoom(UI.mapZ * k, x, y);
      UI.build(App);
    },
    end(x, y) {
      if (App.screen === 'map')
        App.drag = { x, y, lx: x, ly: y, vx: 0, vy: 0, time: performance.now(), moved: 99, far: true, slop: 0, still: true };
    }, // the finger still down goes on dragging, without a glide at the end
    wheel(k, x, y) {
      if (App.screen === 'map' && !UI.shopCard) UI.zoomMap(k, x, y);
    },
  },
  up(x, y, id = 0) {
    UI.letGo();
    const gy = y === null ? null : CONFIG.unlift(y);
    if (this.screen === 'playing' && this.game) this.game.letGo(x, gy, id);
    if (this.screen === 'tutorial') Tutorial.up(x, gy, id);
    const d = this.drag;
    this.drag = null;
    this.hold = null;
    if (d && x !== null && !d.far && this.screen === 'map') {
      if (!UI.tap(d.x, d.y)) {
        if (UI.tapShop(d.x, d.y)) Sfx.play('tap');
        else if (!Secrets.map(d.x, d.y) && !Eggs.map(d.x, d.y)) UI.tapGround(d.x, d.y);
      }
    } else if (d && !d.still && x !== null && this.screen === 'map' && performance.now() - d.time < 80)
      UI.slideMap(-d.vx * 220, -d.vy * 220);
  },
  tap(x, y, special, id = 0) {
    if (this.screen === 'loading' || this.wait) return;
    if (this.screen === 'map' && !special) {
      if (UI.shopCard) {
        if (!UI.tap(x, y) && (x < 220 || x > 740 || y < 60 || y > 478) && !(x > 120 && x < 840 && y > 226 && y < 318)) UI.closeCard();
        return;
      } // tap beside the card closes it
      const b = UI.hit(x, y);
      if (b && b.arrow) {
        if (!b.disabled) this.arrow(...b.arrow);
        Secrets.move(...b.arrow);
        return;
      }
      if (UI.buttons.some(q => q.disabled && q.icon && x >= q.x && x <= q.x + q.w && y >= q.y && y <= q.y + q.h)) return; // greyed-out + or -: don't tap the map behind it
      if (!b || !b.icon) UI.mapGoal = UI.zoomGoal = null; // touching the map stops it gliding (quick taps on + and - add up)
      this.drag = { x, y, lx: x, ly: y, vx: 0, vy: 0, time: performance.now(), moved: 0, far: false, slop: b ? 30 : 18 };
      return;
    }
    if (this.screen === 'settings') {
      if (special) this.go(this.from);
      else if (!UI.tap(UI.px(x), UI.py(y))) UI.grab(UI.px(x), UI.py(y));
      return;
    }
    if (special === 'pause') {
      if (this.screen === 'playing') this.go('paused');
      else if (['paused', 'howto', 'confirmQuit'].includes(this.screen)) this.go('playing');
      return;
    }
    const mx = UI.px(x),
      my = UI.py(y),
      gy = CONFIG.unlift(y);
    if (UI.tap(mx, my)) return;
    if (this.screen === 'title') {
      if (!Eggs.title(mx, my)) Secrets.title(mx, my);
      return;
    }
    if (this.screen === 'tutorial') {
      Tutorial.tap(x, gy, id);
      return;
    }
    if (this.screen === 'playing' && this.game.introT <= 0) this.game.tap(x, gy, id);
  },
};

/* Fill the window. The 16:9 layout sits in the middle; longer phones and squarer tablets get extra scenery around it. */
function resize() {
  const W = CONFIG.W,
    H = CONFIG.H,
    V = CONFIG.VIEW,
    s = Math.min(window.innerWidth / W, window.innerHeight / H);
  V.x = Math.max(0, Math.min(V.MAX_X, (window.innerWidth / s - W) / 2));
  V.y = Math.max(0, Math.min(V.MAX_Y, (window.innerHeight / s - H) / 2));
  const w = (W + 2 * V.x) * s,
    h = (H + 2 * V.y) * s,
    dpr = Math.min(window.devicePixelRatio || 1, 2);
  canvas.style.width = w + 'px';
  canvas.style.height = h + 'px';
  canvas.width = Math.round(w * dpr);
  canvas.height = Math.round(h * dpr);
  const kx = canvas.width / (W + 2 * V.x),
    ky = canvas.height / (H + 2 * V.y);
  ctx.setTransform(kx, 0, 0, ky, V.x * kx, V.y * ky);
  if (App.screen === 'map') UI.setZoom(UI.mapZ, W / 2, H / 2);
  if (['map', 'playing', 'tutorial'].includes(App.screen)) UI.build(App); // their buttons sit at the edges
}

let last = performance.now();
/* One bad frame must never freeze the game or leave a blank screen: the next frame is always booked, and starts with a clean canvas. */
function frame(now) {
  requestAnimationFrame(frame);
  try {
    step(now);
  } catch (e) {
    console.error(e);
    resize();
  } // (resizing wipes every leftover canvas setting)
}
function step(now) {
  const dt = Math.max(0, Math.min(0.05, (now - last) / 1000)); // the very first frame can lie a hair before `last`
  last = now;
  App.t += dt;
  if (App.wait) App.waitStep(dt);
  if (App.screen === 'loading') App.loadStep(dt); // may start a new game, so before looking at App.game
  if (App.screen === 'tutorial') Tutorial.update(dt); // may end and hand the game back
  const g = App.game;
  if (App.screen === 'map') UI.glideMap(dt, App);
  if (App.screen === 'playing') {
    g.update(dt);
    if (g.over) App.finishLevel();
  }
  ctx.save();
  if (g && FX.shake > 0) ctx.translate((Math.random() - 0.5) * FX.shake, (Math.random() - 0.5) * FX.shake);
  if (
    (g &&
      !(App.screen === 'settings' && App.from === 'title') &&
      ![
        'title',
        'levels',
        'confirmReset',
        'upgrades',
        'map',
        'loading',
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
        'welcome',
        'tutdone',
      ].includes(App.screen)) ||
    (g && App.screen === 'upgrades' && g.over)
  ) {
    g.draw(ctx, App.t);
    if (App.screen === 'tutorial') UI.hud(ctx, g, App.t);
    if (App.screen === 'playing') {
      UI.hud(ctx, g, App.t);
      if (g.introT > 0) UI.drawIntro(ctx, g);
    }
  } else {
    Art.beach(ctx, App.t, CONFIG.H, false); // sunny beach behind the menus
  }
  App.sound();
  FX.drawFlash(ctx);
  ctx.restore();
  UI.render(ctx, App, App.t);
}

Save.load();
window.addEventListener('resize', resize);
// Auto-pause when the window/tab/app goes to the background.
document.addEventListener('visibilitychange', () => {
  if (document.hidden && App.screen === 'playing') App.go('paused');
});
window.addEventListener('blur', () => {
  App.hold = null;
  UI.letGo();
  if (App.game) App.game.dropAll();
  if (App.screen === 'playing') App.go('paused');
});
resize();
Input.init(
  canvas,
  (x, y, special, id) => App.tap(x, y, special, id),
  (x, y, sx, sy, id) => App.move(x, y, sx, sy, id),
  (x, y, id) => App.up(x, y, id),
  (dx, dy) => App.arrow(dx, dy),
  App.zoom,
);
App.load(() => App.go(Tutorial.isNew() ? 'welcome' : Daily.ready() ? 'daily' : 'title'));
requestAnimationFrame(frame);
