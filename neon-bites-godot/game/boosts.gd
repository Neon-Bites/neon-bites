# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Boosts
extends RefCounted

static var MAX
static var ITEMS
static var PRIZES
static var MEGA
static var OPEN
static var PACKS

static func setup():
	pass
	MAX = 9.0
	ITEMS = [{"key": "time", "name": "EXTRA TIME", "icon": "clock", "desc": "30 seconds longer", "say": "+30 SECONDS", "cost": 0.4, "sec": 30.0}, {"key": "cash", "name": "MONEY BOOST", "icon": "coin", "desc": "every order pays +50%", "say": "ORDERS PAY +50%", "cost": 0.8, "pay": 1.5}, {"key": "calm", "name": "CALM CROWD", "icon": "heart", "desc": "customers wait 40% longer", "say": "CALM CUSTOMERS", "cost": 0.4, "patience": 1.4}]
	PRIZES = [{"key": "double", "name": "DOUBLE MONEY", "icon": "coin", "desc": "2x money for one whole shift", "say": "2x MONEY", "pay": 2.0}, {"key": "gold", "name": "GOLD RUSH", "icon": "star", "desc": "3x money for 60 seconds, from your first sale", "say": "3x MONEY, 60s", "pay": 3.0, "sec": 60.0}]
	MEGA = {"key": "mega", "name": "10x MONEY", "icon": "trophy", "desc": "10x money for one whole shift", "say": "10x MONEY", "pay": 10.0}
	OPEN = false
	PACKS = [{"name": "HANDFUL OF SHELLS", "shells": 1000.0}, {"name": "BUCKET OF SHELLS", "shells": 5000.0}, {"name": "TREASURE CHEST", "shells": 15000.0}]

static func item(key = null):
	var _t2 = func(b, _p1):
		return G.eq(b.get("key"), key)
	var _t4 = func(b_2, _p3):
		return G.eq(b_2.get("key"), key)
	return (MEGA if (key == "mega") else (G.find(ITEMS, _t2) if G.t(G.find(ITEMS, _t4)) else prize(key)))

static func prize(key = null):
	var _t2 = func(b, _p1):
		return G.eq(b.get("key"), key)
	return G.find(PRIZES, _t2)

static func toggle(key = null):
	Save.data.armed = ("" if (G.eq(Save.data.get("armed"), key) or (not G.t(have(key)))) else key)
	Save.write()

static func have(key = null):
	return (G.i((Save.data.get("boosts") if G.t(Save.data.get("boosts")) else {}), key) if G.t(G.i((Save.data.get("boosts") if G.t(Save.data.get("boosts")) else {}), key)) else 0.0)

static func cost(b = null):
	var d = CONFIG.diff()
	return max(20.0, (floor(((((((CONFIG.targetFor(Save.data.get("unlocked")) / float(CONFIG.EARN)) * d.get("target")) * d.get("time")) / 60.0) * b.get("cost")) / 5.0) + 0.5) * 5.0))

static func canBuy(b = null):
	return ((have(b.get("key")) < MAX) and (Save.data.get("coins") >= cost(b)))

static func set_(key = null, n = null):
	Save.data.boosts = (Save.data.get("boosts") if G.t(Save.data.get("boosts")) else {})
	var s = Save.data.get("boosts")
	G.si(s, key, n)

static func buy(b = null, _p1 = null):
	if (not G.t(canBuy(b))):
		return false
	Save.data.coins -= cost(b)
	set_(b.get("key"), (have(b.get("key")) + 1.0))
	Save.write()
	return true

static func begin(game = null):
	if G.t(Secrets.on("time")):
		game.time += 60.0
	var mega = (have("mega") > 0.0)
	var armed = (Save.data.get("armed") if G.t(Save.data.get("armed")) else "")
	var big = (mega if G.t(mega) else ((armed != "") and (have(armed) > 0.0)))
	if G.t(mega):
		game.get("perks").append("mega")
	else:
		if G.t(big):
			game.get("perks").append(armed)
	var _t2 = func(b, _p1):
		return ((have(b.get("key")) > 0.0) and (not (G.t(big) and (b.get("key") == "cash"))))
	var _t4 = func(b_2, _p3):
		game.get("perks").append(b_2.get("key"))
		if G.t(b_2.get("sec")):
			game.time += b_2.get("sec")
	G.forEach(G.filter(ITEMS, _t2), _t4)

static func use(game = null, _p1 = null):
	if G.t(game.get("perksUsed")):
		return
	game.perksUsed = true
	for k in game.get("perks"):
		set_(k, max(0.0, (have(k) - 1.0)))
	if G.includes(game.get("perks"), "gold"):
		game.goldT = prize("gold").get("sec")
	if (G.t(Save.data.get("armed")) and (not G.t(have(Save.data.get("armed"))))):
		Save.data.armed = ""

static func pay(game = null, _p1 = null):
	var _t2 = func(k = null):
		return G.includes(game.get("perks"), k)
	var on = _t2
	return (MEGA.get("pay") if (G.t(Secrets.on("money")) or G.t(on.call("mega"))) else (prize("double").get("pay") if G.t(on.call("double")) else (prize("gold").get("pay") if (G.t(on.call("gold")) and (game.get("goldT") > 0.0)) else (item("cash").get("pay") if G.t(on.call("cash")) else 1.0))))

static func drawRain(ctx = null, t = null, game = null):
	if (pay(game) < 2.0):
		return
	var V = CONFIG.VIEW
	var w = (CONFIG.W + (2.0 * max(0.0, V.get("x"))))
	var n = floor((w / 60.0) + 0.5)
	for i in range(0, G.up(n)):
		var x = (fmod((i * 137.0), w) - max(0.0, V.get("x")))
		var y = (40.0 + fmod(((i * 83.0) + (t * (60.0 + (fmod(i, 4.0) * 22.0)))), 230.0))
		ctx.save()
		ctx.translate(x, y)
		ctx.rotate((sin(((t * 2.0) + i)) * 0.7))
		GUI.icon(ctx, ("coin" if G.t(fmod(i, 3.0)) else "star"), 0.0, 0.0, (9.0 + (fmod(i, 3.0) * 2.0)))
		ctx.restore()

static func drawSign(ctx = null, t = null, game = null):
	var gold = G.includes(game.get("perks"), "gold")
	var k = pay(game)
	if (k < 2.0):
		return
	var x = 80.0
	var y = 48.0
	var s = (("3x MONEY  " + G.s(ceil(game.get("goldT"))) + "s") if G.t(gold) else (G.s(k) + "x MONEY"))
	Art.rr(ctx, x, y, 120.0, 20.0, 10.0)
	ctx.fillStyle = GUI.gloss(ctx, "#ffc81e", y, 20.0)
	ctx.fill()
	ctx.lineWidth = 2.5
	ctx.strokeStyle = GUI.INK
	ctx.stroke()
	GUI.fit(ctx, s, (x + 60.0), (y + 10.5), (14.0 + (0.6 * sin((t * 8.0)))), 108.0, "#ffffff", "center", 4.0)

