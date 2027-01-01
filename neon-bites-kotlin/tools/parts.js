/* PATCH: small text changes to the game code before converting. NATIVE: functions written by hand in Kotlin. */
exports.FILES = [['config', 'CONFIG'], ['save', 'Save'], ['art', 'Art'], ['skin', 'SkinArt'], ['fx', 'FX'], ['regulars', 'Regulars'], ['reviews', 'Reviews'], ['talk', 'Talk'], ['boosts', 'Boosts'], ['styles', 'Styles'], ['secrets', 'Secrets'], ['eggs', 'Eggs'], ['shift', 'Shift'], ['awards', 'Awards'], ['daily', 'Daily'], ['missions', 'Missions'], ['neon', 'Neon'], ['entities/station', 'Stations'],
  ['entities/plate', 'Plates'], ['entities/customer', 'Customers'], ['sprites', 'Sprites'], ['game', 'Games'], ['gui', 'GUI'], ['tips', 'Tips'], ['tutorial', 'Tutorial'], ['ui', 'UI'], ['main', 'App']];
const g = require('../../neon-bites-godot/tools/native_parts.js').PATCH;
exports.PATCH = { ...g,
  daily: [...(g.daily || []), [/\bui\./g, 'UI.'], [/\bapp\./g, 'App.']],
  styles: [[/\bui\./g, 'UI.'], [/\bapp\./g, 'App.']],
  secrets: [[/\bui\./g, 'UI.'], [/\bapp\./g, 'App.']],
  eggs: [[/\bui\./g, 'UI.']],
  missions: [...(g.missions || []), [/\bui\./g, 'UI.'], [/\bapp\./g, 'App.']],
  main: [...(g.main || []), ["    wheel(k, x, y) { if (App.screen === 'map' && !UI.shopCard) UI.zoomMap(k, x, y); },\n", '']],
  art: [['ctx.roundRect ? ctx.roundRect(x, y, w, h, r) : ctx.rect(x, y, w, h);', 'ctx.roundRect(x, y, w, h, r);']],
  sprites: [["  ['menu', 'beach', 'icons', 'tops', 'cups', 'plate', 'guide'].forEach(img);", ''], ...g.sprites.filter(p => !p[0].startsWith('filter(')), ["if (!img('beach')) oldLight.call(this, ctx, fever);", ''], ['filter((t, i, a) => a.indexOf(t) === i)', 'reduce((m, t) => m.includes(t) ? m : [...m, t], [])'], ["  for (const [C, fn] of []) {}", '']].slice(0, -1),
  game: [['  pay(c, crispy) {', '  pay(c, crispy) { this.pay0(c, crispy); if (this.hooks.pay) this.hooks.pay(c); }\n  pay0(c, crispy) {'],
    ['  onBurn() {', '  onBurn() { this.onBurn0(); if (this.hooks.onBurn) this.hooks.onBurn(null); }\n  onBurn0() {'],
    ['  onCustomerLeft(c) {', '  onCustomerLeft(c) { this.onCustomerLeft0(c); if (this.hooks.onCustomerLeft) this.hooks.onCustomerLeft(c); }\n  onCustomerLeft0(c) {'],
    ['    this.hands = [];        //', '    this.hooks = {};\n    this.hands = [];        //']],
};
/* the drawing surface: name -> (parameters)result, or the type of a property. * = anything */
const ctx = {}; for (const [k, v] of Object.entries({ save: '()', restore: '()', beginPath: '()', closePath: '()', fill: '(*?)', stroke: '()', clip: '()', translate: '(D,D)', scale: '(D,D)', rotate: '(D)', moveTo: '(D,D)', lineTo: '(D,D)', arc: '(D,D,D,D,D,B?)', ellipse: '(D,D,D,D,D,D,D,B?)', rect: '(D,D,D,D)', roundRect: '(D,D,D,D,D)', quadraticCurveTo: '(D,D,D,D)', bezierCurveTo: '(D,D,D,D,D,D)', fillRect: '(D,D,D,D)', strokeRect: '(D,D,D,D)', fillText: '(*,D,D)', strokeText: '(*,D,D)', measureText: '(*)Metrics', drawImage: '(Pic,D,D,D,D,D,D,D,D)', createLinearGradient: '(D,D,D,D)Grad', createRadialGradient: '(D,D,D,D,D,D)Grad',
  fillStyle: '*', strokeStyle: '*', lineWidth: 'D', lineCap: 'S', lineJoin: 'S', globalAlpha: 'D', globalCompositeOperation: 'S', shadowColor: 'S', shadowBlur: 'D', shadowOffsetY: 'D', font: 'S', textAlign: 'S', textBaseline: 'S', filter: 'S' })) ctx[k] = v;
exports.NCLASS = { Ctx: ctx, Metrics: { width: 'D' }, Pic: { width: 'D', height: 'D' }, Grad: { addColorStop: '(D,S)' } };
exports.MEMBERS = { 'Sfx.play': '(S,D|N)', 'Sfx.unlock': '()', 'Sfx.music': '(S,B)', 'Sfx.fry': '(B)', 'Sfx.muted': 'B', 'Sfx.musicOff': 'B', 'Sfx.musicVol': 'D', 'Sfx.soundVol': 'D', 'UI.mouse': 'Arr|N', 'Save.locked': 'B' };
exports.SEEDS = { 'App.tap': ['D', 'D', 'S|N', 'D'], 'App.move': ['D|N', 'D|N', 'D|N', 'D|N', 'D'], 'App.up': ['D|N', 'D|N', 'D'], 'App.arrow': ['D', 'D'], 'App.go': ['S'], 'App.load': [], 'App.loadStep': ['D'], 'App.waitStep': ['D'], 'App.sound': [], 'App.finishLevel': [], 'Save.load': [], 'Tutorial.isNew': [], 'Tutorial.update': ['D'], 'Tutorial.skip': [], 'Daily.ready': [], 'UI.glideMap': ['D'], 'UI.setZoom': ['D', 'D', 'D'], 'UI.build': [], 'UI.hud': ['Ctx', 'Game', 'D'], 'UI.drawIntro': ['Ctx', 'Game'], 'UI.render': ['Ctx', '', 'D'], 'UI.closeCard': [], 'UI.letGo': [], 'Game.update': ['D'], 'Game.draw': ['Ctx', 'D'], 'Game.dropAll': [], 'FX.drawFlash': ['Ctx'], 'Art.beach': ['Ctx', 'D', 'D', 'B'], 'Art.img': ['S'], 'App.startLevel': ['D', 'B'] };
const N = (ps, ret, code) => ({ ps, ret, code });
exports.NATIVE = {
  'SkinArt.lin': N(['Ctx', 'D', 'D', 'D', 'D', 'Arr'], 'Grad', 'fun lin(ctx: Ctx, x0: Double, y0: Double, x1: Double, y1: Double, stops: Arr): Grad = Grad(false, x0, y0, x1, y1, 0.0).fill(stops)'),
  'SkinArt.rad': N(['Ctx', 'D', 'D', 'D', 'Arr', 'D|N', 'D|N'], 'Grad', 'fun rad(ctx: Ctx, x: Double, y: Double, r: Double, stops: Arr, fx: Double? = null, fy: Double? = null): Grad = Grad(true, x, y, r, 0.0, r * 0.05).fill(stops)'),
  'Daily.day': N([], 'D', 'fun day(): Double = floor((Host.unixSeconds() / 60.0 + Host.zoneMinutes()) / 1440.0)'),
  'CONFIG.menuFor': N(['*'], 'Arr', 'fun menuFor(level: Any? = null): Arr = MENU!!'),
  'Save.load': N([], '', `fun load() {
    parseJson(Host.readSave())?.let { s -> for (k in s.keys()) { val v = s[str(k)]; if (v != null) data[str(k)] = v } }          // a damaged save must never stop the game
    if (CONFIG.DIFFICULTY[data.s("difficulty")] == null) data["difficulty"] = "normal"
    if (!data.a("owned").has("hotdog")) data.a("owned").push("hotdog")
    if (data["shopUpg"] == null) data["shopUpg"] = obj()
    if (CONFIG.SHOPS[data.s("shop")] == null) data["shop"] = "hotdog"
    CONFIG.useShop(data.s("shop"))
    Sfx.muted = data["muted"] == true; Sfx.musicOff = data["musicOff"] == true
    Sfx.musicVol = (data["musicVol"] as Double?) ?: 0.7; Sfx.soundVol = (data["soundVol"] as Double?) ?: 0.7
}`),
  'Save.write': N([], '', 'fun write() { if (!locked) Host.writeSave(toJson(data)) }'),
  'Sprites.img': N(['S'], 'Pic|N', 'fun img(name: String): Pic? = if (App.loading != null) Host.os.picIfReady(name) else Host.pic(name)         // the loading screen never waits'),
  'Sprites.Art_loaded': N(['*'], 'D', 'fun Art_loaded(town: Any? = null): Double = if (App.loading != null) Host.os.warmed() else 1.0'),
  'Sprites.Art_needTown': N([], '', 'fun Art_needTown() {}'),
  'Sprites.Art_warmMap': N([], '', 'fun Art_warmMap() {}'),
  'Sprites.burn': N(['Pic', 'D', 'D', 'D', 'S'], 'Pic|N', 'fun burn(im: Pic, sx: Double, sy: Double, h: Double, shop: String): Pic? = if (shop == "icecream") Host.tint(im, sx, sy, 260.0, h, "rgba(205,140,120,.45)") else Host.tint(im, sx, sy, 260.0, h, "rgba(24,14,10,.74)")'),
  'Sprites.greyHouse': N(['S'], 'Pic|N', 'fun greyHouse(id: String): Pic? { if (greyHouses[id] == null) img("house_" + id)?.let { greyHouses[id] = Host.grey(it) }; return greyHouses[id] as Pic? }'),
  'Sprites.Art_puff': N(['Ctx', 'D', 'D', 'D', 'S'], '', 'fun Art_puff(ctx: Ctx, x: Double, y: Double, r: Double, color: String) { ctx.puff(x, y, r * 1.5, color.take(7)) }'),
  'Neon.paintSky': N(['*'], 'Pic|N', 'fun paintSky(im: Any? = null): Pic? = Sprites.img("night_sky")'),
  'Neon.paintTubes': N([], 'Pic|N', 'fun paintTubes(): Pic? = Sprites.img("night_tubes")'),
  'GUI.logo': N(['Ctx', 'D', 'D', 'D'], '', `fun logo(ctx: Ctx, x: Double, y: Double, t: Double) {
    val im = Sprites.img("logo") ?: return                    // 480 x 300 units with the sign centred like the drawn one
    ctx.save(); ctx.translate(x, y); ctx.drawImage(im, -240.0, -100.0, 480.0, 300.0)
    val k = (t * 0.35) % 1.6
    if (k < 1.0) Sprites.img("logo_shine")?.let { ctx.sweep(it, -240.0, -100.0, 480.0, 300.0, -200.0 + k * 400.0) }
    ctx.restore()
}`),
};
/* set to something empty in one place, but never while it is used */
exports.NEVERNULL = ['Save.data'];
