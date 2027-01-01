# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Save
extends RefCounted

static var KEY
static var data
static var locked

static func setup():
	pass
	KEY = "neonBites.save.v1"
	data = {"coins": 0.0, "unlocked": 1.0, "stars": {}, "upg": {}, "difficulty": "normal", "shop": "hotdog", "owned": ["hotdog"], "prog": {}}
	locked = false

static func load_():
	var f = FileAccess.get_file_as_string("user://save.json")
	var d = JSON.parse_string(f) if f != "" else null
	if d is Dictionary:
		for k in d: if d[k] != null: data[k] = d[k]
	data.owned = data.owned.filter(func(id): return CONFIG.SHOPS.has(id))
	if not CONFIG.DIFFICULTY.has(data.difficulty): data.difficulty = "normal"
	if not data.owned.has("hotdog"): data.owned.append("hotdog")
	if not data.has("shopUpg"): data["shopUpg"] = {}
	if not CONFIG.SHOPS.has(data.shop): data.shop = "hotdog"
	CONFIG.useShop.call(data.shop)
	Sfx.muted = G.t(data.get("muted")); Sfx.musicOff = G.t(data.get("musicOff"))
	Sfx.musicVol = float(data.get("musicVol", 0.7)); Sfx.soundVol = float(data.get("soundVol", 0.7))

static func flipSound():
	Sfx.muted = (not G.t(Sfx.muted))
	if ((not G.t(Sfx.muted)) and (Sfx.soundVol < 0.05)):
		Sfx.soundVol = 0.7
	keepSound()

static func flipMusic():
	Sfx.musicOff = (not G.t(Sfx.musicOff))
	if ((not G.t(Sfx.musicOff)) and (Sfx.musicVol < 0.05)):
		Sfx.musicVol = 0.7
	keepSound()

static func setVol(music = null, v = null):
	if G.t(music):
		Sfx.musicVol = v
		Sfx.musicOff = (v == 0.0)
	else:
		Sfx.soundVol = v
		Sfx.muted = (v == 0.0)

static func keepSound():
	var d = data
	d.muted = Sfx.muted
	d.musicOff = Sfx.musicOff
	d.musicVol = Sfx.musicVol
	d.soundVol = Sfx.soundVol
	write()

static func write():
	if locked: return
	var f = FileAccess.open("user://save.tmp", FileAccess.WRITE)
	if f == null: return
	f.store_string(JSON.stringify(data)); f.close()
	# swapped in one go, so a crash never leaves half a save
	DirAccess.rename_absolute("user://save.tmp", "user://save.json")

static func upg(key = null):
	return (G.i((G.i((data.get("shopUpg") if G.t(data.get("shopUpg")) else {}), data.get("shop")) if G.t(G.i((data.get("shopUpg") if G.t(data.get("shopUpg")) else {}), data.get("shop"))) else {}), key) if G.t(G.i((G.i((data.get("shopUpg") if G.t(data.get("shopUpg")) else {}), data.get("shop")) if G.t(G.i((data.get("shopUpg") if G.t(data.get("shopUpg")) else {}), data.get("shop"))) else {}), key)) else 0.0)

static func setUpg(key = null, lvl = null):
	var s = data.get("shopUpg")
	G.si(s, data.get("shop"), (G.i(s, data.get("shop")) if G.t(G.i(s, data.get("shop"))) else {}))
	G.si(G.i(s, data.get("shop")), key, lvl)
	write()

static func owns(id = null):
	return G.includes(data.get("owned"), id)

static func switchShop(id = null):
	var d = data
	G.si(d.get("prog"), d.get("shop"), {"unlocked": d.get("unlocked"), "stars": d.get("stars")})
	var p = (G.i(d.get("prog"), id) if G.t(G.i(d.get("prog"), id)) else {"unlocked": 1.0, "stars": {}})
	d.shop = id
	d.unlocked = p.get("unlocked")
	d.stars = p.get("stars")
	Sprites.CONFIG_useShop(id)
	write()

static func buy(id = null, _p1 = null):
	var s = G.i(CONFIG.SHOPS, id)
	if (owns(id) or (data.get("coins") < s.get("cost"))):
		return false
	data.coins -= s.get("cost")
	data.get("owned").append(id)
	switchShop(id)
	return true

static func reset():
	data = {"coins": 0.0, "unlocked": 1.0, "stars": {}, "upg": {}, "shopUpg": {}, "difficulty": (data.get("difficulty") if G.t(data.get("difficulty")) else "normal"), "muted": Sfx.muted, "musicOff": Sfx.musicOff, "musicVol": Sfx.musicVol, "soundVol": Sfx.soundVol, "giftN": (data.get("giftN") if G.t(data.get("giftN")) else 0.0), "giftDay": (data.get("giftDay") if G.t(data.get("giftDay")) else 0.0), "specialDay": (data.get("specialDay") if G.t(data.get("specialDay")) else 0.0), "shop": "hotdog", "owned": ["hotdog"], "prog": {}}
	Sprites.CONFIG_useShop("hotdog")
	write()

