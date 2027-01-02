# Made by tools/convert.js from the game code. Change the game there, not here.
class_name App
extends RefCounted

static var screen
static var game
static var t
static var loading
static var wait
static var stars
static var from
static var drag
static var hold
static var zoom

static func setup():
	pass
	screen = "title"
	game = null
	t = 0.0
	loading = null
	wait = null
	stars = 0.0
	from = "title"
	drag = null
	hold = null
	var _t1 = func():
		if ((screen != "map") or G.t(UI.shopCard)):
			return false
		hold = null
		drag = hold
		UI.zoomGoal = null
		UI.mapGoal = UI.zoomGoal
		return true
	var _t2 = func(k = null, x = null, y = null, dx = null, dy = null):
		if (screen != "map"):
			return
		UI.panMap((-dx), (-dy))
		UI.setZoom((UI.mapZ * k), x, y)
		UI.build(App)
	var _t3 = func(x_2 = null, y_2 = null):
		if (screen == "map"):
			drag = {"x": x_2, "y": y_2, "lx": x_2, "ly": y_2, "vx": 0.0, "vy": 0.0, "time": G.now(), "moved": 99.0, "far": true, "slop": 0.0, "still": true}
	var _t4 = func(k_2 = null, x_3 = null, y_3 = null):
		if ((screen == "map") and (not G.t(UI.shopCard))):
			UI.zoomMap(k_2, x_3, y_3)
	zoom = {"start": _t1, "pinch": _t2, "end": _t3, "wheel": _t4}

static func go(screen_2 = null):
	if (not G.eq(screen_2, screen)):
		UI.openT = G.now()
	screen = screen_2
	hold = null
	if G.t(game):
		game.dropAll()
	UI.build(App)

static func load_(then = null):
	var secs = (1.8 + (randf() * 1.2))
	var _t5 = func(n = null):
		var _t3 = func(_p1, _p2):
			return (0.08 + (randf() * 0.84))
		var _t4 = func(a, b):
			return (a - b)
		return G.sort(G.gen(n, _t3), _t4)
	var some = _t5
	var at = some.call(5.0)
	var to = some.call(5.0)
	var _t6 = func(x, i):
		return [(x * secs), G.i(to, i)]
	loading = {"t": 0.0, "secs": secs, "shown": 0.0, "then": then, "tip": Tips.pick(), "steps": ([[0.0, 0.0]] + G.map(at, _t6) + [[secs, 1.0]])}
	go("loading")

static func loadStep(dt = null):
	var L = loading
	L.t += dt
	var _t3 = func(_t1, _p2):
		var t_2 = G.at(_t1, 0)
		return (t_2 > L.get("t"))
	var i = G.findIndex(L.get("steps"), _t3)
	var ready = ((Sprites.Art_loaded() >= 1.0) or (L.get("t") > 12.0))
	var k = (1.0 if (i < 0.0) else 0.0)
	if (i > 0.0):
		var _t4 = G.i(L.get("steps"), (i - 1.0))
		var t0 = G.at(_t4, 0)
		var v0 = G.at(_t4, 1)
		var _t5 = G.i(L.get("steps"), i)
		var t1 = G.at(_t5, 0)
		var v1 = G.at(_t5, 1)
		k = (v0 + (((v1 - v0) * (L.get("t") - t0)) / float(max(0.001, (t1 - t0)))))
	L.shown = max(L.get("shown"), (k if G.t(ready) else min(k, 0.97)))
	if (L.get("shown") >= 1.0):
		loading = null
		Sprites.Art_needTown()
		G.c(L.get("then"), [])

static func soon(then = null, town = null):
	if (Sprites.Art_loaded(town) >= 1.0):
		G.c(then, [])
	else:
		wait = {"then": then, "town": town, "t": 0.0}

static func waitStep(dt = null):
	var w = wait
	w.t += dt
	if ((Sprites.Art_loaded(w.get("town")) >= 1.0) or (w.get("t") > 4.0)):
		wait = null
		G.c(w.get("then"), [])

static func inShift():
	return (G.includes(["paused", "howto", "confirmQuit"], screen) or ((screen == "settings") and (from == "paused")))

static func sound():
	var s = screen
	var g = game
	var on = ((s == "playing") or (s == "tutorial"))
	var paused = inShift()
	Sfx.music((("rush" if G.t(g.get("rush")) else ("song_" + G.s(Save.data.get("shop")))) if (G.t(g) and (G.t(on) or G.t(paused))) else "beach"), ((s != "settings") if G.t(paused) else paused))
	var _t4 = func(x, _p1):
		var _t3 = func(k, _p2):
			return ((k.get("state") == "cooking") or (k.get("state") == "flip"))
		return (G.some(x.get("slots"), _t3) if ((G.t(x.get("slots")) and (x.get("def").get("id") != "drinks")) and (not G.t(x.get("def").get("wet")))) else ((not G.t(x.get("def").get("wet"))) if (G.t(x.get("slots")) and (x.get("def").get("id") != "drinks")) else ((x.get("def").get("id") != "drinks") if G.t(x.get("slots")) else x.get("slots"))))
	Sfx.fry((G.some(g.get("stations"), _t4) if (((not (not G.t(g))) and G.t(on)) and (not G.t(CONFIG.servedCold()))) else ((not G.t(CONFIG.servedCold())) if ((not (not G.t(g))) and G.t(on)) else (on if (not (not G.t(g))) else (not (not G.t(g)))))))
	if (s != "results"):
		stars = 0.0
		return
	if ((stars < CONFIG.starsFor(g.get("earned"), g.get("target"))) and (UI.age > (0.5 + (stars * 0.28)))):
		Sfx.play("star", (1.0 + (0.12 * stars)))
		stars += 1.0

static func loadLevel(lv = null, special = null):
	if special == null: special = false
	var _t1 = func():
		return startLevel(lv, special)
	soon(_t1)

static func openMap():
	Sprites.Art_needTown()
	var _t1 = func():
		UI.centerMap(Save.data.get("shop"))
		go("map")
	soon(_t1, true)

static func startLevel(lv = null, special = null):
	if special == null: special = false
	game = Game.new(lv)
	Boosts.begin(game)
	Shift.begin(game)
	Talk.begin(game)
	Secrets.begin(game)
	Eggs.begin(game)
	if G.t(special):
		Daily.begin(game)
	go("playing")

static func finishLevel():
	var g = game
	var stars_2 = CONFIG.starsFor(g.get("earned"), g.get("target"))
	if (stars_2 > 0.0):
		G.si(Save.data.get("stars"), g.get("level"), max((G.i(Save.data.get("stars"), g.get("level")) if G.t(G.i(Save.data.get("stars"), g.get("level"))) else 0.0), stars_2))
		Save.data.unlocked = max(Save.data.get("unlocked"), (g.get("level") + 1.0))
		Sfx.play("win")
	else:
		Sfx.play("lose")
	Shift.finish(g)
	Daily.finish(g)
	Awards.finish(g)
	Missions.finish(g)
	if G.t(G.n(g.get("ratings"))):
		Save.data.bestRating = max((Save.data.get("bestRating") if G.t(Save.data.get("bestRating")) else 0.0), g.get("rating"))
	Save.write()
	go("results")
	if (stars_2 == 3.0):
		Secrets.clue("NEONBITES")

static func arrow(dx = null, dy = null):
	if ((screen != "map") or G.t(UI.shopCard)):
		return
	hold = ({"dx": dx, "dy": dy, "t": 0.0} if (G.t(dx) or G.t(dy)) else null)
	if (G.t(hold) and G.t(UI.slideMap((dx * 300.0), (dy * 220.0)))):
		Sfx.play("tap")

static func move(x = null, y = null, sx = null, sy = null, id = null):
	if id == null: id = 0.0
	if (G.t(UI.slide) and (x != null)):
		UI.slideTo(UI.px(x))
		return
	if (((x != null) and ((screen == "playing") or (screen == "tutorial"))) and G.t(game)):
		game.moveHand(x, CONFIG.unlift(y), id)
		return
	if ((screen != "map") or G.t(UI.shopCard)):
		return
	if (sx != null):
		UI.panMap(sx, sy)
		UI.build(App)
		return
	var d = drag
	if (not G.t(d)):
		return
	var dx = (x - d.get("lx"))
	var dy = (y - d.get("ly"))
	var now = G.now()
	var dt = max(1.0, (now - d.get("time")))
	d.lx = x
	d.ly = y
	d.time = now
	d.moved = max(d.get("moved"), sqrt((x - d.get("x")) * (x - d.get("x")) + (y - d.get("y")) * (y - d.get("y"))))
	var k = min(1.0, (dt / 50.0))
	d.vx += (((dx / float(dt)) - d.get("vx")) * k)
	d.vy += (((dy / float(dt)) - d.get("vy")) * k)
	if G.t(d.get("far")):
		UI.panMap((-dx), (-dy))
		UI.build(App)
	else:
		if (d.get("moved") > d.get("slop")):
			d.far = true
			UI.panMap((d.get("x") - x), (d.get("y") - y))
			UI.build(App)

static func up(x = null, y = null, id = null):
	if id == null: id = 0.0
	UI.letGo()
	var gy = (null if (y == null) else CONFIG.unlift(y))
	if ((screen == "playing") and G.t(game)):
		game.letGo(x, gy, id)
	if (screen == "tutorial"):
		Tutorial.up(x, gy, id)
	var d = drag
	drag = null
	hold = null
	if (((G.t(d) and (x != null)) and (not G.t(d.get("far")))) and (screen == "map")):
		if (not G.t(UI.tap(d.get("x"), d.get("y")))):
			if G.t(UI.tapShop(d.get("x"), d.get("y"))):
				Sfx.play("tap")
			else:
				if ((not G.t(Secrets.map(d.get("x"), d.get("y")))) and (not G.t(Eggs.map(d.get("x"), d.get("y"))))):
					UI.tapGround(d.get("x"), d.get("y"))
	else:
		if ((((G.t(d) and (not G.t(d.get("still")))) and (x != null)) and (screen == "map")) and ((G.now() - d.get("time")) < 80.0)):
			UI.slideMap(((-d.get("vx")) * 220.0), ((-d.get("vy")) * 220.0))

static func tap(x = null, y = null, special = null, id = null):
	if id == null: id = 0.0
	if ((screen == "loading") or G.t(wait)):
		return
	if ((screen == "map") and (not G.t(special))):
		if G.t(UI.shopCard):
			if (((not G.t(UI.tap(x, y))) and ((((x < 220.0) or (x > 740.0)) or (y < 60.0)) or (y > 478.0))) and (not ((((x > 120.0) and (x < 840.0)) and (y > 226.0)) and (y < 318.0)))):
				UI.closeCard()
			return
		var b = UI.hit(x, y)
		if (G.t(b) and G.t(b.get("arrow"))):
			if (not G.t(b.get("disabled"))):
				arrow.callv(G.slice(b.get("arrow")))
			Secrets.move.callv(G.slice(b.get("arrow")))
			return
		var _t2 = func(q, _p1):
			return ((y <= (q.get("y") + q.get("h"))) if ((((G.t(q.get("disabled")) and G.t(q.get("icon"))) and (x >= q.get("x"))) and (x <= (q.get("x") + q.get("w")))) and (y >= q.get("y"))) else ((y >= q.get("y")) if (((G.t(q.get("disabled")) and G.t(q.get("icon"))) and (x >= q.get("x"))) and (x <= (q.get("x") + q.get("w")))) else ((x <= (q.get("x") + q.get("w"))) if ((G.t(q.get("disabled")) and G.t(q.get("icon"))) and (x >= q.get("x"))) else ((x >= q.get("x")) if (G.t(q.get("disabled")) and G.t(q.get("icon"))) else (q.get("icon") if G.t(q.get("disabled")) else q.get("disabled"))))))
		if G.some(UI.buttons, _t2):
			return
		if ((not G.t(b)) or (not G.t(b.get("icon")))):
			UI.zoomGoal = null
			UI.mapGoal = UI.zoomGoal
		drag = {"x": x, "y": y, "lx": x, "ly": y, "vx": 0.0, "vy": 0.0, "time": G.now(), "moved": 0.0, "far": false, "slop": (30.0 if G.t(b) else 18.0)}
		return
	if (screen == "settings"):
		if G.t(special):
			go(from)
		else:
			if (not G.t(UI.tap(UI.px(x), UI.py(y)))):
				UI.grab(UI.px(x), UI.py(y))
		return
	if (special == "pause"):
		if (screen == "playing"):
			go("paused")
		else:
			if G.includes(["paused", "howto", "confirmQuit"], screen):
				go("playing")
		return
	var mx = UI.px(x)
	var my = UI.py(y)
	var gy = CONFIG.unlift(y)
	if G.t(UI.tap(mx, my)):
		return
	if (screen == "title"):
		if (not G.t(Eggs.title(mx, my))):
			Secrets.title(mx, my)
		return
	if (screen == "tutorial"):
		Tutorial.tap(x, gy, id)
		return
	if ((screen == "playing") and (game.get("introT") <= 0.0)):
		game.tap(x, gy, id)

