/* PATCH: small text changes made to the game code before converting. NATIVE: functions written by hand for Godot. */
exports.PATCH = {
  config: [["CONFIG.menuFor = () => [s.main, 'soda'];", "CONFIG.MENU = [s.main, 'soda'];"]],
  sprites: [
    ['const k = shop + n;', 'const k = `${shop}${n}`;'],
    ['filter((t, i, a) => a.indexOf(t) === i)', 'reduce((m, t) => m.includes(t) ? m : [...m, t], [])'],
    ["for (const f of ['Lilita One', 'Fredoka']) if (document.fonts) document.fonts.load(`20px \"${f}\"`);", 'const burn = (im, sx, sy, h, shop) => null;'],
    [`const c = (burntCache[k] = document.createElement('canvas'));
        c.width = 260;
        c.height = h;
        const b = c.getContext('2d');
        b.drawImage(im, sx, sy, 260, h, 0, 0, 260, h);
        b.globalCompositeOperation = 'source-atop';
        b.fillStyle = shop === 'icecream' ? 'rgba(205,140,120,.45)' : 'rgba(24,14,10,.74)';
        b.fillRect(0, 0, 260, h);`, 'burntCache[k] = burn(im, sx, sy, h, shop);'],
    ["const speck = document.createElement('canvas').getContext('2d');", ''],
    [`CookSlot.prototype.tap = function (...a) {
    if (this.state === 'flip') this.flipAnim = this.def.smoke ? 0.6 : 0.35;
    return oldTap.apply(this, a);
  };`, ''],
    ['const oldTap = CookSlot.prototype.tap;', ''],
  ],
  'entities/station': [["case 'flip':\n        this.flipped = true;", "case 'flip': this.flipAnim = this.def.smoke ? 0.6 : 0.35; this.flipped = true;"]],
  'entities/plate': [["if (!e || (e.state === 'hot' && Secrets.on('warm')) || (e.t -= dt) > 0) return;", "if (!e || (e.state === 'hot' && Secrets.on('warm'))) return; if ((e.t -= dt) > 0) return;"]],
  ui: [["canvas.style.cursor = m && this.hit(this.px(m[0]), this.py(m[1])) ? 'pointer' : 'default';", '']],
  tutorial: [[`const on = (fn, then) => {
      const old = g[fn];
      g[fn] = function (...a) {
        const r = old.apply(this, a);
        then(...a);
        return r;
      };
    };`, 'const on = (fn, then) => { g.hooks[fn] = then; };']],
};
const F = (sig, ...l) => `static func ${sig}:\n` + l.map(x => '\t' + x).join('\n') + '\n';
exports.NATIVE = {
  'SkinArt.lin': F('lin(_ctx = null, x0 = null, y0 = null, x1 = null, y1 = null, stops = null)', 'var g := Canvas.Grad.new(); g.a = Vector2(x0, y0); g.b = Vector2(x1, y1); g.stops = stops', 'return g'),
  'SkinArt.rad': F('rad(_ctx = null, x = null, y = null, r = null, stops = null, _fx = null, _fy = null)', 'var g := Canvas.Grad.new(); g.radial = true; g.a = Vector2(x, y); g.r = r; g.r0 = r * 0.05; g.stops = stops', 'return g'),
  'Daily.day': F('day()', 'return floori((Time.get_unix_time_from_system() / 60.0 + Time.get_time_zone_from_system().bias) / 1440.0)'),
  'CONFIG.menuFor': F('menuFor(_level = null)', 'return MENU'),
  'Save.load_': F('load_()', 'var f = FileAccess.get_file_as_string("user://save.json")', 'var d = JSON.parse_string(f) if f != "" else null', 'if d is Dictionary:', '\tfor k in d: if d[k] != null: data[k] = d[k]', 'data.owned = data.owned.filter(func(id): return CONFIG.SHOPS.has(id))', 'if not CONFIG.DIFFICULTY.has(data.difficulty): data.difficulty = "normal"',
    'if not data.owned.has("hotdog"): data.owned.append("hotdog")', 'if not data.has("shopUpg"): data["shopUpg"] = {}', 'if not CONFIG.SHOPS.has(data.shop): data.shop = "hotdog"', 'CONFIG.useShop.call(data.shop)', 'Sfx.muted = G.t(data.get("muted")); Sfx.musicOff = G.t(data.get("musicOff"))', 'Sfx.musicVol = float(data.get("musicVol", 0.7)); Sfx.soundVol = float(data.get("soundVol", 0.7))'),
  'Save.write': F('write()', 'if locked: return', 'var f = FileAccess.open("user://save.tmp", FileAccess.WRITE)', 'if f == null: return', 'f.store_string(JSON.stringify(data)); f.close()', '# swapped in one go, so a crash never leaves half a save', 'DirAccess.rename_absolute("user://save.tmp", "user://save.json")'),
  'Sprites.img': F('img(name = null)', 'if name == null: return null', 'var i = imgs.get(name)', 'if i == null:', '\ti = Pic.open(name)', '\timgs[name] = i', 'return i if i.width > 0 else null'),
  'Sprites.Art_loaded': F('Art_loaded(_town = null)', 'return 1.0'),
  'Sprites.Art_needTown': F('Art_needTown()', 'pass'),
  'Sprites.Art_warmMap': F('Art_warmMap()', 'pass'),
  'Sprites.wrap_': F('wrap_(_a = null, _b = null)', 'pass'),
  'Sprites.burn': F('burn(im = null, sx = null, sy = null, h = null, shop = null)', 'return Pic.burnt(im, Rect2i(int(sx), int(sy), 260, int(h)), Color(0.804, 0.549, 0.47, 0.45) if shop == "icecream" else Color(0.094, 0.055, 0.04, 0.74))'),
  'Sprites.greyHouse': F('greyHouse(id = null)', 'if not greyHouses.has(id):', '\tvar im = img("house_" + id)', '\tif im == null: return null', '\tgreyHouses[id] = Pic.grey(im)', 'return greyHouses[id]'),
  'Sprites.Art_puff': F('Art_puff(ctx = null, x = null, y = null, r = null, color = null)', 'ctx.puff(x, y, r * 1.5, color.substr(0, 7))'),
  'Neon.sheet': F('sheet(_h = null, _f = null)', 'return null'),
  'Neon.paintSky': F('paintSky(_im = null)', 'return Sprites.img("night_sky")'),
  'Neon.paintTubes': F('paintTubes()', 'return Sprites.img("night_tubes")'),
  'GUI.logo': F('logo(ctx = null, x = null, y = null, t = null)', 'var im = Sprites.img("logo")', 'if im == null: return', '# picture is 480 x 300 units with the sign centred like the drawn one', 'ctx.save(); ctx.translate(x, y); ctx.drawImage(im, -240.0, -100.0, 480.0, 300.0)',
    'var k = fmod(t * 0.35, 1.6)', 'if k < 1.0: ctx.sweep(Sprites.img("logo_shine"), -240.0, -100.0, 480.0, 300.0, -200.0 + k * 400.0)', 'ctx.restore()'),
};
exports.EXTRA = { members: [['UI', 'mouse'], ['Save', 'locked']], defaults: { flipAnim: '0.0' }, hooks: ['pay', 'onBurn', 'onCustomerLeft'] };
