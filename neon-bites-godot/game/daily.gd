# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Daily
extends RefCounted

static var GIFTS
static var TWISTS

static func setup():
	pass
	GIFTS = [{"shells": 100.0, "item": ""}, {"shells": 0.0, "item": "time"}, {"shells": 250.0, "item": ""}, {"shells": 0.0, "item": "calm"}, {"shells": 500.0, "item": ""}, {"shells": 0.0, "item": "cash"}, {"shells": 1000.0, "item": "double"}]
	TWISTS = [{"key": "gulls", "name": "SEAGULL PARTY", "desc": "Seagulls everywhere! Shoo them off for 15 shells each.", "icon": "bolt"}, {"key": "night", "name": "NEON NIGHT", "desc": "It is Neon Rush all shift long: everyone pays 50% more.", "icon": "star"}, {"key": "feast", "name": "HUNGRY CROWD", "desc": "Everyone orders three things, but they wait longer.", "icon": "plate"}, {"key": "turbo", "name": "TURBO KITCHEN", "desc": "", "icon": "flame"}, {"key": "dry", "name": "NO DRINKS TODAY", "desc": "The drinks truck broke down. They only want food!", "icon": "happy"}, {"key": "rich", "name": "BIG SPENDERS", "desc": "Tips are four times as big, but nobody likes to wait.", "icon": "coin"}]

static func day():
	return floori((Time.get_unix_time_from_system() / 60.0 + Time.get_time_zone_from_system().bias) / 1440.0)

static func taken():
	return (Save.data.get("giftN") if G.t(Save.data.get("giftN")) else 0.0)

static func ready(_p1 = null):
	var last = (Save.data.get("giftDay") if G.t(Save.data.get("giftDay")) else 0.0)
	var now = day()
	return ((now > last) or (now < (last - 1.0)))

static func claim(_p1 = null, _p2 = null):
	if (not G.t(ready())):
		return false
	var g = G.i(GIFTS, fmod(taken(), 7.0))
	Save.data.coins += g.get("shells")
	if G.t(g.get("item")):
		Boosts.set_(g.get("item"), (Boosts.have(g.get("item")) + 1.0))
	if ((g.get("item") == "double") and (not G.t(Save.data.get("armed")))):
		Save.data.armed = "double"
	Save.data.giftN = (taken() + 1.0)
	Save.data.giftDay = day()
	Save.write()
	return true

static func twist():
	return G.i(TWISTS, fmod(day(), G.n(TWISTS)))

static func done():
	return G.eq(Save.data.get("specialDay"), day())

static func prize(_p1 = null):
	var d = CONFIG.diff()
	return min(1500.0, (floor(((((CONFIG.targetFor(Save.data.get("unlocked")) * d.get("target")) * d.get("time")) / 60.0) / 10.0) + 0.5) * 10.0))

static func news():
	return (ready() if G.t(ready()) else ((not G.t(done())) and (Save.data.get("unlocked") > 1.0)))

static func begin(game = null):
	var T = twist()
	game.twist = T.get("key")
	game.twistName = T.get("name")
	game.twistPrize = (0.0 if G.t(done()) else prize())
	if (T.get("key") == "gulls"):
		game.gullT = 6.0

static func finish(game = null):
	if (((not G.t(game.get("twist"))) or (not G.t(game.get("twistPrize")))) or (game.get("earned") < game.get("target"))):
		return
	Save.data.specialDay = day()
	Save.data.coins += game.get("twistPrize")
	game.twistWon = true
	Awards.add("specials")

static func patience(game = null):
	return (1.5 if (game.get("twist") == "feast") else (0.75 if (game.get("twist") == "rich") else 1.0))

static func spot(i = null, _p1 = null, _p2 = null):
	return (45.0 + (i * 125.0))

static func build(ui = null, app = null):
	var n = fmod(taken(), 7.0)
	if G.t(ready()):
		var _t1 = func():
			if G.t(claim()):
				Sfx.play("award")
				FX.flash = 0.3
				FX.flashColor = "#ffe14d"
				G.c(ui.get("build"), [App])
		G.c(ui.get("btn"), [(spot(n) + 8.0), 222.0, 104.0, 38.0, "OPEN", _t1, "#4cc832", {"size": 21.0, "pulse": true}])
	var _t2 = func():
		return App.loadLevel(Save.data.get("unlocked"), true)
	G.c(ui.get("btn"), [652.0, 362.0, 248.0, 62.0, "PLAY", _t2, "#4cc832", {"size": 28.0, "icon": "play", "sub": ("just for fun" if G.t(done()) else ""), "pulse": ((not G.t(done())) and (not G.t(ready())))}])
	var _t3 = func():
		return App.go("title")
	G.c(ui.get("btn"), [370.0, 478.0, 220.0, 52.0, "BACK", _t3, "#ffffff", {"size": 23.0, "icon": "back"}])

static func draw(ctx = null, t = null, TX = null):
	GUI.box(ctx, 24.0, 40.0, 912.0, 428.0, "TODAY", "#a050e8")
	var ready_2 = ready()
	var n = fmod(taken(), 7.0)
	var all = (((not G.t(ready_2)) and (n == 0.0)) and (taken() > 0.0))
	var _t1 = func(g, i):
		var x = spot(i)
		var got = ((i < n) if (i < n) else all)
		var now = (ready_2 if G.eq(i, n) else G.eq(i, n))
		GUI.card(ctx, x, 92.0, 120.0, 176.0, now)
		Sprites.Art_text(ctx, ("GIFT " + G.s((i + 1.0))), (x + 60.0), 110.0, 16.0, "#d8560e", "center", 0.0, 900.0)
		ctx.save()
		if G.t(got):
			ctx.globalAlpha = 0.45
		var b = (Boosts.item(g.get("item")) if G.t(g.get("item")) else null)
		var wob = ((sin((t * 5.0)) * 0.08) if G.t(now) else 0.0)
		ctx.translate((x + 60.0), 154.0)
		ctx.rotate(wob)
		ctx.beginPath()
		ctx.arc(0.0, 0.0, 30.0, 0.0, 7.0)
		ctx.fillStyle = SkinArt.lin(ctx, 0.0, -30.0, 0.0, 30.0, [[0.0, "#ffe9b8"], [1.0, "#ffc870"]])
		ctx.fill()
		ctx.lineWidth = 3.0
		ctx.strokeStyle = "#d98a3a"
		ctx.stroke()
		GUI.icon(ctx, ("gift" if (i == 6.0) else (b.get("icon") if G.t(b) else "coin")), 0.0, 0.0, 21.0)
		ctx.restore()
		if G.t(g.get("shells")):
			Sprites.Art_text(ctx, (G.s(CONFIG.CURRENCY) + G.s(GUI.num(g.get("shells")))), (x + 60.0), (194.0 if G.t(b) else 202.0), 18.0, TX, "center", 0.0, 900.0)
		if G.t(b):
			GUI.fit(ctx, b.get("name"), (x + 60.0), (212.0 if G.t(g.get("shells")) else 202.0), 14.5, 108.0, "#8a3ac8")
		if G.t(got):
			GUI.icon(ctx, "check", (x + 60.0), 241.0, 13.0)
		else:
			if (not G.t(now)):
				Sprites.Art_text(ctx, ("tomorrow" if G.eq(i, n) else "later"), (x + 60.0), 242.0, 14.5, "#a08a68", "center", 0.0, 600.0)
	G.forEach(GIFTS, _t1)
	Sprites.Art_text(ctx, "One gift every day. If you miss a day, you lose nothing.", 480.0, 286.0, 15.5, "#8a5a2a", "center", 0.0, 600.0)
	var T = twist()
	var done_2 = done()
	GUI.card(ctx, 45.0, 306.0, 870.0, 140.0, (not G.t(done_2)))
	UI.badge(ctx, 100.0, 376.0, T.get("icon"))
	Sprites.Art_text(ctx, "TODAY'S SPECIAL SHIFT", 146.0, 330.0, 15.0, "#8a5a2a", "left", 0.0, 900.0)
	GUI.fit(ctx, T.get("name"), 146.0, 356.0, 27.0, 480.0, "#d8560e", "left")
	GUI.fit(ctx, (CONFIG.ruin().get("turbo") if (T.get("key") == "turbo") else T.get("desc")), 146.0, 385.0, 16.5, 490.0, TX, "left", 0.0, 600.0)
	if G.t(done_2):
		GUI.icon(ctx, "check", 156.0, 418.0, 11.0)
		Sprites.Art_text(ctx, "Prize won! A new special comes tomorrow.", 176.0, 419.0, 16.0, "#2a8a1a", "left", 0.0, 900.0)
	else:
		GUI.fit(ctx, ("Reach the goal of level " + G.s(Save.data.get("unlocked")) + " to win " + G.s(CONFIG.CURRENCY) + G.s(GUI.num(prize()))), 146.0, 419.0, 17.0, 490.0, "#8a3ac8", "left")

